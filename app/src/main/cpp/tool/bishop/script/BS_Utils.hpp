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
#include <cstdint>
#include <span>
#include "common/jni_helper.hpp"

class BSUtils {
public:
    static size_t getAlignedValue(size_t value, size_t alignment) {
        return (value + alignment - 1) & ~(alignment - 1);
    }
    
    static std::string utf16leToUtf8(std::span<const uint8_t> data) {
        std::string result;
        for (size_t i = 0; i + 1 < data.size(); i += 2) {
            uint16_t wc = data[i] | (data[i + 1] << 8);
            if (wc == 0) break;
            if (wc < 0x80) {
                result += static_cast<char>(wc);
            } else if (wc < 0x800) {
                result += static_cast<char>(0xC0 | (wc >> 6));
                result += static_cast<char>(0x80 | (wc & 0x3F));
            } else {
                result += static_cast<char>(0xE0 | (wc >> 12));
                result += static_cast<char>(0x80 | ((wc >> 6) & 0x3F));
                result += static_cast<char>(0x80 | (wc & 0x3F));
            }
        }
        return result;
    }

    static std::vector<uint8_t> utf8ToUtf16le(std::string_view str) {
        std::vector<uint8_t> result;
        result.reserve(str.size() * 2);
        for (size_t i = 0; i < str.length(); ) {
            uint32_t cp = 0;
            uint8_t c = str[i];
            if ((c & 0x80) == 0) { cp = c; i += 1; }
            else if ((c & 0xE0) == 0xC0) { cp = (c & 0x1F) << 6 | (str[i+1] & 0x3F); i += 2; }
            else if ((c & 0xF0) == 0xE0) { cp = (c & 0x0F) << 12 | (str[i+1] & 0x3F) << 6 | (str[i+2] & 0x3F); i += 3; }
            else { i += 1; continue; }
            result.push_back(static_cast<uint8_t>(cp & 0xFF));
            result.push_back(static_cast<uint8_t>((cp >> 8) & 0xFF));
        }
        return result;
    }

    static std::string getCString(std::span<const uint8_t> data, size_t start, int nullSize, const std::string& encoding) {
        size_t j = start;
        if (nullSize == 2) {
            while (j + 1 < data.size() && (data[j] != 0 || data[j + 1] != 0)) j += 2;
        } else {
            while (j < data.size() && data[j] != 0) j += 1;
        }
        if (j == start) return "";
        auto span = data.subspan(start, j - start);
        
        if (encoding == "utf-16-le") return utf16leToUtf8(span);
        
        bool attached = false;
        JNIEnv* env = JniHelper::getEnv(attached);
        if (!env) return "";
        std::vector<uint8_t> bytes(span.begin(), span.end());
        std::string res = JniHelper::decodeString(env, bytes, encoding);
        JniHelper::detachEnv(attached);
        
        return res;
    }

    static std::vector<uint8_t> encodeString(std::string_view str, const std::string& encoding) {
        if (encoding == "utf-16-le") return utf8ToUtf16le(str);
        
        bool attached = false;
        JNIEnv* env = JniHelper::getEnv(attached);
        if (!env) return {};
        std::vector<uint8_t> res = JniHelper::encodeString(env, std::string(str), encoding);
        JniHelper::detachEnv(attached);
        
        return res;
    }
};
