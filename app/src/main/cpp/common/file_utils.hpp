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
#include <string_view>
#include <vector>
#include <functional>
#include <filesystem>
#include <fstream>
#include <algorithm>
#include <cstring>
#include <cstdint>
#include <span>
#include <sys/mman.h>
#include <sys/stat.h>
#include <sys/uio.h>
#include <unistd.h>
#include <fcntl.h>
#include "thread_utils.hpp"

namespace fs = std::filesystem;

class FileUtils {
public:
    static std::vector<uint8_t> readFileBytes(const std::string& path);
    static bool  writeFileBytes(const std::string& path, std::span<const uint8_t> data);
    static std::string readTextFile(const std::string& path);
    static bool  writeTextFile(const std::string& path, std::string_view content);
    static bool  appendTextFile(const std::string& path, std::string_view content);

    static void  posixWrite(const std::string& path, const void* data, size_t size);
    
    static void  posixWriteV(const std::string& path,
                             const void* hdr,  size_t hdrLen,
                             const void* body, size_t bodyLen);
                             
    static bool  posixReadInto(const std::string& path,
                               uint8_t* buf, size_t size,
                               off_t fileOffset = 0) noexcept;
                               
    static int64_t posixFileSize(const std::string& path) noexcept;

    static std::pair<const uint8_t*, size_t> mmapReadFile(const std::string& path);
    static void munmapFile(const uint8_t* addr, size_t length);
    static bool streamReadFile(const std::string& path, size_t chunkSize,
                               std::function<bool(const uint8_t*, size_t)> cb);

    static std::vector<std::vector<uint8_t>> batchReadFiles(
        const std::vector<std::string>& paths);
        
    static bool createFile(const std::string& path);
    static bool deleteFile(const std::string& path);
    static bool deleteDirectory(const std::string& path);
    static bool copyFile(const std::string& src, const std::string& dst);
    static bool moveFile(const std::string& src, const std::string& dst);
    static bool truncateFile(const std::string& path);

    static int64_t getFileSize(const std::string& path);
    static int64_t getFileModifiedTime(const std::string& path);
    static int64_t getDirectorySize(const std::string& path);
    static int     getFilePermissions(const std::string& path);
    static bool    setFilePermissions(const std::string& path, int mode);

    static std::string getFileExtension(const std::string& path);
    static std::string changeFileExtension(const std::string& path, const std::string& ext);
    static std::string getFileNameWithoutExtension(const std::string& path);
    static std::string getFileName(const std::string& path);
    static std::string getParentDirectory(const std::string& path);
    static std::string getAbsolutePath(const std::string& path);
    static std::string joinPath(const std::string& a, const std::string& b);

    static void  normalizePath(std::string& s);
    
    static std::string_view getParentDir(std::string_view p);
    
    static std::string normalizeFsPath(const std::string& path);

    static bool fileExists(const std::string& path);
    static bool isDirectory(const std::string& path);
    static bool isRegularFile(const std::string& path);
    static bool isSymbolicLink(const std::string& path);
    static bool isReadable(const std::string& path);
    static bool isWritable(const std::string& path);
    static bool isExecutable(const std::string& path);
    static bool compareFiles(const std::string& f1, const std::string& f2);

    static bool createDirectory(const std::string& path);
    static bool clearDirectory(const std::string& path);
    static bool copyDirectory(const std::string& src, const std::string& dst);
    static std::vector<std::string> listDirectory(const std::string& path,
                                                  bool filesOnly = false);
    static std::vector<std::string> collectFiles(const std::string& path);
    static std::vector<std::string> collectFilesByExtension(
        const std::string& path, const std::vector<std::string>& exts);
    static int countFiles(const std::string& path);
    static int batchDeleteFiles(const std::vector<std::string>& paths);
    static int batchCopyFiles(const std::vector<std::string>& srcs,
                              const std::vector<std::string>& dsts);
};

