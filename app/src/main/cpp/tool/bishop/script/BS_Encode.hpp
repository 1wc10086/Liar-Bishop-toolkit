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
#include "BS_Types.hpp"
#include "BS_Utils.hpp"
#include "common/binary_stream.hpp"
#include <regex>
#include <map>

class BSEncoder {
public:
    static void parseTranslation(const std::string& txt, std::map<uint32_t, std::string>& charNames, std::map<uint32_t, std::string>& msgs) {
        std::regex rx(R"(◆([AB])([0-9A-Fa-f]+)◆(.*))");
        std::sregex_iterator next(txt.begin(), txt.end(), rx), end;
        while (next != end) {
            std::smatch m = *next++;
            uint32_t index = std::stoul(m[2].str(), nullptr, 16);
            std::string val = m[3].str();
            if (m[1].str() == "A") charNames[index] = val;
            else msgs[index] = val;
        }
    }

    static std::vector<uint8_t> importBSX(const BSXScriptContext& ctx, const std::string& transTxt) {
        std::map<uint32_t, std::string> charMap, msgMap;
        parseTranslation(transTxt, charMap, msgMap);

        std::vector<uint8_t> charData;
        std::vector<uint32_t> newCharOffsets;
        for (size_t i = 0; i < ctx.charNameOffsets.size(); ++i) {
            std::string s = charMap.count(i) ? charMap[i] : BSUtils::getCString(ctx.buffer, ctx.charNameOffsets[i], 2, "utf-16-le");
            newCharOffsets.push_back(charData.size() / 2);
            auto u16 = BSUtils::encodeString(s, "utf-16-le");
            charData.insert(charData.end(), u16.begin(), u16.end());
            charData.push_back(0); charData.push_back(0);
        }

        std::vector<uint8_t> msgData;
        std::vector<uint32_t> newMsgOffsets;
        for (size_t i = 0; i < ctx.msgOffsets.size(); ++i) {
            std::string s = msgMap.count(i) ? msgMap[i] : BSUtils::getCString(ctx.buffer, ctx.msgOffsets[i], 2, "utf-16-le");
            newMsgOffsets.push_back(msgData.size() / 2);
            auto u16 = BSUtils::encodeString(s, "utf-16-le");
            msgData.insert(msgData.end(), u16.begin(), u16.end());
            msgData.push_back(0); msgData.push_back(0);
        }

        UnifiedBinaryStream out(UnifiedBinaryStream::Mode::Write);
        out.writeBytes(ctx.buffer.data(), ctx.charNameListOffset);
        
        auto alignStream = [&]() {
            size_t pad = BSUtils::getAlignedValue(out.getPosition(), 16) - out.getPosition();
            for (size_t i = 0; i < pad; ++i) out.writeUInt8(0);
        };

        uint32_t newCharListOff = out.getPosition();
        for (auto v : newCharOffsets) out.writeInt32(v);
        alignStream();
        
        uint32_t newCharBlockOff = out.getPosition();
        out.writeBytes(charData);
        uint32_t charBlockSize = charData.size();
        alignStream();
        
        uint32_t newMsgListOff = out.getPosition();
        for (auto v : newMsgOffsets) out.writeInt32(v);
        alignStream();
        
        uint32_t newMsgBlockOff = out.getPosition();
        out.writeBytes(msgData);
        uint32_t msgBlockSize = msgData.size();

        uint8_t* ptr = out.getData().data();
        if (ctx.versionMajor >= 3) {
            UnifiedBinaryStream::int32ToBytes(newCharListOff, ptr + 0x88);
            UnifiedBinaryStream::int32ToBytes(newCharOffsets.size() * 4, ptr + 0x8C);
            UnifiedBinaryStream::int32ToBytes(newCharBlockOff, ptr + 0x90);
            UnifiedBinaryStream::int32ToBytes(charBlockSize, ptr + 0x94);
            UnifiedBinaryStream::int32ToBytes(newMsgListOff, ptr + 0x98);
            UnifiedBinaryStream::int32ToBytes(newMsgOffsets.size() * 4, ptr + 0x9C);
            UnifiedBinaryStream::int32ToBytes(newMsgBlockOff, ptr + 0xA0);
            UnifiedBinaryStream::int32ToBytes(msgBlockSize, ptr + 0xA4);
        } else {
            UnifiedBinaryStream::int32ToBytes(newCharListOff, ptr + 0x74);
            UnifiedBinaryStream::int32ToBytes(newCharOffsets.size() * 4, ptr + 0x78);
            UnifiedBinaryStream::int32ToBytes(newCharBlockOff, ptr + 0x7C);
            UnifiedBinaryStream::int32ToBytes(charBlockSize, ptr + 0x80);
            UnifiedBinaryStream::int32ToBytes(newMsgListOff, ptr + 0x84);
            UnifiedBinaryStream::int32ToBytes(newMsgOffsets.size() * 4, ptr + 0x88);
            UnifiedBinaryStream::int32ToBytes(newMsgBlockOff, ptr + 0x8C);
            UnifiedBinaryStream::int32ToBytes(msgBlockSize, ptr + 0x90);
        }
        return out.toByteArray();
    }

