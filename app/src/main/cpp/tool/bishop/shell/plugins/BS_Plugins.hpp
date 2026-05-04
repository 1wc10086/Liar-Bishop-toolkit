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
#include "../IFunctionPlugin.hpp"
#include "common/file_utils.hpp"
#include "BS_Types.hpp"
#include "BS_Decode.hpp"
#include "BS_Encode.hpp"
#include "BS_Split.hpp"
#include "BS_Craft.hpp"
#include "BS_Archive.hpp"
#include "BS_Graphics.hpp"

namespace {
    std::string get(const std::map<std::string, std::string>& p, const std::string& k) {
        auto it = p.find(k);
        return it != p.end() ? it->second : "";
    }

    template<std::invocable F>
    PluginResult tryRun(F&& f) {
        try { return std::forward<F>(f)(); }
        catch (...) { return PluginResult::fail(""); }
    }

    PluginResult writeBytes(const std::string& path, const auto& data) {
        return FileUtils::writeFileBytes(path, data) ? PluginResult::ok() : PluginResult::fail("");
    }
    PluginResult writeText(const std::string& path, const std::string& text) {
        return FileUtils::writeTextFile(path, text) ? PluginResult::ok() : PluginResult::fail("");
    }
}


class BSXScriptDecodePlugin : public IFunctionPlugin {
public:
    PluginResult execute(const std::map<std::string, std::string>& p) override {
        auto in = get(p, "InputFile"), out = get(p, "OutputFile");
        if (in.empty() || out.empty()) return PluginResult::fail("");
        return tryRun([&] {
            BSXScriptContext ctx;
            BSDecoder::loadBSX(FileUtils::readFileBytes(in), ctx);
            return writeText(out, BSDecoder::exportBSXText(ctx));
        });
    }
};
REGISTER_PLUGIN(BSXScriptDecodePlugin, "bs.bsx.decode")

class BSXScriptEncodePlugin : public IFunctionPlugin {
public:
    PluginResult execute(const std::map<std::string, std::string>& p) override {
        auto inDat = get(p, "InputDat"), inTxt = get(p, "InputTxt"), out = get(p, "OutputFile");
        if (inDat.empty() || inTxt.empty() || out.empty()) return PluginResult::fail("");
        return tryRun([&] {
            BSXScriptContext ctx;
            BSDecoder::loadBSX(FileUtils::readFileBytes(inDat), ctx);
            return writeBytes(out, BSEncoder::importBSX(ctx, FileUtils::readTextFile(inTxt)));
        });
    }
};
REGISTER_PLUGIN(BSXScriptEncodePlugin, "bs.bsx.encode")

class BSXScriptSplitPlugin : public IFunctionPlugin {
public:
    PluginResult execute(const std::map<std::string, std::string>& p) override {
        auto in = get(p, "InputFile"), outDir = get(p, "OutputFolder");
        if (in.empty() || outDir.empty()) return PluginResult::fail("");
        return tryRun([&] { BSSplitter::split(in, outDir); return PluginResult::ok(); });
    }
};
REGISTER_PLUGIN(BSXScriptSplitPlugin, "bs.bsx.split")

class BSXScriptCraftPlugin : public IFunctionPlugin {
public:
    PluginResult execute(const std::map<std::string, std::string>& p) override {
        auto inDir = get(p, "InputFolder"), tmpl = get(p, "TemplateTxt"), out = get(p, "OutputFile");
        if (inDir.empty() || tmpl.empty() || out.empty()) return PluginResult::fail("");
        return tryRun([&] { BSCrafter::merge(tmpl, inDir, out); return PluginResult::ok(); });
    }
};
REGISTER_PLUGIN(BSXScriptCraftPlugin, "bs.bsx.craft")

class BSScriptDecodePlugin : public IFunctionPlugin {
public:
    PluginResult execute(const std::map<std::string, std::string>& p) override {
        auto in = get(p, "InputFile"), out = get(p, "OutputFile");
        auto enc = get(p, "Encoding"); if (enc.empty()) enc = "Shift_JIS";
        if (in.empty() || out.empty()) return PluginResult::fail("");
        return tryRun([&] {
            BSScriptContext ctx;
            BSDecoder::loadBS(FileUtils::readFileBytes(in), ctx, enc);
            return writeText(out, BSDecoder::exportBSText(ctx));
        });
    }
};
REGISTER_PLUGIN(BSScriptDecodePlugin, "bs.bs.decode")

class BSScriptEncodePlugin : public IFunctionPlugin {
public:
    PluginResult execute(const std::map<std::string, std::string>& p) override {
        auto inDat = get(p, "InputDat"), inTxt = get(p, "InputTxt"), out = get(p, "OutputFile");
        auto enc = get(p, "Encoding"); if (enc.empty()) enc = "GBK";
        if (inDat.empty() || inTxt.empty() || out.empty()) return PluginResult::fail("");
        return tryRun([&] {
            BSScriptContext ctx;
            BSDecoder::loadBS(FileUtils::readFileBytes(inDat), ctx, enc);
            return writeBytes(out, BSEncoder::importBS(ctx, FileUtils::readTextFile(inTxt)));
        });
    }
};
REGISTER_PLUGIN(BSScriptEncodePlugin, "bs.bs.encode")

class BSAUnpackPlugin : public IFunctionPlugin {
public:
    PluginResult execute(const std::map<std::string, std::string>& p) override {
        auto in = get(p, "InputFile"), out = get(p, "OutputFolder");
        if (in.empty() || out.empty()) return PluginResult::fail("");
        FileUtils::createDirectory(out);
        return BSArchive::unpack(in, out) ? PluginResult::ok() : PluginResult::fail("");
    }
};
REGISTER_PLUGIN(BSAUnpackPlugin, "bs.bsa.decode")

class BSAPackPlugin : public IFunctionPlugin {
public:
    PluginResult execute(const std::map<std::string, std::string>& p) override {
        auto in = get(p, "InputFolder"), out = get(p, "OutputFile");
        if (in.empty() || out.empty()) return PluginResult::fail("");
        int ver = (get(p, "Version") == "1") ? 1 : 2;
        return BSArchive::pack(in, out, ver) ? PluginResult::ok() : PluginResult::fail("");
    }
};
REGISTER_PLUGIN(BSAPackPlugin, "bs.bsa.encode")

class BSGDecodePlugin : public IFunctionPlugin {
public:
    PluginResult execute(const std::map<std::string, std::string>& p) override {
        auto in = get(p, "InputFile"), out = get(p, "OutputFile");
        if (in.empty() || out.empty()) return PluginResult::fail("");
        auto data = BSGraphics::decodeToPng(FileUtils::readFileBytes(in));
        return (!data.empty()) ? writeBytes(out, data) : PluginResult::fail("");
    }
};
REGISTER_PLUGIN(BSGDecodePlugin, "bs.bsg.decode")

class BSGEncodePlugin : public IFunctionPlugin {
public:
    PluginResult execute(const std::map<std::string, std::string>& p) override {
        auto in = get(p, "InputFile"), out = get(p, "OutputFile");
        if (in.empty() || out.empty()) return PluginResult::fail("");
        auto data = BSGraphics::encodeFromPng(FileUtils::readFileBytes(in));
        return (!data.empty()) ? writeBytes(out, data) : PluginResult::fail("");
    }
};
REGISTER_PLUGIN(BSGEncodePlugin, "bs.bsg.encode")
