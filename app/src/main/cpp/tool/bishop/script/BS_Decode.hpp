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
#include <format>
#include <sstream>

class BSDecoder {
public:
    static void loadBSX(const std::vector<uint8_t>& data, BSXScriptContext& ctx) {
        ctx.buffer = data;
        UnifiedBinaryStream rs(data);
        auto headerBytes = rs.readBytes(12);
        std::string header(headerBytes.begin(), headerBytes.end());
        
        if (header.starts_with("BSXScript 3.")) ctx.versionMajor = 3;
        else if (header.starts_with("BSXScript 1.") || header.starts_with("BSXScript 2.")) ctx.versionMajor = 2;
        else throw std::runtime_error("Invalid BSXScript file.");

        if (ctx.versionMajor >= 3) {
            ctx.codeBlockOffset     = UnifiedBinaryStream::bytesToInt32(&data[0x2C]);
            ctx.codeBlockSize       = UnifiedBinaryStream::bytesToInt32(&data[0x30]);
            ctx.charNameListOffset  = UnifiedBinaryStream::bytesToInt32(&data[0x88]);
            ctx.charNameListSize    = UnifiedBinaryStream::bytesToInt32(&data[0x8C]) >> 2;
            ctx.charNameBlockOffset = UnifiedBinaryStream::bytesToInt32(&data[0x90]);
            ctx.msgListOffset       = UnifiedBinaryStream::bytesToInt32(&data[0x98]);
            ctx.msgListSize         = UnifiedBinaryStream::bytesToInt32(&data[0x9C]) >> 2;
            ctx.msgBlockOffset      = UnifiedBinaryStream::bytesToInt32(&data[0xA0]);
        } else {
            ctx.codeBlockOffset     = UnifiedBinaryStream::bytesToInt32(&data[0x28]);
            ctx.codeBlockSize       = UnifiedBinaryStream::bytesToInt32(&data[0x2C]);
            ctx.charNameListOffset  = UnifiedBinaryStream::bytesToInt32(&data[0x74]);
            ctx.charNameListSize    = UnifiedBinaryStream::bytesToInt32(&data[0x78]) >> 2;
            ctx.charNameBlockOffset = UnifiedBinaryStream::bytesToInt32(&data[0x7C]);
            ctx.msgListOffset       = UnifiedBinaryStream::bytesToInt32(&data[0x84]);
            ctx.msgListSize         = UnifiedBinaryStream::bytesToInt32(&data[0x88]) >> 2;
            ctx.msgBlockOffset      = UnifiedBinaryStream::bytesToInt32(&data[0x8C]);
        }

        ctx.charNameOffsets.resize(ctx.charNameListSize);
        for (size_t i = 0; i < ctx.charNameListSize; ++i)
            ctx.charNameOffsets[i] = ctx.charNameBlockOffset + UnifiedBinaryStream::bytesToInt32(&data[ctx.charNameListOffset + 4 * i]) * 2;

        ctx.msgOffsets.resize(ctx.msgListSize);
        for (size_t i = 0; i < ctx.msgListSize; ++i)
            ctx.msgOffsets[i] = ctx.msgBlockOffset + UnifiedBinaryStream::bytesToInt32(&data[ctx.msgListOffset + 4 * i]) * 2;
    }