    static std::vector<uint8_t> importBS(const BSScriptContext& ctx, const std::string& transTxt) {
        std::map<uint32_t, std::string> charMap, msgMap;
        parseTranslation(transTxt, charMap, msgMap);

        std::vector<uint8_t> charData;
        std::vector<uint32_t> newCharOffsets;
        for (size_t i = 0; i < ctx.charNameOffsets.size(); ++i) {
            std::string s = charMap.count(i) ? charMap[i] : BSUtils::getCString(ctx.buffer, ctx.charNameOffsets[i], 1, ctx.encoding);
            newCharOffsets.push_back(charData.size());
            auto enc = BSUtils::encodeString(s, ctx.encoding);
            charData.insert(charData.end(), enc.begin(), enc.end());
            charData.push_back(0);
        }

        std::vector<uint8_t> msgData;
        std::vector<uint32_t> newMsgOffsets;
        for (size_t i = 0; i < ctx.msgOffsets.size(); ++i) {
            std::string s = msgMap.count(i) ? msgMap[i] : BSUtils::getCString(ctx.buffer, ctx.msgOffsets[i], 1, ctx.encoding);
            newMsgOffsets.push_back(msgData.size());
            auto enc = BSUtils::encodeString(s, ctx.encoding);
            msgData.insert(msgData.end(), enc.begin(), enc.end());
            msgData.push_back(0);
        }

        UnifiedBinaryStream out(UnifiedBinaryStream::Mode::Write);
        out.writeBytes(ctx.buffer.data(), ctx.charNameListOffset);
        
        auto alignStream = [&]() {
            size_t pad = BSUtils::getAlignedValue(out.getPosition(), 16) - out.getPosition();
            for (size_t i = 0; i < pad; ++i) out.writeUInt8(0);
        };

        uint32_t newCharListOff = out.getPosition();
        for (auto v : newCharOffsets) out.writeInt32(v);
        alignStream();
        
        uint32_t newCharBlockOff = out.getPosition();
        out.writeBytes(charData);
        uint32_t charBlockSize = charData.size();
        alignStream();
        
        uint32_t newMsgListOff = out.getPosition();
        for (auto v : newMsgOffsets) out.writeInt32(v);
        alignStream();
        
        uint32_t newMsgBlockOff = out.getPosition();
        out.writeBytes(msgData);
        uint32_t msgBlockSize = msgData.size();

        uint8_t* ptr = out.getData().data();
        UnifiedBinaryStream::int32ToBytes(newCharListOff, ptr + 0x74);
        UnifiedBinaryStream::int32ToBytes(newCharOffsets.size() * 4, ptr + 0x78);
        UnifiedBinaryStream::int32ToBytes(newCharBlockOff, ptr + 0x7C);
        UnifiedBinaryStream::int32ToBytes(charBlockSize, ptr + 0x80);
        UnifiedBinaryStream::int32ToBytes(newMsgListOff, ptr + 0x84);
        UnifiedBinaryStream::int32ToBytes(newMsgOffsets.size() * 4, ptr + 0x88);
        UnifiedBinaryStream::int32ToBytes(newMsgBlockOff, ptr + 0x8C);
        UnifiedBinaryStream::int32ToBytes(msgBlockSize, ptr + 0x90);
        
        return out.toByteArray();
    }
};