inline std::vector<uint8_t> FileUtils::readFileBytes(const std::string& path) {
    int fd = ::open(path.c_str(), O_RDONLY);
    if (fd < 0) throw std::runtime_error("Cannot open: " + path);
    struct stat st;
    if (::fstat(fd, &st) != 0) { ::close(fd); throw std::runtime_error("Cannot stat: " + path); }

    std::vector<uint8_t> buf(static_cast<size_t>(st.st_size));
    char* ptr = reinterpret_cast<char*>(buf.data());
    size_t total = 0;
    while (total < static_cast<size_t>(st.st_size)) {
        ssize_t n = ::read(fd, ptr + total, static_cast<size_t>(st.st_size) - total);
        if (n <= 0) break;
        total += static_cast<size_t>(n);
    }
    ::close(fd);
    if (total != static_cast<size_t>(st.st_size))
        throw std::runtime_error("Cannot read entire file: " + path);
    return buf;
}

inline std::string FileUtils::readTextFile(const std::string& path) {
    int fd = ::open(path.c_str(), O_RDONLY);
    if (fd < 0) throw std::runtime_error("Cannot open: " + path);
    struct stat st;
    if (::fstat(fd, &st) != 0) { ::close(fd); throw std::runtime_error("Cannot stat: " + path); }

    std::string buf;
    buf.resize_and_overwrite(static_cast<size_t>(st.st_size), [&](char* ptr, size_t n) {
        size_t total = 0;
        while (total < n) {
            ssize_t bytes = ::read(fd, ptr + total, n - total);
            if (bytes <= 0) break;
            total += static_cast<size_t>(bytes);
        }
        return total;
    });
    ::close(fd);
    return buf;
}

inline bool FileUtils::writeFileBytes(const std::string& path, std::span<const uint8_t> data) {
    auto parent = fs::path(path).parent_path();
    std::error_code ec;
    if (!parent.empty() && !fs::exists(parent, ec)) fs::create_directories(parent, ec);

    int fd = ::open(path.c_str(), O_WRONLY | O_CREAT | O_TRUNC, 0644);
    if (fd < 0) return false;
    const char* ptr = reinterpret_cast<const char*>(data.data());
    size_t total = 0;
    while (total < data.size()) {
        ssize_t n = ::write(fd, ptr + total, data.size() - total);
        if (n <= 0) { ::close(fd); return false; }
        total += static_cast<size_t>(n);
    }
    ::close(fd);
    return true;
}

inline bool FileUtils::writeTextFile(const std::string& path, std::string_view content) {
    return writeFileBytes(path,
        std::span<const uint8_t>(
            reinterpret_cast<const uint8_t*>(content.data()), content.size()));
}

inline bool FileUtils::appendTextFile(const std::string& path, std::string_view content) {
    int fd = ::open(path.c_str(), O_WRONLY | O_CREAT | O_APPEND, 0644);
    if (fd < 0) return false;
    const char* ptr = content.data();
    size_t total = 0;
    while (total < content.size()) {
        ssize_t n = ::write(fd, ptr + total, content.size() - total);
        if (n <= 0) { ::close(fd); return false; }
        total += static_cast<size_t>(n);
    }
    ::close(fd);
    return true;
}

inline void FileUtils::posixWrite(const std::string& path,
                                  const void* data, size_t size) {
    int fd = ::open(path.c_str(), O_WRONLY | O_CREAT | O_TRUNC, 0644);
    if (fd < 0) throw std::runtime_error("Cannot create: " + path);
    const char* p = static_cast<const char*>(data);
    size_t left = size;
    while (left > 0) {
        ssize_t n = ::write(fd, p, left);
        if (n <= 0) { ::close(fd); throw std::runtime_error("Write error: " + path); }
        p += n; left -= static_cast<size_t>(n);
    }
    ::close(fd);
}

