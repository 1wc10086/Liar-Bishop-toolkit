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
#include <filesystem>
#include <fstream>
#include <algorithm>
#include <cstring>
#include <cctype>
#include "common/file_utils.hpp"
#include "common/jni_helper.hpp"

namespace fs = std::filesystem;

class BSArchive {
public:
    struct Entry {
        std::string fullName;
        uint32_t offset;
        uint32_t size;
    };

    static std::string decodeSjis(JNIEnv* env, const std::vector<uint8_t>& buf) {
        if (buf.empty()) return "";
        std::string res;
        if (env) res = JniHelper::decodeString(env, buf, "Shift_JIS");
        if (res.empty()) res.assign(reinterpret_cast<const char*>(buf.data()), buf.size());
        return res;
    }

    static std::vector<uint8_t> encodeSjis(JNIEnv* env, const std::string& str) {
        if (str.empty()) return {};
        std::vector<uint8_t> res;
        if (env) res = JniHelper::encodeString(env, str, "Shift_JIS");
        if (res.empty()) res.assign(str.begin(), str.end());
        return res;
    }
    
    static bool read_v1(std::ifstream& f, int count, uint32_t indexOffset, uint32_t maxOffset, std::vector<Entry>& entries, std::vector<std::string>& currentPath, JNIEnv* env) {
        f.seekg(indexOffset, std::ios::beg);
        for (int i = 0; i < count; ++i) {
            std::vector<uint8_t> nameBuf(32);
            f.read(reinterpret_cast<char*>(nameBuf.data()), 32);
            size_t end = 0;
            while (end < 32 && nameBuf[end] != 0) end++;
            nameBuf.resize(end);

            std::string name = decodeSjis(env, nameBuf);
            if (name.empty()) return false;

            if (name.starts_with(">")) currentPath.push_back(name.substr(1));
            else if (name.starts_with("<")) {
                if (!currentPath.empty()) currentPath.pop_back();
            } else {
                std::string fullPath;
                for (const auto& p : currentPath) {
                    if (!fullPath.empty()) fullPath += "/";
                    fullPath += p;
                }
                if (!fullPath.empty()) fullPath += "/";
                fullPath += name;

                uint32_t offset, size;
                f.read(reinterpret_cast<char*>(&offset), 4);
                f.read(reinterpret_cast<char*>(&size), 4);
                
                if (offset > maxOffset || offset + size > maxOffset) return false;
                entries.push_back({fullPath, offset, size});
            }
        }
        return true;
    }

    static bool read_v2(std::ifstream& f, int count, uint32_t indexOffset, uint32_t maxOffset, std::vector<Entry>& entries, std::vector<std::string>& currentPath, JNIEnv* env) {
        f.seekg(indexOffset + count * 12, std::ios::beg);
        int32_t namesBufSize = maxOffset - (indexOffset + count * 12);
        if (namesBufSize < 0) return false;

        std::vector<uint8_t> namesBuf(namesBufSize);
        f.read(reinterpret_cast<char*>(namesBuf.data()), namesBufSize);

        for (int i = 0; i < count; ++i) {
            f.seekg(indexOffset + i * 12, std::ios::beg);
            int32_t nameOff;
            f.read(reinterpret_cast<char*>(&nameOff), 4);
            if (nameOff < 0 || nameOff >= namesBuf.size()) return false;

            size_t end = nameOff;
            while (end < namesBuf.size() && namesBuf[end] != 0) end++;
            std::vector<uint8_t> nameBytes(namesBuf.begin() + nameOff, namesBuf.begin() + end);
            
            std::string name = decodeSjis(env, nameBytes);
            if (name.empty()) return false;

            if (name.starts_with(">")) currentPath.push_back(name.substr(1));
            else if (name.starts_with("<")) {
                if (!currentPath.empty()) currentPath.pop_back();
            } else {
                std::string fullPath;
                for (const auto& p : currentPath) {
                    if (!fullPath.empty()) fullPath += "/";
                    fullPath += p;
                }
                if (!fullPath.empty()) fullPath += "/";
                fullPath += name;

                uint32_t offset, size;
                f.read(reinterpret_cast<char*>(&offset), 4);
                f.read(reinterpret_cast<char*>(&size), 4);

                if (offset > maxOffset || offset + size > maxOffset) return false;
                entries.push_back({fullPath, offset, size});
            }
        }
        return true;
    }

