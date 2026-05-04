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
#include <string_view>
#include <cstdint>
#include <fstream>
#include <stdexcept>
#include <algorithm>
#include <span>
#include <bit>

class UnifiedBinaryStream {
public:
    enum class Endian {
        Little,
        Big
    };
    
    enum class Mode {
        Read,
        Write
    };

private:
    std::vector<uint8_t> writeBuffer;
    
    const uint8_t* readPtr;
    size_t readSize;
    
    size_t position;
    Endian endian;
    Mode mode;
    bool hasError;
    std::vector<uint8_t> headerBackup;
    
    void ensureCapacity(size_t size) {
        if (mode == Mode::Write) {
            size_t required = position + size;
            if (writeBuffer.size() < required) {
                if (writeBuffer.capacity() < required) {
                    writeBuffer.reserve(std::max(writeBuffer.capacity() * 2, required));
                }
                writeBuffer.resize(required);
            }
        }
    }
    
    [[nodiscard]] bool canRead(size_t bytes) const noexcept {
        if (hasError) return false;
        return (mode == Mode::Read) ? (position + bytes <= readSize) 
                                    : (position + bytes <= writeBuffer.size());
    }
    
    [[nodiscard]] const uint8_t* getDataPtr() const noexcept {
        return mode == Mode::Read ? readPtr : writeBuffer.data();
    }

    [[nodiscard]] std::string readStringRaw(size_t length) {
        if (!canRead(length)) {
            hasError = true;
            return "";
        }
        std::string result(reinterpret_cast<const char*>(getDataPtr() + position), length);
        position += length;
        return result;
    }

    void writeStringRaw(std::string_view str) {
        if (str.empty()) return;
        try {
            ensureCapacity(str.length());
            std::memcpy(writeBuffer.data() + position, str.data(), str.length());
            position += str.length();
        } catch (...) {
            hasError = true;
        }
    }

public:
    explicit UnifiedBinaryStream(Mode m = Mode::Write, Endian e = Endian::Little) noexcept
        : readPtr(nullptr), readSize(0), position(0), endian(e), mode(m), hasError(false) {}
    
    UnifiedBinaryStream(std::span<const uint8_t> data, Endian e = Endian::Little) noexcept
        : readPtr(data.data()), readSize(data.size()), position(0), 
          endian(e), mode(Mode::Read), hasError(false) {}
          
    UnifiedBinaryStream(const uint8_t* data, size_t size, Endian e = Endian::Little) noexcept
        : UnifiedBinaryStream(std::span<const uint8_t>(data, size), e) {}
    
    explicit UnifiedBinaryStream(const std::string& filename, Endian e = Endian::Little)
        : readPtr(nullptr), readSize(0), position(0), endian(e), mode(Mode::Read), hasError(false) {
        std::ifstream file(filename, std::ios::binary | std::ios::ate);
        if (file) {
            size_t size = static_cast<size_t>(file.tellg());
            file.seekg(0, std::ios::beg);
            writeBuffer.resize(size);
            file.read(reinterpret_cast<char*>(writeBuffer.data()), size);
            readPtr = writeBuffer.data();
            readSize = size;
        } else {
            hasError = true;
        }
    }
    
    void setEndian(Endian e) noexcept { endian = e; }
    [[nodiscard]] Endian getEndian() const noexcept { return endian; }
    
    void setMode(Mode m) noexcept { mode = m; }
    [[nodiscard]] Mode getMode() const noexcept { return mode; }
    
    [[nodiscard]] size_t getPosition() const noexcept { return position; }
    void setPosition(size_t pos) noexcept { position = pos; }
    
    [[nodiscard]] size_t getLength() const noexcept { return mode == Mode::Read ? readSize : writeBuffer.size(); }
    
    [[nodiscard]] bool hasErrorOccurred() const noexcept { return hasError; }
    void clearError() noexcept { hasError = false; }
    
    void setReadBuffer(std::span<const uint8_t> data) noexcept {
        mode = Mode::Read;
        readPtr = data.data();
        readSize = data.size();
        position = 0;
        hasError = false;
    }
    
