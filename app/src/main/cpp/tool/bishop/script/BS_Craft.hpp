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
#include <map>
#include <sstream>
#include <string_view>
#include "common/file_utils.hpp"

class BSCrafter {
public:
    static void merge(const std::string& originalTxtPath, const std::string& splitDir, const std::string& outputTxtPath) {
        std::map<std::string, std::string> transOrig, transTrans;
        auto files = FileUtils::collectFiles(splitDir);
        
        std::string_view tagOrig = "◇";
        std::string_view tagTrans = "◆";

        for (const auto& f : files) {
            if (FileUtils::getFileExtension(f) != ".txt") continue;
            std::istringstream stream(FileUtils::readTextFile(f));
            std::string line;
            while (std::getline(stream, line)) {
                if (!line.empty() && line.back() == '\r') line.pop_back();
                if (line.empty()) continue;

                if (line.starts_with(tagOrig)) {
                    size_t endPos = line.find(tagOrig, tagOrig.length());
                    if (endPos != std::string::npos) {
                        std::string id = line.substr(tagOrig.length(), endPos - tagOrig.length());
                        transOrig[id] = line.substr(endPos + tagOrig.length());
                    }
                } else if (line.starts_with(tagTrans)) {
                    size_t endPos = line.find(tagTrans, tagTrans.length());
                    if (endPos != std::string::npos) {
                        std::string id = line.substr(tagTrans.length(), endPos - tagTrans.length());
                        transTrans[id] = line.substr(endPos + tagTrans.length());
                    }
                }
            }
        }

        std::istringstream inStream(FileUtils::readTextFile(originalTxtPath));
        std::ostringstream outStream;
        std::string line;
        
        while (std::getline(inStream, line)) {
            if (!line.empty() && line.back() == '\r') line.pop_back();
            if (line.empty()) {
                outStream << "\n";
                continue;
            }

            if (line.starts_with(tagOrig)) {
                size_t endPos = line.find(tagOrig, tagOrig.length());
                if (endPos != std::string::npos) {
                    std::string id = line.substr(tagOrig.length(), endPos - tagOrig.length());
                    std::string val = line.substr(endPos + tagOrig.length());
                    outStream << tagOrig << id << tagOrig << (transOrig.count(id) ? transOrig[id] : val) << "\n";
                    continue;
                }
            } else if (line.starts_with(tagTrans)) {
                size_t endPos = line.find(tagTrans, tagTrans.length());
                if (endPos != std::string::npos) {
                    std::string id = line.substr(tagTrans.length(), endPos - tagTrans.length());
                    std::string val = line.substr(endPos + tagTrans.length());
                    outStream << tagTrans << id << tagTrans << (transTrans.count(id) ? transTrans[id] : val) << "\n";
                    continue;
                }
            }
            outStream << line << "\n";
        }
        FileUtils::writeTextFile(outputTxtPath, outStream.str());
    }
};