    static bool unpack(const std::string& bsaPath, const std::string& outDir) {
        std::ifstream f(bsaPath, std::ios::binary | std::ios::ate);
        if (!f.is_open()) return false;

        uint32_t maxOffset = f.tellg();
        f.seekg(0, std::ios::beg);

        char magic[4];
        f.read(magic, 4);
        if (std::memcmp(magic, "BSAr", 4) != 0) return false;

        f.seekg(4, std::ios::beg);
        uint16_t c_marker;
        f.read(reinterpret_cast<char*>(&c_marker), 2);
        if (c_marker != 'c') return false;

        f.seekg(8, std::ios::beg);
        uint16_t version;
        f.read(reinterpret_cast<char*>(&version), 2);

        f.seekg(0xA, std::ios::beg);
        uint16_t count;
        f.read(reinterpret_cast<char*>(&count), 2);

        f.seekg(0xC, std::ios::beg);
        uint32_t indexOffset;
        f.read(reinterpret_cast<char*>(&indexOffset), 4);

        std::vector<Entry> entries;
        std::vector<std::string> currentPath;

        bool attached = false;
        JNIEnv* env = JniHelper::getEnv(attached);

        bool success = false;
        if (version > 1) {
            success = read_v2(f, count, indexOffset, maxOffset, entries, currentPath, env);
        }
        if (!success) {
            entries.clear(); currentPath.clear();
            success = read_v1(f, count, indexOffset, maxOffset, entries, currentPath, env);
        }

        JniHelper::detachEnv(attached);

        if (!success) return false;
        FileUtils::createDirectory(outDir);

        for (const auto& entry : entries) {
            if (entry.size == 0) continue;
            std::string targetPath = FileUtils::joinPath(outDir, entry.fullName);
            
            auto parent = fs::path(targetPath).parent_path();
            std::error_code ec;
            if (!parent.empty() && !fs::exists(parent, ec)) fs::create_directories(parent, ec);

            f.seekg(entry.offset, std::ios::beg);
            std::ofstream out(targetPath, std::ios::binary);
            if (out.is_open()) {
                uint32_t remaining = entry.size;
                char buffer[8192];
                while (remaining > 0) {
                    uint32_t toRead = std::min(remaining, (uint32_t)sizeof(buffer));
                    f.read(buffer, toRead);
                    out.write(buffer, toRead);
                    remaining -= toRead;
                }
            }
        }
        return true;
    }

    struct PackNode {
        std::string markerName;
        std::string absPath;
    };

    static void traverse(const std::string& path, std::vector<PackNode>& nodes) {
        std::vector<std::string> items;
        for (const auto& entry : fs::directory_iterator(path)) {
            items.push_back(entry.path().filename().string());
        }
        
        std::sort(items.begin(), items.end(), [](const std::string& a, const std::string& b) {
            std::string la = a, lb = b;
            std::transform(la.begin(), la.end(), la.begin(), ::tolower);
            std::transform(lb.begin(), lb.end(), lb.begin(), ::tolower);
            return la < lb;
        });

        for (const auto& item : items) {
            std::string full = FileUtils::joinPath(path, item);
            if (fs::is_directory(full)) {
                nodes.push_back({">" + item, ""});
                traverse(full, nodes);
                nodes.push_back({"<", ""});
            } else {
                nodes.push_back({item, full});
            }
        }
    }

    static bool pack(const std::string& inDir, const std::string& outBsa, int version = 2) {
        std::vector<PackNode> nodes;
        traverse(inDir, nodes);
        
        if (nodes.empty() || nodes.size() > 65535) return false;

        std::ofstream f(outBsa, std::ios::binary);
        if (!f.is_open()) return false;

        char zero[16] = {0};
        f.write(zero, 16);

        std::vector<uint32_t> offsets;
        std::vector<uint32_t> sizes;

        for (const auto& node : nodes) {
            if (node.absPath.empty()) {
                offsets.push_back(0);
                sizes.push_back(0);
            } else {
                offsets.push_back(f.tellp());
                uint32_t size = 0;
                std::ifstream in(node.absPath, std::ios::binary);
                if (in.is_open()) {
                    char buf[8192];
                    while (in.good()) {
                        in.read(buf, sizeof(buf));
                        size_t bytesRead = in.gcount();
                        if (bytesRead > 0) {
                            f.write(buf, bytesRead);
                            size += bytesRead;
                        }
                    }
                }
                sizes.push_back(size);

                uint32_t currentPos = f.tellp();
                uint32_t pad = (4 - (currentPos % 4)) % 4;
                if (pad > 0) f.write(zero, pad);
            }
        }

        uint32_t indexOffset = f.tellp();

        bool attached = false;
        JNIEnv* env = JniHelper::getEnv(attached);

        if (version == 1) {
            for (size_t i = 0; i < nodes.size(); ++i) {
                std::vector<uint8_t> nameBytes = encodeSjis(env, nodes[i].markerName);
                if (nameBytes.size() > 31) nameBytes.resize(31);
                nameBytes.resize(32, 0);
                f.write(reinterpret_cast<char*>(nameBytes.data()), 32);
                f.write(reinterpret_cast<char*>(&offsets[i]), 4);
                f.write(reinterpret_cast<char*>(&sizes[i]), 4);
            }
        } else {
            std::vector<uint8_t> namesBuf;
            std::vector<int32_t> nameOffsets;
            for (const auto& node : nodes) {
                nameOffsets.push_back(namesBuf.size());
                std::vector<uint8_t> enc = encodeSjis(env, node.markerName);
                namesBuf.insert(namesBuf.end(), enc.begin(), enc.end());
                namesBuf.push_back(0);
            }

            for (size_t i = 0; i < nodes.size(); ++i) {
                f.write(reinterpret_cast<char*>(&nameOffsets[i]), 4);
                f.write(reinterpret_cast<char*>(&offsets[i]), 4);
                f.write(reinterpret_cast<char*>(&sizes[i]), 4);
            }
            f.write(reinterpret_cast<char*>(namesBuf.data()), namesBuf.size());
        }

        JniHelper::detachEnv(attached);

        f.seekp(0, std::ios::beg);
        f.write("BSAr", 4);
        uint16_t c_char = 'c';
        f.write(reinterpret_cast<char*>(&c_char), 2);
        uint16_t zero16 = 0;
        f.write(reinterpret_cast<char*>(&zero16), 2);
        uint16_t ver = version;
        f.write(reinterpret_cast<char*>(&ver), 2);
        uint16_t count = nodes.size();
        f.write(reinterpret_cast<char*>(&count), 2);
        f.write(reinterpret_cast<char*>(&indexOffset), 4);

        return true;
    }
};