    void setReadBuffer(const uint8_t* data, size_t size) noexcept { setReadBuffer(std::span<const uint8_t>(data, size)); }
    void setReadBuffer(const std::vector<uint8_t>& data) noexcept { setReadBuffer(std::span<const uint8_t>(data)); }
    
    void backupHeader(size_t headerSize) {
        const uint8_t* ptr = getDataPtr();
        if (getLength() >= headerSize) {
            headerBackup.assign(ptr, ptr + headerSize);
        }
    }
    
    [[nodiscard]] const std::vector<uint8_t>& getHeaderBackup() const noexcept { return headerBackup; }
    
    void reserveHeader(size_t headerSize) {
        if (mode == Mode::Write && position == 0) {
            writeBuffer.resize(headerSize, 0);
            position = headerSize;
        }
    }
    
    [[nodiscard]] uint8_t peekUInt8(size_t pos) const noexcept { return pos >= getLength() ? 0 : getDataPtr()[pos]; }
    [[nodiscard]] const uint8_t* getBufferPtr() const noexcept { return getDataPtr(); }
    [[nodiscard]] bool checkBounds(size_t pos, size_t required) const noexcept { return pos + required <= getLength(); }
    
    [[nodiscard]] std::vector<uint8_t> readBytes(size_t size) {
        if (mode != Mode::Read || !canRead(size)) {
            hasError = true;
            return {};
        }
        std::vector<uint8_t> result(readPtr + position, readPtr + position + size);
        position += size;
        return result;
    }
    
    void verifyBytes(std::span<const uint8_t> expected) {
        auto actual = readBytes(expected.size());
        if (hasError) return;
        if (!std::ranges::equal(actual, expected)) {
            hasError = true;
            throw std::runtime_error("Byte verification failed");
        }
    }
    
    void verifyBytes(const uint8_t* expected, size_t size) { verifyBytes(std::span<const uint8_t>(expected, size)); }
    
    [[nodiscard]] int8_t readInt8() { return static_cast<int8_t>(readUInt8()); }
    
    [[nodiscard]] uint8_t readUInt8() {
        if (!canRead(1)) { hasError = true; return 0; }
        return readPtr[position++];
    }
    
    [[nodiscard]] int16_t readInt16() { return static_cast<int16_t>(readUInt16()); }
    
    [[nodiscard]] uint16_t readUInt16() {
        if (!canRead(2)) { hasError = true; return 0; }
        const uint8_t* ptr = getDataPtr();
        uint16_t value = static_cast<uint16_t>(
            static_cast<uint32_t>(ptr[position]) | 
            (static_cast<uint32_t>(ptr[position + 1]) << 8)
        );
        position += 2;
        return endian == Endian::Big ? std::byteswap(value) : value;
    }
    
    [[nodiscard]] int32_t readInt32() { return static_cast<int32_t>(readUInt32()); }
    
    [[nodiscard]] uint32_t readUInt32() {
        if (!canRead(4)) { hasError = true; return 0; }
        const uint8_t* ptr = getDataPtr();
        uint32_t value = static_cast<uint32_t>(ptr[position]) | 
                         (static_cast<uint32_t>(ptr[position + 1]) << 8) | 
                         (static_cast<uint32_t>(ptr[position + 2]) << 16) | 
                         (static_cast<uint32_t>(ptr[position + 3]) << 24);
        position += 4;
        return endian == Endian::Big ? std::byteswap(value) : value;
    }
    
    [[nodiscard]] int32_t peekInt32() {
        size_t oldPos = position;
        int32_t value = readInt32();
        position = oldPos;
        return value;
    }
    
    [[nodiscard]] int64_t readInt64() { return static_cast<int64_t>(readUInt64()); }
    
