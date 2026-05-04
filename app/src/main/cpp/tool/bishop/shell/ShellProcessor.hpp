/*
 * Liar-Bishop-toolkit - Android toolkit for Bishop file formats
 * Copyright (c) 2026 BYZYMZ
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

#pragma once
#include <string>
#include <vector>
#include <map>
#include <chrono>
#include <atomic>
#include <filesystem>
#include <jni.h>
#include "FunctionConfig.hpp"
#include "IFunctionPlugin.hpp"
#include "thread_utils.hpp"
#include "rapidjson/document.h"
#include <android/asset_manager.h>
#include <android/asset_manager_jni.h>
#include "common/file_utils.hpp"

namespace fs = std::filesystem;

struct BatchResult {
    int    successCount = 0;
    int    failCount    = 0;
    double elapsed      = 0.0;
};

class ShellProcessor {
public:
    static bool loadConfig(JNIEnv* env, jobject assetManager);
    static std::vector<FunctionConfig> matchFunctions(const std::string& path, bool isDir);

    static bool executeFunction(const FunctionConfig& cfg,
                                const std::map<std::string, std::string>& params,
                                double& elapsed) {
        auto t0 = std::chrono::high_resolution_clock::now();
        bool ok = invoke(cfg.comment, params);
        auto t1 = std::chrono::high_resolution_clock::now();
        elapsed = std::chrono::duration<double>(t1 - t0).count();
        return ok;
    }

    static BatchResult executeBatch(const FunctionConfig& cfg,
                                const std::string& inputFolder,
                                const std::string& outputFolder,
                                const std::map<std::string, std::string>& extraParams) {
    BatchResult res;
    auto t0 = std::chrono::high_resolution_clock::now();
    
    std::string normInput = inputFolder;
    while (!normInput.empty() &&
           (normInput.back() == '/' || normInput.back() == '\\'))
        normInput.pop_back();

    auto endsWithIC = [](const std::string& s, const std::string& suffix) noexcept {
        if (s.size() < suffix.size()) return false;
        return std::equal(suffix.rbegin(), suffix.rend(), s.rbegin(),
            [](unsigned char a, unsigned char b) {
                return std::tolower(a) == std::tolower(b);
            });
    };

    std::vector<std::string> targetFiles;
    if (cfg.isInputFolder) {
        if (endsWithIC(normInput, cfg.cleanInputExt)) {
            targetFiles.push_back(normInput);
        } else {
            std::error_code ec;
            if (fs::is_directory(normInput, ec)) {
                for (const auto& entry : fs::directory_iterator(normInput, ec)) {
                    if (entry.is_directory(ec)) {
                        std::string p = entry.path().string();
                        if (endsWithIC(p, cfg.cleanInputExt))
                            targetFiles.push_back(std::move(p));
                    }
                }
            }
        }
    } else {
        auto files = FileUtils::collectFiles(normInput);
        for (auto& f : files)
            if (cfg.cleanInputExt.empty() || endsWithIC(f, cfg.cleanInputExt))
                targetFiles.push_back(std::move(f));
    }

    const size_t N = targetFiles.size();
    if (N == 0) {
        res.elapsed = std::chrono::duration<double>(
            std::chrono::high_resolution_clock::now() - t0).count();
        return res;
    }
    
    std::vector<std::string> outPaths(N);
    {
        FileUtils::createDirectory(outputFolder);

        std::unordered_set<std::string> dirs;
        dirs.reserve(N);

        const size_t prefixLen = normInput.size();

        for (size_t i = 0; i < N; ++i) {
            const std::string& inFile = targetFiles[i];

            std::string relPath;
            if (cfg.isInputFolder && inFile == normInput) {
                relPath = FileUtils::getFileName(inFile);
            } else {
                relPath = inFile.substr(prefixLen);
                if (!relPath.empty() &&
                    (relPath[0] == '/' || relPath[0] == '\\'))
                    relPath = relPath.substr(1);
            }

            std::string out = FileUtils::joinPath(outputFolder, relPath);
            out = cfg.generateOutputPath(out);
            outPaths[i] = std::move(out);

            auto pos = outPaths[i].find_last_of("/\\");
            if (pos != std::string::npos)
                dirs.emplace(outPaths[i].substr(0, pos));
        }

        for (const auto& dir : dirs) {
            std::error_code ec;
            std::filesystem::create_directories(dir, ec);
        }
    }

    const std::string& inParamName  = cfg.params.size() > 0
        ? cfg.params[0].name : "InputFile";
    const std::string& outParamName = cfg.params.size() > 1
        ? cfg.params[1].name : "OutputFile";

    const bool hasExtra = !extraParams.empty();
    
    std::atomic<int> successCnt{0};
    std::atomic<int> failCnt{0};

    parallelFor(N, [&](size_t i) {
        bool ok = false;
        if (!hasExtra) {
            std::map<std::string, std::string> p;
            p.emplace(inParamName,  targetFiles[i]);
            p.emplace(outParamName, outPaths[i]);
            auto plugin = PluginFactory::get().create(cfg.comment);
            if (plugin) ok = plugin->execute(p).success;
        } else {
            auto p = extraParams;
            p[inParamName]  = targetFiles[i];
            p[outParamName] = outPaths[i];
            auto plugin = PluginFactory::get().create(cfg.comment);
            if (plugin) ok = plugin->execute(p).success;
        }

        if (ok) {
            successCnt.fetch_add(1, std::memory_order_relaxed);
        } else {
            failCnt.fetch_add(1, std::memory_order_relaxed);
            // 清理失败产物
            std::error_code ec;
            const std::string& out = outPaths[i];
            if (std::filesystem::is_directory(out, ec))
                std::filesystem::remove_all(out, ec);
            else if (std::filesystem::exists(out, ec))
                std::filesystem::remove(out, ec);
        }
    });

    auto t1 = std::chrono::high_resolution_clock::now();
    res.successCount = successCnt.load(std::memory_order_relaxed);
    res.failCount    = failCnt.load(std::memory_order_relaxed);
    res.elapsed      = std::chrono::duration<double>(t1 - t0).count();
    return res;
}



    static const std::vector<FunctionConfig>& getConfigs() { return configs_; }

    static std::string getInputExtension(const std::string& funcName) {
        for (auto& c : configs_) if (c.getFuncName() == funcName) return c.cleanInputExt;
        return "";
    }
    static std::string getOutputExtension(const std::string& funcName) {
        for (auto& c : configs_) if (c.getFuncName() == funcName) return c.cleanOutputExt;
        return "";
    }
    static std::string generateOutputFileName(const std::string& funcName,
                                              const std::string& inputFile) {
        for (auto& c : configs_)
            if (c.getFuncName() == funcName) return c.generateOutputPath(inputFile);
        return inputFile;
    }

private:
    inline static std::vector<FunctionConfig> configs_;
    
    static bool invoke(const std::string& id,
                       const std::map<std::string, std::string>& params) {
        auto plugin = PluginFactory::get().create(id);
        if (!plugin) return false;
        return plugin->execute(params).success;
    }
};

inline bool ShellProcessor::loadConfig(JNIEnv* env, jobject assetManager) {
    configs_.clear();
    AAssetManager* mgr = AAssetManager_fromJava(env, assetManager);
    if (!mgr) return false;

    AAsset* asset = AAssetManager_open(mgr, "function_config.json", AASSET_MODE_BUFFER);
    if (!asset) return false;

    size_t      len = AAsset_getLength(asset);
    const char* buf = static_cast<const char*>(AAsset_getBuffer(asset));

    rapidjson::Document doc;
    doc.Parse(buf, len);
    AAsset_close(asset);

    if (!doc.IsObject() || !doc.HasMember("FuncList") || !doc["FuncList"].IsArray())
        return false;

    for (auto& item : doc["FuncList"].GetArray()) {
        if (!item.IsObject()) continue;
        FunctionConfig cfg;
        cfg.comment   = item["Cmt"].GetString();
        cfg.inputExt  = item["Ars"].GetString();
        cfg.outputExt = item["Are"].GetString();
        cfg.parseExtensions();

        for (auto& f : item["Func"].GetArray())
            cfg.funcPath.push_back(f.GetString());

        for (auto it = item["Parm"].MemberBegin();
             it != item["Parm"].MemberEnd(); ++it) {
            if (it->value.IsString()) {
                cfg.params.push_back(
                    FunctionParam::parse(it->name.GetString(),
                                        it->value.GetString()));
            } else if (it->value.IsArray()) {
                FunctionParam p;
                p.name = it->name.GetString();
                p.type = "List";
                std::string defVal;
                for (auto arrIt = it->value.Begin();
                     arrIt != it->value.End(); ++arrIt) {
                    if (arrIt->IsString()) {
                        if (!defVal.empty()) defVal += ',';
                        defVal += arrIt->GetString();
                    }
                }
                p.defaultValue = defVal;
                cfg.params.push_back(p);
            }
        }
        configs_.push_back(cfg);
    }
    return !configs_.empty();
}

inline std::vector<FunctionConfig>
ShellProcessor::matchFunctions(const std::string& path, bool isDir) {
    std::vector<FunctionConfig> out;
    for (auto& c : configs_)
        if (c.matchesInput(path, isDir)) out.push_back(c);
    return out;
}
