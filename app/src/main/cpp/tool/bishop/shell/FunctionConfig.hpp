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
#include <algorithm>

struct FunctionParam {
    std::string name;
    std::string type;
    std::string defaultValue;

    static inline FunctionParam parse(const std::string& name, const std::string& spec) {
        FunctionParam p;
        p.name = name;
        auto open  = spec.find('(');
        auto close = spec.find(')');
        if (open != std::string::npos && close != std::string::npos) {
            p.type         = spec.substr(0, open);
            p.defaultValue = (close > open + 1) ? spec.substr(open + 1, close - open - 1) : "";
        } else {
            p.type = spec;
        }
        return p;
    }
};

struct FunctionConfig {
    std::string              comment;
    std::string              inputExt;
    std::string              outputExt;
    std::vector<std::string> funcPath;
    std::vector<FunctionParam> params;

    bool isInputFolder  = false;
    bool isOutputFolder = false;
    std::string cleanInputExt;
    std::string cleanOutputExt;

    FunctionConfig() = default;

    std::string getFuncName() const {
        std::string r;
        for (auto& p : funcPath) r += ':' + p;
        return r;
    }

    void parseExtensions() {
        auto strip = [](std::string ext, bool& isFolder) -> std::string {
            auto pos = ext.find("(dir)");
            if (pos != std::string::npos) {
                isFolder = true;
                ext.erase(pos, 5);
            } else {
                isFolder = false;
            }
            return ext;
        };
        cleanInputExt  = strip(inputExt,  isInputFolder);
        cleanOutputExt = strip(outputExt, isOutputFolder);
    }

    bool matchesInput(const std::string& path, bool isDirectory) const {
        if (isInputFolder != isDirectory) return false;
        if (cleanInputExt.empty()) return true;
        return endsWithExt(path, cleanInputExt);
    }
    
    std::string generateOutputPath(const std::string& inputPath) const {
        if (!cleanInputExt.empty() && !cleanOutputExt.empty()) {
            if (endsWithExt(inputPath, cleanInputExt))
                return inputPath.substr(0, inputPath.size() - cleanInputExt.size()) + cleanOutputExt;
        } else if (!cleanInputExt.empty() && cleanOutputExt.empty()) {
        
            if (endsWithExt(inputPath, cleanInputExt))
                return inputPath.substr(0, inputPath.size() - cleanInputExt.size());
        } else if (cleanInputExt.empty() && !cleanOutputExt.empty()) {
            return inputPath + cleanOutputExt;
        }
        return inputPath;
    }

private:
    static bool endsWithExt(const std::string& s, const std::string& ext) {
        if (ext.empty()) return true;
        if (s.size() < ext.size()) return false;
        std::string sl = s, el = ext;
        std::transform(sl.begin(), sl.end(), sl.begin(), ::tolower);
        std::transform(el.begin(), el.end(), el.begin(), ::tolower);
        return sl.compare(sl.size() - el.size(), el.size(), el) == 0;
    }
};