    [[nodiscard]] uint64_t readUInt64() {
        if (!canRead(8)) { hasError = true; return 0; }
        const uint8_t* ptr = getDataPtr();
        uint64_t value = static_cast<uint64_t>(ptr[position]) | 
                         (static_cast<uint64_t>(ptr[position + 1]) << 8) | 
                         (static_cast<uint64_t>(ptr[position + 2]) << 16) | 
                         (static_cast<uint64_t>(ptr[position + 3]) << 24) |
                         (static_cast<uint64_t>(ptr[position + 4]) << 32) |
                         (static_cast<uint64_t>(ptr[position + 5]) << 40) |
                         (static_cast<uint64_t>(ptr[position + 6]) << 48) |
                         (static_cast<uint64_t>(ptr[position + 7]) << 56);
        position += 8;
        return endian == Endian::Big ? std::byteswap(value) : value;
    }
    
    [[nodiscard]] float readFloat32() {
        if (!canRead(4)) { hasError = true; return 0.0f; }
        const uint8_t* ptr = getDataPtr();
        // 【关键修复】同步修复 float 的解包 UB
        uint32_t tmp = static_cast<uint32_t>(ptr[position]) | 
                       (static_cast<uint32_t>(ptr[position + 1]) << 8) | 
                       (static_cast<uint32_t>(ptr[position + 2]) << 16) | 
                       (static_cast<uint32_t>(ptr[position + 3]) << 24);
        position += 4;
        if (endian == Endian::Big) tmp = std::byteswap(tmp);
        return std::bit_cast<float>(tmp);
    }
    
    [[nodiscard]] double readDouble() {
        if (!canRead(8)) { hasError = true; return 0.0; }
        const uint8_t* ptr = getDataPtr();
        uint64_t tmp = 0;
        for (int i = 0; i < 8; i++) {
            tmp |= static_cast<uint64_t>(ptr[position + i]) << (i * 8);
        }
        position += 8;
        if (endian == Endian::Big) tmp = std::byteswap(tmp);
        return std::bit_cast<double>(tmp);
    }
    
    [[nodiscard]] bool readBool() {
        if (!canRead(1)) { hasError = true; return false; }
        return readPtr[position++] != 0;
    }
    
    [[nodiscard]] uint16_t readChar() { return readUInt16(); }
    
    [[nodiscard]] int32_t readVarInt32() {
        uint32_t result = 0;
        int shift = 0;
        uint8_t byte;
        do {
            if (!canRead(1)) { hasError = true; return 0; }
            byte = readPtr[position++];
            if (shift < 32) {
                result |= static_cast<uint32_t>(byte & 0x7F) << shift;
            }
            shift += 7;
        } while ((byte & 0x80) != 0);
        return static_cast<int32_t>(result);
    }
    
    [[nodiscard]] int64_t readVarInt64() {
        int64_t result = 0;
        int shift = 0;
        uint8_t byte;
        do {
            if (!canRead(1)) { hasError = true; return 0; }
            byte = readPtr[position++];
            result |= static_cast<int64_t>(byte & 0x7F) << shift;
            shift += 7;
            if (shift >= 64) {
                hasError = true;
                return result;
            }
        } while ((byte & 0x80) != 0);
        return result;
    }
    
    [[nodiscard]] std::string readString() { return readStringByInt32Head(); }
    
    [[nodiscard]] std::string readStringByUInt8Head() {
        uint8_t length = readUInt8();
        return (hasError || length == 0) ? "" : readStringRaw(length);
    }

    [[nodiscard]] std::string readStringByInt16Head() {
    int16_t length = readInt16();
    return (hasError || length <= 0) ? "" : readStringRaw(length);
}

    [[nodiscard]] std::string readStringByInt32Head() {
        int32_t length = readInt32();
        return (hasError || length <= 0) ? "" : readStringRaw(length);
    }
    
    [[nodiscard]] std::string readStringByUInt32Head() {
        uint32_t length = readUInt32();
        return (hasError || length == 0) ? "" : readStringRaw(length);
    }
    
    [[nodiscard]] std::string readStringByVarInt32Head() {
        int32_t length = readVarInt32();
        return (hasError || length <= 0) ? "" : readStringRaw(length);
    }
    
