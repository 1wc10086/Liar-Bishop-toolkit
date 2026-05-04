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
#include <png.h>
#include <cstring>
#include "common/binary_stream.hpp"
#include "common/file_utils.hpp"

class BSGraphics {
private:
    struct PngMemCtx {
        std::vector<uint8_t> data;
        size_t offset = 0;
    };

    static void pngReadCb(png_structp png_ptr, png_bytep data, png_size_t length) {
        auto* ctx = static_cast<PngMemCtx*>(png_get_io_ptr(png_ptr));
        if (ctx->offset + length <= ctx->data.size()) {
            std::memcpy(data, ctx->data.data() + ctx->offset, length);
            ctx->offset += length;
        } else png_error(png_ptr, "Read error");
    }

    static void pngWriteCb(png_structp png_ptr, png_bytep data, png_size_t length) {
        auto* ctx = static_cast<PngMemCtx*>(png_get_io_ptr(png_ptr));
        ctx->data.insert(ctx->data.end(), data, data + length);
    }

public:
    static std::vector<uint8_t> decodeToPng(const std::vector<uint8_t>& raw) {
        if (raw.size() < 0x40) return {};
        
        size_t base = 0;
        if (raw.size() >= 16 && std::memcmp(raw.data(), "BSS-Composition\x00", 16) == 0) {
            base = 0x20;
        }
        
        if (raw.size() - base < 0x40 || std::memcmp(raw.data() + base, "BSS-Graphics\x00", 13) != 0) return {};

        UnifiedBinaryStream rs(raw);
        rs.setPosition(base + 0x12);
        uint32_t unpackedSize = rs.readUInt32();
        uint16_t width = rs.readUInt16();
        uint16_t height = rs.readUInt16();
        
        uint8_t colorMode = raw[base + 0x30];
        uint8_t compMode = raw[base + 0x31];
        uint32_t dataOffset = UnifiedBinaryStream::bytesToUInt32(raw.data() + base + 0x32) + base;
        uint32_t dataSize = UnifiedBinaryStream::bytesToUInt32(raw.data() + base + 0x36);
        uint32_t palOffset = UnifiedBinaryStream::bytesToUInt32(raw.data() + base + 0x3A) + base;

        if (colorMode > 2 || compMode > 2) return {};

        std::vector<uint8_t> out(unpackedSize, 0);

        if (compMode == 0) {
            if (colorMode == 1) { 
                for (size_t src = dataOffset, dst = 0; src + 2 < raw.size() && dst + 3 < out.size(); src += 3, dst += 4) {
                    out[dst] = raw[src]; out[dst+1] = raw[src+1]; out[dst+2] = raw[src+2]; out[dst+3] = 255;
                }
            } else {
                std::memcpy(out.data(), raw.data() + dataOffset, std::min((size_t)dataSize, out.size()));
            }
        } else {
            rs.setPosition(dataOffset);

            auto unpackRle = [&](int dstPlane, int pxSize) {
                int32_t remaining = rs.readInt32();
                size_t dst = dstPlane;
                while (remaining > 0) {
                    int32_t count = rs.readInt8();
                    remaining--;
                    if (count >= 0) {
                        for (int i = 0; i <= count; ++i) {
                            uint8_t val = rs.readUInt8();
                            if (dst < out.size()) out[dst] = val;
                            remaining--; dst += pxSize;
                        }
                    } else {
                        count = 1 - count;
                        uint8_t repeat = rs.readUInt8();
                        remaining--;
                        for (int i = 0; i < count; ++i) {
                            if (dst < out.size()) out[dst] = repeat;
                            dst += pxSize;
                        }
                    }
                }
            };

            auto unpackLz = [&](int dstPlane, int pxSize) {
                size_t dst = dstPlane;
                uint8_t control = rs.readUInt8();
                int32_t remaining = rs.readInt32() - 5;
                while (remaining > 0) {
                    uint8_t c = rs.readUInt8();
                    remaining--;
                    if (c == control) {
                        uint8_t offset = rs.readUInt8();
                        remaining--;
                        if (offset != control) {
                            uint8_t count = rs.readUInt8();
                            remaining--;
                            if (offset > control) offset--;
                            size_t offBytes = offset * pxSize;
                            for (int i = 0; i < count; ++i) {
                                if (dst < out.size() && dst >= offBytes) out[dst] = out[dst - offBytes];
                                dst += pxSize;
                            }
                            continue;
                        }
                    }
                    if (dst < out.size()) out[dst] = c;
                    dst += pxSize;
                }
                for (size_t i = dstPlane + pxSize; i < out.size(); i += pxSize) {
                    out[i] = (out[i] + out[i - pxSize]) & 0xFF;
                }
            };

            if (colorMode == 0) {
                for (int ch = 0; ch < 4; ++ch) compMode == 1 ? unpackRle(ch, 4) : unpackLz(ch, 4);
            } else if (colorMode == 1) {
                for (int ch = 0; ch < 3; ++ch) compMode == 1 ? unpackRle(ch, 4) : unpackLz(ch, 4);
            } else {
                compMode == 1 ? unpackRle(0, 1) : unpackLz(0, 1);
            }
        }

        std::vector<uint8_t> rgba(width * height * 4, 255);
        if (colorMode == 2) {
            std::vector<uint8_t> pal(1024, 0);
            if (palOffset > 0 && palOffset + 1024 <= raw.size()) {
                std::memcpy(pal.data(), raw.data() + palOffset, 1024);
            } else {
                for (int i = 0; i < 256; ++i) {
                    pal[i * 4 + 0] = i; pal[i * 4 + 1] = i; pal[i * 4 + 2] = i; pal[i * 4 + 3] = 255;
                }
            }
            for (size_t i = 0; i < width * height && i < out.size(); ++i) {
                uint8_t idx = out[i];
                rgba[i*4 + 0] = pal[idx*4 + 2]; 
                rgba[i*4 + 1] = pal[idx*4 + 1]; 
                rgba[i*4 + 2] = pal[idx*4 + 0]; 
                rgba[i*4 + 3] = 255;
            }
        } else {
            for (size_t i = 0; i < width * height * 4 && i < out.size(); i += 4) {
                rgba[i + 0] = out[i + 2]; 
                rgba[i + 1] = out[i + 1]; 
                rgba[i + 2] = out[i + 0]; 
                rgba[i + 3] = (colorMode == 0) ? out[i + 3] : 255;
            }
        }

        PngMemCtx outCtx;
        png_structp p = png_create_write_struct(PNG_LIBPNG_VER_STRING, nullptr, nullptr, nullptr);
        png_infop info = png_create_info_struct(p);
        if (setjmp(png_jmpbuf(p))) { png_destroy_write_struct(&p, &info); return {}; }

        png_set_write_fn(p, &outCtx, pngWriteCb, nullptr);
        png_set_IHDR(p, info, width, height, 8, PNG_COLOR_TYPE_RGBA, PNG_INTERLACE_NONE, PNG_COMPRESSION_TYPE_DEFAULT, PNG_FILTER_TYPE_DEFAULT);
        png_write_info(p, info);

        std::vector<png_bytep> row_pointers(height);
        for (int y = 0; y < height; y++) {
            row_pointers[height - 1 - y] = rgba.data() + y * width * 4;
        }
        png_write_image(p, row_pointers.data());
        png_write_end(p, nullptr);
        png_destroy_write_struct(&p, &info);

        return outCtx.data;
    }

