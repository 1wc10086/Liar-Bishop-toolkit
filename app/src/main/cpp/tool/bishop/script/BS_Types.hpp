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
#include <vector>
#include <string>
#include <cstdint>

struct BSXScriptContext {
    std::vector<uint8_t> buffer;
    int versionMajor = 3;
    
    size_t codeBlockOffset = 0;
    size_t codeBlockSize = 0;
    
    size_t charNameListOffset = 0;
    size_t charNameListSize = 0;
    size_t charNameBlockOffset = 0;
    
    size_t msgListOffset = 0;
    size_t msgListSize = 0;
    size_t msgBlockOffset = 0;
    
    std::vector<size_t> charNameOffsets;
    std::vector<size_t> msgOffsets;
};

struct BSScriptContext {
    std::vector<uint8_t> buffer;
    std::string encoding = "Shift_JIS";
    
    size_t charNameListOffset = 0;
    size_t charNameListSize = 0;
    size_t charNameBlockOffset = 0;
    
    size_t msgListOffset = 0;
    size_t msgListSize = 0;
    size_t msgBlockOffset = 0;
    
    std::vector<size_t> charNameOffsets;
    std::vector<size_t> msgOffsets;
};