    [[nodiscard]] int8_t readSByte() { return readInt8(); }
    [[nodiscard]] uint8_t readByte() { return readUInt8(); }

    void writeSByte(int8_t value) { writeInt8(value); }
    void writeByte(uint8_t value) { writeUInt8(value); }

    [[nodiscard]] std::string readStringUnicode(size_t charCount) {
        if (!canRead(charCount * 2)) {
            hasError = true;
            return "";
        }
        std::string result;
        result.reserve(charCount); 
        for (size_t i = 0; i < charCount; i++) {
            uint16_t ch = readUInt16();
            if (ch < 0x80) {
                result += static_cast<char>(ch);
            } else if (ch < 0x800) {
                result += static_cast<char>(0xC0 | (ch >> 6));
                result += static_cast<char>(0x80 | (ch & 0x3F));
            } else {
                result += static_cast<char>(0xE0 | (ch >> 12));
                result += static_cast<char>(0x80 | ((ch >> 6) & 0x3F));
                result += static_cast<char>(0x80 | (ch & 0x3F));
            }
        }
        return result;
    }

    void writeStringUnicode(std::string_view str) {
        for (char c : str) writeUInt16(static_cast<uint16_t>(static_cast<unsigned char>(c)));
    }

    void writeBytes(std::span<const uint8_t> data) {
        if (mode != Mode::Write) { hasError = true; return; }
        if (data.empty()) return;
        try {
            ensureCapacity(data.size());
            std::memcpy(writeBuffer.data() + position, data.data(), data.size());
            position += data.size();
        } catch (...) { hasError = true; }
    }
    
    void writeBytes(const uint8_t* data, size_t size) { writeBytes(std::span<const uint8_t>(data, size)); }
    void writeBytes(const std::vector<uint8_t>& data) { writeBytes(std::span<const uint8_t>(data)); }
    
    void writeInt8(int8_t value) { writeUInt8(static_cast<uint8_t>(value)); }
    
    void writeUInt8(uint8_t value) {
        if (mode != Mode::Write) { hasError = true; return; }
        try {
            ensureCapacity(1);
            writeBuffer[position++] = value;
        } catch (...) { hasError = true; }
    }
    
    void writeInt16(int16_t value) { writeUInt16(static_cast<uint16_t>(value)); }
    
    void writeUInt16(uint16_t value) {
        if (mode != Mode::Write) { hasError = true; return; }
        if (endian == Endian::Big) value = std::byteswap(value);
        try {
            ensureCapacity(2);
            writeBuffer[position++] = static_cast<uint8_t>(value & 0xFF);
            writeBuffer[position++] = static_cast<uint8_t>((value >> 8) & 0xFF);
        } catch (...) { hasError = true; }
    }
    
    void writeInt32(int32_t value) { writeUInt32(static_cast<uint32_t>(value)); }
    
    void writeUInt32(uint32_t value) {
        if (mode != Mode::Write) { hasError = true; return; }
        if (endian == Endian::Big) value = std::byteswap(value);
        try {
            ensureCapacity(4);
            writeBuffer[position++] = static_cast<uint8_t>(value & 0xFF);
            writeBuffer[position++] = static_cast<uint8_t>((value >> 8) & 0xFF);
            writeBuffer[position++] = static_cast<uint8_t>((value >> 16) & 0xFF);
            writeBuffer[position++] = static_cast<uint8_t>((value >> 24) & 0xFF);
        } catch (...) { hasError = true; }
    }
    
    void writeInt64(int64_t value) { writeUInt64(static_cast<uint64_t>(value)); }
    