    static std::string exportBSXText(const BSXScriptContext& ctx) {
        std::ostringstream out;
        std::span<const uint8_t> code(ctx.buffer.data() + ctx.codeBlockOffset, ctx.codeBlockSize);
        size_t addr = 0;

        auto dumpMsg = [&](size_t msgAddr) {
            int32_t mesgId = -1, charId = -1;
            uint8_t msgType = code[msgAddr];
            if (msgType == 0) mesgId = UnifiedBinaryStream::bytesToInt32(&code[msgAddr + 1]);
            else if (msgType >= 1 && msgType <= 3) {
                mesgId = UnifiedBinaryStream::bytesToInt32(&code[msgAddr + 1]);
                charId = UnifiedBinaryStream::bytesToInt32(&code[msgAddr + 5]);
            }

            if (charId != -1 && charId < ctx.charNameOffsets.size()) {
                std::string s = BSUtils::getCString(ctx.buffer, ctx.charNameOffsets[charId], 2, "utf-16-le");
                if (!s.empty()) out << std::format("◇A{:07X}◇{}\n◆A{:07X}◆{}\n\n", (uint32_t)charId, s, (uint32_t)charId, s);
            }
            if (mesgId != -1 && mesgId < ctx.msgOffsets.size()) {
                std::string s = BSUtils::getCString(ctx.buffer, ctx.msgOffsets[mesgId], 2, "utf-16-le");
                if (!s.empty()) out << std::format("◇B{:07X}◇{}\n◆B{:07X}◆{}\n\n", (uint32_t)mesgId, s, (uint32_t)mesgId, s);
            }
        };

        while (addr < code.size()) {
            uint8_t op = code[addr];
            if (op <= 0x02) addr += 1;
            else if (op >= 0x03 && op <= 0x09) addr += 5;
            else if (op == 0x0A || op == 0x0B) addr += 1;
            else if ((op >= 0x0C && op <= 0x19) || (op >= 0x3A && op <= 0x3C)) addr += 18;
            else if (op == 0x1A || op == 0x1B || op == 0x1C) addr += 12;
            else if (op == 0x1D) {
                dumpMsg(addr + 1);
                uint8_t v2 = code[addr + 1];
                int32_t v1 = v2 > 1 ? 4 * UnifiedBinaryStream::bytesToInt32(&code[addr + 10]) : 0;
                addr += v1 + 4 * v2 + 6;
            }
            else if (op >= 0x1E && op <= 0x32) addr += 1;
            else if (op == 0x33) addr += 13;
            else if (op == 0x34 || op == 0x36 || op == 0x38) addr += 5;
            else if (op == 0x35 || op == 0x37 || op == 0x39) addr += 1;
            else if (op == 0x3D) addr += 12;
            else if (op == 0x3E) addr += 5 + 4 * UnifiedBinaryStream::bytesToInt32(&code[addr + 1]);
            else if (op >= 0x3F && op <= 0x41) addr += 1;
            else break;
        }
        return out.str();
    }

    static void loadBS(const std::vector<uint8_t>& data, BSScriptContext& ctx, const std::string& encoding) {
        ctx.buffer = data;
        ctx.encoding = encoding;
        UnifiedBinaryStream rs(data);
        
        auto headerBytes = rs.readBytes(9);
        std::string header(headerBytes.begin(), headerBytes.end());
        if (!header.starts_with("BSScript ")) throw std::runtime_error("Invalid BSScript file.");

        ctx.charNameListOffset  = UnifiedBinaryStream::bytesToInt32(&data[0x74]);
        ctx.charNameListSize    = UnifiedBinaryStream::bytesToInt32(&data[0x78]) >> 2;
        ctx.charNameBlockOffset = UnifiedBinaryStream::bytesToInt32(&data[0x7C]);
        
        ctx.msgListOffset       = UnifiedBinaryStream::bytesToInt32(&data[0x84]);
        ctx.msgListSize         = UnifiedBinaryStream::bytesToInt32(&data[0x88]) >> 2;
        ctx.msgBlockOffset      = UnifiedBinaryStream::bytesToInt32(&data[0x8C]);

        ctx.charNameOffsets.resize(ctx.charNameListSize);
        for (size_t i = 0; i < ctx.charNameListSize; ++i)
            ctx.charNameOffsets[i] = ctx.charNameBlockOffset + UnifiedBinaryStream::bytesToInt32(&data[ctx.charNameListOffset + 4 * i]);

        ctx.msgOffsets.resize(ctx.msgListSize);
        for (size_t i = 0; i < ctx.msgListSize; ++i)
            ctx.msgOffsets[i] = ctx.msgBlockOffset + UnifiedBinaryStream::bytesToInt32(&data[ctx.msgListOffset + 4 * i]);
    }

    static std::string exportBSText(const BSScriptContext& ctx) {
        std::ostringstream out;
        for (size_t i = 0; i < ctx.charNameOffsets.size(); ++i) {
            std::string s = BSUtils::getCString(ctx.buffer, ctx.charNameOffsets[i], 1, ctx.encoding);
            if (!s.empty()) out << std::format("◇A{:07X}◇{}\n◆A{:07X}◆{}\n\n", (uint32_t)i, s, (uint32_t)i, s);
        }
        for (size_t i = 0; i < ctx.msgOffsets.size(); ++i) {
            std::string s = BSUtils::getCString(ctx.buffer, ctx.msgOffsets[i], 1, ctx.encoding);
            if (!s.empty()) out << std::format("◇B{:07X}◇{}\n◆B{:07X}◆{}\n\n", (uint32_t)i, s, (uint32_t)i, s);
        }
        return out.str();
    }
};