inline void FileUtils::posixWriteV(const std::string& path,
                                   const void* hdr,  size_t hdrLen,
                                   const void* body, size_t bodyLen) {
    int fd = ::open(path.c_str(), O_WRONLY | O_CREAT | O_TRUNC, 0644);
    if (fd < 0) throw std::runtime_error("Cannot create: " + path);
    struct iovec iov[2];
    iov[0].iov_base = const_cast<void*>(hdr);  iov[0].iov_len = hdrLen;
    iov[1].iov_base = const_cast<void*>(body); iov[1].iov_len = bodyLen;
    ssize_t total = static_cast<ssize_t>(hdrLen + bodyLen);
    if (::writev(fd, iov, 2) != total) {
        ::close(fd);
        throw std::runtime_error("Write error: " + path);
    }
    ::close(fd);
}

inline bool FileUtils::posixReadInto(const std::string& path,
                                     uint8_t* buf, size_t size,
                                     off_t fileOffset) noexcept {
    if (size == 0) return true;
    int fd = ::open(path.c_str(), O_RDONLY);
    if (fd < 0) return false;
    size_t done = 0;
    while (done < size) {
        ssize_t n = ::pread(fd, buf + done, size - done,
                            fileOffset + static_cast<off_t>(done));
        if (n <= 0) break;
        done += static_cast<size_t>(n);
    }
    ::close(fd);
    return done == size;
}

inline int64_t FileUtils::posixFileSize(const std::string& path) noexcept {
    struct stat st;
    if (::stat(path.c_str(), &st) != 0) return -1;
    return static_cast<int64_t>(st.st_size);
}

// ── mmap ─────────────────────────────────────────────────────────────────────

inline std::pair<const uint8_t*, size_t>
FileUtils::mmapReadFile(const std::string& path) {
    int fd = ::open(path.c_str(), O_RDONLY);
    if (fd == -1) return {nullptr, 0};
    struct stat sb;
    if (::fstat(fd, &sb) == -1) { ::close(fd); return {nullptr, 0}; }
    size_t len = static_cast<size_t>(sb.st_size);
    auto addr = static_cast<const uint8_t*>(
        ::mmap(nullptr, len, PROT_READ, MAP_PRIVATE, fd, 0));
    ::close(fd);
    if (addr == MAP_FAILED) return {nullptr, 0};
    ::madvise(const_cast<uint8_t*>(addr), len, MADV_SEQUENTIAL);
    return {addr, len};
}

inline void FileUtils::munmapFile(const uint8_t* addr, size_t len) {
    if (addr) ::munmap(const_cast<uint8_t*>(addr), len);
}

inline bool FileUtils::streamReadFile(const std::string& path, size_t chunkSize,
                                      std::function<bool(const uint8_t*, size_t)> cb) {
    int fd = ::open(path.c_str(), O_RDONLY);
    if (fd < 0) return false;
    std::vector<uint8_t> buf(chunkSize);
    while (true) {
        ssize_t n = ::read(fd, buf.data(), chunkSize);
        if (n < 0) { ::close(fd); return false; }
        if (n == 0) break;
        if (!cb(buf.data(), static_cast<size_t>(n))) { ::close(fd); return false; }
    }
    ::close(fd);
    return true;
}

inline std::vector<std::vector<uint8_t>>
FileUtils::batchReadFiles(const std::vector<std::string>& paths) {
    const size_t n = paths.size();
    std::vector<std::vector<uint8_t>> out(n);

    parallelFor(n, [&](size_t i) {
        try { out[i] = readFileBytes(paths[i]); }
        catch (...) { out[i].clear(); }
    });

    return out;
}

inline bool FileUtils::createFile(const std::string& path) {
    auto parent = fs::path(path).parent_path();
    std::error_code ec;
    if (!parent.empty() && !fs::exists(parent, ec)) fs::create_directories(parent, ec);
    int fd = ::open(path.c_str(), O_WRONLY | O_CREAT, 0644);
    if (fd >= 0) { ::close(fd); return true; }
    return false;
}

inline bool FileUtils::deleteFile(const std::string& path) {
    std::error_code ec;
    return fs::remove(path, ec);
}