    void writeUInt64(uint64_t value) {
        if (mode != Mode::Write) { hasError = true; return; }
        if (endian == Endian::Big) value = std::byteswap(value);
        try {
            ensureCapacity(8);
            writeBuffer[position++] = static_cast<uint8_t>(value & 0xFF);
            writeBuffer[position++] = static_cast<uint8_t>((value >> 8) & 0xFF);
            writeBuffer[position++] = static_cast<uint8_t>((value >> 16) & 0xFF);
            writeBuffer[position++] = static_cast<uint8_t>((value >> 24) & 0xFF);
            writeBuffer[position++] = static_cast<uint8_t>((value >> 32) & 0xFF);
            writeBuffer[position++] = static_cast<uint8_t>((value >> 40) & 0xFF);
            writeBuffer[position++] = static_cast<uint8_t>((value >> 48) & 0xFF);
            writeBuffer[position++] = static_cast<uint8_t>((value >> 56) & 0xFF);
        } catch (...) { hasError = true; }
    }

    void writeFloat32(float value) {
        if (mode != Mode::Write) { hasError = true; return; }
        try {
            uint32_t tmp = std::bit_cast<uint32_t>(value);
            if (endian == Endian::Big) tmp = std::byteswap(tmp);
            
            ensureCapacity(4);
            writeBuffer[position++] = static_cast<uint8_t>(tmp & 0xFF);
            writeBuffer[position++] = static_cast<uint8_t>((tmp >> 8) & 0xFF);
            writeBuffer[position++] = static_cast<uint8_t>((tmp >> 16) & 0xFF);
            writeBuffer[position++] = static_cast<uint8_t>((tmp >> 24) & 0xFF);
        } catch (...) { hasError = true; }
    }
    
    void writeDouble(double value) {
        if (mode != Mode::Write) { hasError = true; return; }
        try {
            uint64_t tmp = std::bit_cast<uint64_t>(value);
            if (endian == Endian::Big) tmp = std::byteswap(tmp);
            ensureCapacity(8);
            for (int i = 0; i < 8; i++) {
                writeBuffer[position++] = static_cast<uint8_t>((tmp >> (i * 8)) & 0xFF);
            }
        } catch (...) { hasError = true; }
    }
    
    void writeBool(bool value) { writeUInt8(value ? 1 : 0); }
    void writeChar(uint16_t value) { writeUInt16(value); }
    
    void writeVarInt32(int32_t value) {
        if (mode != Mode::Write) { hasError = true; return; }
        try {
            auto uvalue = static_cast<std::make_unsigned_t<int32_t>>(value);
            while (uvalue >= 0x80) {
                ensureCapacity(1);
                writeBuffer[position++] = static_cast<uint8_t>((uvalue & 0x7F) | 0x80);
                uvalue >>= 7;
            }
            ensureCapacity(1);
            writeBuffer[position++] = static_cast<uint8_t>(uvalue);
        } catch (...) { hasError = true; }
    }
    
    void writeVarInt64(int64_t value) {
        if (mode != Mode::Write) { hasError = true; return; }
        try {
            auto uvalue = static_cast<std::make_unsigned_t<int64_t>>(value);
            while (uvalue >= 0x80) {
                ensureCapacity(1);
                writeBuffer[position++] = static_cast<uint8_t>((uvalue & 0x7F) | 0x80);
                uvalue >>= 7;
            }
            ensureCapacity(1);
            writeBuffer[position++] = static_cast<uint8_t>(uvalue);
        } catch (...) { hasError = true; }
    }
    
    void writeString(std::string_view str) { writeStringByUInt32Head(str); }

    void writeStringByUInt8Head(std::string_view str) {
        if (str.length() > 255) { hasError = true; return; }
        writeUInt8(static_cast<uint8_t>(str.length()));
        if (!hasError && !str.empty()) writeStringRaw(str);
    }
    
    void writeStringByInt16Head(std::string_view str) {
        writeInt16(static_cast<int16_t>(str.length()));
        if (!hasError && !str.empty()) writeStringRaw(str);
    }
    
    void writeStringByInt32Head(std::string_view str) {
        writeInt32(static_cast<int32_t>(str.length()));
        if (!hasError && !str.empty()) writeStringRaw(str);
    }
    
