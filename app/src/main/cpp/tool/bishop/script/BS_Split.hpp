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
#include <string_view>
#include "common/file_utils.hpp"

class BSSplitter {
public:
    static void split(const std::string& inputTxtPath, const std::string& outputDir) {
        std::string content = FileUtils::readTextFile(inputTxtPath);
        if (content.empty()) return;

        std::string normalized;
        normalized.reserve(content.size());
        for (char c : content) {
            if (c != '\r') normalized += c;
        }

        std::map<std::string, std::vector<std::string_view>> speakerFiles;
        std::vector<std::string_view> blocks;
        
        std::string_view view(normalized);
        size_t start = 0;
        while (start < view.size()) {
            size_t pos = view.find("\n\n", start);
            if (pos == std::string_view::npos) {
                std::string_view block = view.substr(start);
                if (!block.empty() && block.find_first_not_of(" \n\t") != std::string_view::npos) {
                    blocks.push_back(block);
                }
                break;
            }
            std::string_view block = view.substr(start, pos - start);
            if (!block.empty() && block.find_first_not_of(" \n\t") != std::string_view::npos) {
                blocks.push_back(block);
            }
            start = pos + 2;
        }

        std::string_view tagOrigA = "◇A";
        std::string_view tagOrigB = "◇B";
        std::string_view tagSymbol = "◇";

        for (size_t i = 0; i < blocks.size(); ++i) {
            std::string_view block = blocks[i];
            std::string speakerId = "Narration";
            
            if (block.starts_with(tagOrigA)) {
                size_t idEnd = block.find(tagSymbol, tagOrigA.length());
                size_t nlPos = block.find('\n'); 
                
                if (idEnd != std::string_view::npos && (nlPos == std::string_view::npos || idEnd < nlPos)) {
                    speakerId = std::string(block.substr(tagOrigA.length(), idEnd - tagOrigA.length()));
                    
                    if (i + 1 < blocks.size() && blocks[i + 1].starts_with(tagOrigB)) {
                        speakerFiles[speakerId].push_back(block);
                        speakerFiles[speakerId].push_back(blocks[i + 1]);
                        i++;
                        continue;
                    }
                }
            }
            speakerFiles[speakerId].push_back(block);
        }

        FileUtils::createDirectory(outputDir);

        for (const auto& [id, texts] : speakerFiles) {
            std::string filename = id == "Narration" ? "00_Narration.txt" : id + ".txt";
            
            if (id != "Narration" && !texts.empty()) {
                std::string_view firstBlock = texts[0];
                size_t idEnd = firstBlock.find(tagSymbol, tagOrigA.length());
                size_t nlPos = firstBlock.find('\n');
                
                if (idEnd != std::string_view::npos && (nlPos == std::string_view::npos || idEnd < nlPos)) {
                    size_t nameStart = idEnd + tagSymbol.length();
                    size_t nameLen = (nlPos == std::string_view::npos) ? std::string_view::npos : nlPos - nameStart;
                    std::string_view nameView = firstBlock.substr(nameStart, nameLen);
                    
                    std::string name;
                    for (char c : nameView) {
                        if (c != '\\' && c != '/' && c != '*' && c != '?' && c != '"' && c != '<' && c != '>' && c != '|' && c != ':') {
                            name += c;
                        }
                    }
                    if (!name.empty()) {
                        filename = id + "_" + name + ".txt";
                    }
                }
            }
            
            std::string outPath = FileUtils::joinPath(outputDir, filename);
            
            size_t totalSize = 0;
            for (auto t : texts) totalSize += t.size() + 2;
            
            std::string outContent;
            outContent.reserve(totalSize);
            
            for (auto t : texts) {
                outContent.append(t);
                outContent.append("\n\n");
            }
            
            FileUtils::writeTextFile(outPath, outContent);
        }
    }
};