inline bool FileUtils::deleteDirectory(const std::string& path) {
    std::error_code ec;
    return fs::remove_all(path, ec) > 0 || !ec;
}

inline bool FileUtils::copyFile(const std::string& src, const std::string& dst) {
    std::error_code ec;
    auto parent = fs::path(dst).parent_path();
    if (!parent.empty() && !fs::exists(parent, ec)) fs::create_directories(parent, ec);
    return fs::copy_file(src, dst, fs::copy_options::overwrite_existing, ec);
}

inline bool FileUtils::moveFile(const std::string& src, const std::string& dst) {
    std::error_code ec;
    fs::rename(src, dst, ec);
    if (!ec) return true;
    return copyFile(src, dst) && deleteFile(src);
}

inline bool FileUtils::truncateFile(const std::string& path) {
    return ::truncate(path.c_str(), 0) == 0;
}

inline int64_t FileUtils::getFileSize(const std::string& path) {
    std::error_code ec;
    auto sz = fs::file_size(path, ec);
    return ec ? -1 : static_cast<int64_t>(sz);
}

inline int64_t FileUtils::getFileModifiedTime(const std::string& path) {
    std::error_code ec;
    auto ftime = fs::last_write_time(path, ec);
    if (ec) return -1;
    return std::chrono::duration_cast<std::chrono::seconds>(
        ftime.time_since_epoch()).count();
}

inline int64_t FileUtils::getDirectorySize(const std::string& path) {
    std::error_code ec;
    if (!fs::is_directory(path, ec)) return getFileSize(path);
    int64_t total = 0;
    for (const auto& entry : fs::recursive_directory_iterator(
             path, fs::directory_options::skip_permission_denied, ec))
        if (entry.is_regular_file(ec)) total += static_cast<int64_t>(entry.file_size(ec));
    return total;
}

inline int FileUtils::getFilePermissions(const std::string& path) {
    std::error_code ec;
    auto perms = fs::status(path, ec).permissions();
    return ec ? -1 : static_cast<int>(perms) & 0777;
}

inline bool FileUtils::setFilePermissions(const std::string& path, int mode) {
    std::error_code ec;
    fs::permissions(path, static_cast<fs::perms>(mode), fs::perm_options::replace, ec);
    return !ec;
}

inline std::string FileUtils::getFileExtension(const std::string& path)
    { return fs::path(path).extension().string(); }

inline std::string FileUtils::changeFileExtension(const std::string& path,
                                                  const std::string& ext)
    { return fs::path(path).replace_extension(ext).string(); }

inline std::string FileUtils::getFileNameWithoutExtension(const std::string& path)
    { return fs::path(path).stem().string(); }

inline std::string FileUtils::getFileName(const std::string& path)
    { return fs::path(path).filename().string(); }

inline std::string FileUtils::getParentDirectory(const std::string& path) {
    auto p = fs::path(path).parent_path().string();
    return p.empty() ? "." : p;
}

inline std::string FileUtils::getAbsolutePath(const std::string& path) {
    std::error_code ec;
    auto p = fs::absolute(path, ec).string();
    return ec ? path : p;
}

inline std::string FileUtils::normalizeFsPath(const std::string& path)
    { return fs::path(path).lexically_normal().string(); }

inline std::string FileUtils::joinPath(const std::string& a, const std::string& b)
    { return (fs::path(a) / b).string(); }

inline void FileUtils::normalizePath(std::string& s) {
    for (char& c : s) if (c == '\\') c = '/';
}

inline std::string_view FileUtils::getParentDir(std::string_view p) {
    auto pos = p.find_last_of("/\\");
    return pos == std::string_view::npos ? "." : p.substr(0, pos);
}

inline bool FileUtils::fileExists(const std::string& path)
    { std::error_code ec; return fs::exists(path, ec); }
inline bool FileUtils::isDirectory(const std::string& path)
    { std::error_code ec; return fs::is_directory(path, ec); }
inline bool FileUtils::isRegularFile(const std::string& path)
    { std::error_code ec; return fs::is_regular_file(path, ec); }