    void writeStringByUInt32Head(std::string_view str) {
        writeUInt32(static_cast<uint32_t>(str.length()));
        if (!hasError && !str.empty()) writeStringRaw(str);
    }
    
    void writeStringByVarInt32Head(std::string_view str) {
        writeVarInt32(static_cast<int32_t>(str.length()));
        if (!hasError && !str.empty()) writeStringRaw(str);
    }

    void saveToFile(const std::string& filename) {
        std::ofstream file(filename, std::ios::binary);
        if (file) {
            file.write(reinterpret_cast<const char*>(getDataPtr()), getLength());
        } else {
            hasError = true;
        }
    }
    
    [[nodiscard]] const std::vector<uint8_t>& getData() const noexcept { return writeBuffer; }
    [[nodiscard]] std::vector<uint8_t>& getData() noexcept { return writeBuffer; }
    
    [[nodiscard]] std::vector<uint8_t> toByteArray() const { 
        if (mode == Mode::Read) {
            return std::vector<uint8_t>(readPtr, readPtr + readSize);
        }
        return writeBuffer; 
    }
    
    [[nodiscard]] static int8_t bytesToInt8(const uint8_t* bytes) noexcept { return static_cast<int8_t>(bytes[0]); }
    
    [[nodiscard]] static int16_t bytesToInt16(const uint8_t* bytes) noexcept {
        return static_cast<int16_t>(
            static_cast<uint32_t>(bytes[0]) | 
            (static_cast<uint32_t>(bytes[1]) << 8)
        );
    }
    
    [[nodiscard]] static int32_t bytesToInt32(const uint8_t* bytes) noexcept {
        // 【关键修复】彻底防止 C++ 符号扩展溢出
        return static_cast<int32_t>(
            static_cast<uint32_t>(bytes[0]) | 
            (static_cast<uint32_t>(bytes[1]) << 8) | 
            (static_cast<uint32_t>(bytes[2]) << 16) | 
            (static_cast<uint32_t>(bytes[3]) << 24)
        );
    }
    
    [[nodiscard]] static uint16_t bytesToUInt16(const uint8_t* bytes) noexcept {
        return static_cast<uint16_t>(
            static_cast<uint32_t>(bytes[0]) | 
            (static_cast<uint32_t>(bytes[1]) << 8)
        );
    }
    
    [[nodiscard]] static uint32_t bytesToUInt32(const uint8_t* bytes) noexcept {
        return static_cast<uint32_t>(bytes[0]) | 
               (static_cast<uint32_t>(bytes[1]) << 8) | 
               (static_cast<uint32_t>(bytes[2]) << 16) | 
               (static_cast<uint32_t>(bytes[3]) << 24);
    }
    
    static void int16ToBytes(int16_t value, uint8_t* bytes) noexcept {
        bytes[0] = static_cast<uint8_t>(value & 0xFF);
        bytes[1] = static_cast<uint8_t>((value >> 8) & 0xFF);
    }
    
    static void int32ToBytes(int32_t value, uint8_t* bytes) noexcept {
        bytes[0] = static_cast<uint8_t>(value & 0xFF);
        bytes[1] = static_cast<uint8_t>((value >> 8) & 0xFF);
        bytes[2] = static_cast<uint8_t>((value >> 16) & 0xFF);
        bytes[3] = static_cast<uint8_t>((value >> 24) & 0xFF);
    }
    
    static void uInt16ToBytes(uint16_t value, uint8_t* bytes) noexcept {
        bytes[0] = static_cast<uint8_t>(value & 0xFF);
        bytes[1] = static_cast<uint8_t>((value >> 8) & 0xFF);
    }
    
    static void uInt32ToBytes(uint32_t value, uint8_t* bytes) noexcept {
        bytes[0] = static_cast<uint8_t>(value & 0xFF);
        bytes[1] = static_cast<uint8_t>((value >> 8) & 0xFF);
        bytes[2] = static_cast<uint8_t>((value >> 16) & 0xFF);
        bytes[3] = static_cast<uint8_t>((value >> 24) & 0xFF);
    }
};