    static std::vector<uint8_t> encodeFromPng(const std::vector<uint8_t>& pngData) {
        PngMemCtx inCtx{pngData, 0};
        png_structp p = png_create_read_struct(PNG_LIBPNG_VER_STRING, nullptr, nullptr, nullptr);
        png_infop info = png_create_info_struct(p);
        if (setjmp(png_jmpbuf(p))) { png_destroy_read_struct(&p, &info, nullptr); return {}; }

        png_set_read_fn(p, &inCtx, pngReadCb);
        png_read_info(p, info);

        int width = png_get_image_width(p, info);
        int height = png_get_image_height(p, info);

        png_byte color_type = png_get_color_type(p, info);
        png_byte bit_depth  = png_get_bit_depth(p, info);

        if (bit_depth == 16) png_set_strip_16(p);
        if (color_type == PNG_COLOR_TYPE_PALETTE) png_set_palette_to_rgb(p);
        if (color_type == PNG_COLOR_TYPE_GRAY && bit_depth < 8) png_set_expand_gray_1_2_4_to_8(p);
        if (png_get_valid(p, info, PNG_INFO_tRNS)) png_set_tRNS_to_alpha(p);

        png_read_update_info(p, info);
        color_type = png_get_color_type(p, info);

        if (color_type == PNG_COLOR_TYPE_GRAY || color_type == PNG_COLOR_TYPE_GRAY_ALPHA) {
            png_set_gray_to_rgb(p);
        }
        png_read_update_info(p, info);
        color_type = png_get_color_type(p, info);

        if (color_type == PNG_COLOR_TYPE_RGB) {
            png_set_filler(p, 0xFF, PNG_FILLER_AFTER);
        }
        png_read_update_info(p, info);

        std::vector<uint8_t> bgra(width * height * 4);
        std::vector<png_bytep> row_pointers(height);
        for (int y = 0; y < height; y++) {
            row_pointers[height - 1 - y] = bgra.data() + y * width * 4; 
        }
        png_read_image(p, row_pointers.data());
        png_destroy_read_struct(&p, &info, nullptr);

        for (size_t i = 0; i < bgra.size(); i += 4) {
            std::swap(bgra[i], bgra[i + 2]);
        }

        UnifiedBinaryStream cw(UnifiedBinaryStream::Mode::Write);
        
        for (int ch = 0; ch < 4; ++ch) {
            std::vector<uint8_t> chOut;
            size_t totalPixels = width * height;
            size_t i = 0;
            while (i < totalPixels) {
                uint8_t curr = bgra[i * 4 + ch];
                if (i + 1 < totalPixels && bgra[(i + 1) * 4 + ch] == curr) {
                    int repeats = 0;
                    while (repeats < 127 && i + 1 + repeats < totalPixels && bgra[(i + 1 + repeats) * 4 + ch] == curr) repeats++;
                    chOut.push_back(static_cast<uint8_t>(256 - repeats));
                    chOut.push_back(curr);
                    i += repeats + 1;
                } else {
                    int litLen = 0;
                    while (litLen < 128 && i + litLen < totalPixels) {
                        if (i + litLen + 1 < totalPixels && bgra[(i + litLen) * 4 + ch] == bgra[(i + litLen + 1) * 4 + ch]) break;
                        litLen++;
                    }
                    chOut.push_back(static_cast<uint8_t>(litLen - 1));
                    for (int l = 0; l < litLen; ++l) chOut.push_back(bgra[(i + l) * 4 + ch]);
                    i += litLen;
                }
            }
            cw.writeInt32(chOut.size());
            cw.writeBytes(chOut);
        }
        
        std::vector<uint8_t> compData = cw.toByteArray();

        UnifiedBinaryStream out(UnifiedBinaryStream::Mode::Write);
        out.writeBytes(std::vector<uint8_t>(0x40, 0));
        uint8_t* hdr = out.getData().data();
        std::memcpy(hdr, "BSS-Graphics\x00\x00\x00\x00", 16);
        hdr[16] = 0; hdr[17] = 1;
        UnifiedBinaryStream::int32ToBytes(bgra.size(), hdr + 18);
        UnifiedBinaryStream::uInt16ToBytes(width, hdr + 22);
        UnifiedBinaryStream::uInt16ToBytes(height, hdr + 24);
        UnifiedBinaryStream::int32ToBytes(0x10, hdr + 26);
        UnifiedBinaryStream::uInt16ToBytes(width, hdr + 40);
        UnifiedBinaryStream::uInt16ToBytes(height, hdr + 42);
        hdr[44] = 0; hdr[45] = 1;
        hdr[48] = 0; 
        hdr[49] = 1; 
        UnifiedBinaryStream::int32ToBytes(0x40, hdr + 50);
        UnifiedBinaryStream::int32ToBytes(compData.size(), hdr + 54);
        UnifiedBinaryStream::int32ToBytes(0, hdr + 58);
        hdr[62] = 0; hdr[63] = 2;

        out.writeBytes(compData);
        return out.toByteArray();
    }
};