inline bool FileUtils::isSymbolicLink(const std::string& path)
    { std::error_code ec; return fs::is_symlink(path, ec); }
inline bool FileUtils::isReadable(const std::string& path)
    { return ::access(path.c_str(), R_OK) == 0; }
inline bool FileUtils::isWritable(const std::string& path)
    { return ::access(path.c_str(), W_OK) == 0; }
inline bool FileUtils::isExecutable(const std::string& path)
    { return ::access(path.c_str(), X_OK) == 0; }

inline bool FileUtils::compareFiles(const std::string& f1, const std::string& f2) {
    if (getFileSize(f1) != getFileSize(f2)) return false;
    auto [map1, len1] = mmapReadFile(f1);
    auto [map2, len2] = mmapReadFile(f2);
    if (!map1 || !map2) { munmapFile(map1, len1); munmapFile(map2, len2); return false; }
    bool same = (std::memcmp(map1, map2, len1) == 0);
    munmapFile(map1, len1);
    munmapFile(map2, len2);
    return same;
}

inline bool FileUtils::createDirectory(const std::string& path) {
    std::error_code ec;
    return fs::create_directories(path, ec) || fs::is_directory(path, ec);
}

inline bool FileUtils::clearDirectory(const std::string& path) {
    std::error_code ec;
    if (!fs::is_directory(path, ec)) return false;
    bool ok = true;
    for (const auto& entry : fs::directory_iterator(path, ec)) {
        std::error_code rm_ec;
        if (fs::remove_all(entry.path(), rm_ec) == static_cast<uintmax_t>(-1) || rm_ec)
            ok = false;
    }
    return ok && !ec;
}

inline bool FileUtils::copyDirectory(const std::string& src, const std::string& dst) {
    std::error_code ec;
    fs::copy(src, dst,
             fs::copy_options::recursive | fs::copy_options::overwrite_existing, ec);
    return !ec;
}

inline std::vector<std::string>
FileUtils::listDirectory(const std::string& path, bool filesOnly) {
    std::vector<std::string> out;
    std::error_code ec;
    for (const auto& entry : fs::directory_iterator(path, ec)) {
        if (filesOnly && entry.is_directory(ec)) continue;
        out.push_back(entry.path().string());
    }
    std::sort(out.begin(), out.end());
    return out;
}

inline std::vector<std::string> FileUtils::collectFiles(const std::string& path) {
    std::vector<std::string> out;
    std::error_code ec;
    if (!fs::is_directory(path, ec)) {
        if (fs::exists(path, ec)) out.push_back(path);
        return out;
    }
    for (const auto& entry : fs::recursive_directory_iterator(
             path, fs::directory_options::skip_permission_denied, ec))
        if (entry.is_regular_file(ec)) out.push_back(entry.path().string());
    std::sort(out.begin(), out.end());
    return out;
}

inline std::vector<std::string>
FileUtils::collectFilesByExtension(const std::string& path,
                                   const std::vector<std::string>& exts) {
    auto all = collectFiles(path);
    std::vector<std::string> out;
    for (const auto& f : all) {
        auto ext = getFileExtension(f);
        if (std::find(exts.begin(), exts.end(), ext) != exts.end())
            out.push_back(f);
    }
    return out;
}

inline int FileUtils::countFiles(const std::string& path) {
    return static_cast<int>(collectFiles(path).size());
}

inline int FileUtils::batchDeleteFiles(const std::vector<std::string>& paths) {
    int n = 0;
    for (const auto& p : paths)
        if (deleteDirectory(p) || deleteFile(p)) ++n;
    return n;
}

inline int FileUtils::batchCopyFiles(const std::vector<std::string>& srcs,
                                     const std::vector<std::string>& dsts) {
    if (srcs.size() != dsts.size()) return 0;
    int n = 0;
    for (size_t i = 0; i < srcs.size(); ++i)
        if (copyFile(srcs[i], dsts[i])) ++n;
    return n;
}
