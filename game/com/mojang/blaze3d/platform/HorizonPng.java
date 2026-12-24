package com.mojang.blaze3d.platform;

import java.io.IOException;

/** Not the game's: a PNG file read (the PNG specification, W3C, and RFC 1950 and 1951 for what it is packed with), its pixels as NativeImage has them. */
final class HorizonPng {
    private static final int[] LENGTHS = {3, 4, 5, 6, 7, 8, 9, 10, 11, 13, 15, 17, 19, 23, 27, 31, 35, 43, 51, 59, 67, 83, 99, 115, 131, 163, 195, 227, 258};
    private static final int[] LENGTH_BITS = {0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 2, 2, 3, 3, 3, 3, 4, 4, 4, 4, 5, 5, 5, 5, 0};
    private static final int[] DISTANCES = {1, 2, 3, 4, 5, 7, 9, 13, 17, 25, 33, 49, 65, 97, 129, 193, 257, 385, 513, 769, 1025, 1537, 2049, 3073, 4097, 6145, 8193, 12289, 16385, 24577};
    private static final int[] DISTANCE_BITS = {0, 0, 0, 0, 1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10, 11, 11, 12, 12, 13, 13};
    private static final int[] ORDER = {16, 17, 18, 0, 8, 7, 9, 6, 10, 5, 11, 4, 12, 3, 13, 2, 14, 1, 15};

    final int width, height;
    /** Each pixel, row by row: alpha, blue, green, red, from the high bits. */
    final int[] pixels;

    private final byte[] file;
    private byte[] packed = new byte[0];
    private int at, bits, held;

    HorizonPng(byte[] file) throws IOException {
        this.file = file;
        long signature = 0;
        for (int i = 0; i < 8; i++) signature = signature << 8 | (i < file.length ? file[i] & 255 : 0);
        if (signature != 0x89504E470D0A1A0AL) throw new IOException("Bad PNG Signature");
        int wide = 0, high = 0, depth = 0, kind = 0, clear = -1;
        int[] clearColor = null;
        int[] palette = new int[0];
        for (int p = 8; p + 8 <= file.length; ) {
            int length = number(p), type = number(p + 4), body = p + 8;
            if (length < 0 || body + length > file.length) throw refused("a PNG file cut short");
            if (type == 0x49484452) {
                wide = number(body);
                high = number(body + 4);
                depth = file[body + 8];
                kind = file[body + 9];
                if (file[body + 12] != 0) throw refused("an interlaced PNG file");
            } else if (type == 0x504C5445) {
                palette = new int[length / 3];
                for (int i = 0; i < palette.length; i++) palette[i] = 0xFF000000 | (file[body + i * 3 + 2] & 255) << 16 | (file[body + i * 3 + 1] & 255) << 8 | file[body + i * 3] & 255;
            } else if (type == 0x74524E53) {
                if (kind == 3) for (int i = 0; i < length && i < palette.length; i++) palette[i] = palette[i] & 0xFFFFFF | (file[body + i] & 255) << 24;
                else if (kind == 0) clear = two(body);
                else clearColor = new int[] {two(body), two(body + 2), two(body + 4)};
            } else if (type == 0x49444154) {
                byte[] longer = java.util.Arrays.copyOf(packed, packed.length + length);
                System.arraycopy(file, body, longer, packed.length, length);
                packed = longer;
            } else if (type == 0x49454E44) {
                break;
            }
            p = body + length + 4;
        }
        width = wide;
        height = high;
        int channels = kind == 0 || kind == 3 ? 1 : kind == 2 ? 3 : kind == 4 ? 2 : kind == 6 ? 4 : 0;
        if (channels == 0 || wide <= 0 || high <= 0) throw refused("a PNG file of an unknown kind");
        int row = (wide * channels * depth + 7) / 8, step = Math.max(1, channels * depth / 8);
        byte[] raw = new byte[(row + 1) * high];
        inflate(raw);
        filters(raw, row, step);
        pixels = new int[wide * high];
        int[] sample = new int[4];
        int most = (1 << Math.min(depth, 8)) - 1;
        for (int y = 0; y < high; y++) {
            int line = y * (row + 1) + 1;
            for (int x = 0; x < wide; x++) {
                boolean hidden = false;
                for (int c = 0; c < channels; c++) {
                    int i = x * channels + c;
                    int v = depth == 8 ? raw[line + i] & 255 : depth == 16 ? raw[line + i * 2] & 255 : (raw[line + i * depth / 8] & 255) >> 8 - depth - i * depth % 8 & most;
                    sample[c] = v;
                    int whole = depth == 16 ? v << 8 | raw[line + i * 2 + 1] & 255 : v;
                    if (kind == 0) hidden = whole == clear;
                    else if (clearColor != null) hidden = (c == 0 || hidden) && whole == clearColor[c];
                }
                pixels[y * wide + x] = switch (kind) {
                    case 3 -> sample[0] < palette.length ? palette[sample[0]] : 0xFF000000;
                    case 0, 4 -> {
                        int gray = sample[0] * (255 / most);
                        yield (kind == 4 ? sample[1] : hidden ? 0 : 255) << 24 | gray << 16 | gray << 8 | gray;
                    }
                    default -> (kind == 6 ? sample[3] : hidden ? 0 : 255) << 24 | sample[2] << 16 | sample[1] << 8 | sample[0];
                };
            }
        }
    }

    private static UnsupportedOperationException refused(String what) {
        return new UnsupportedOperationException(what + " isn't modelled (horizon-port-neoforge)");
    }

    private int number(int i) {
        return (file[i] & 255) << 24 | (file[i + 1] & 255) << 16 | (file[i + 2] & 255) << 8 | file[i + 3] & 255;
    }

    private int two(int i) {
        return (file[i] & 255) << 8 | file[i + 1] & 255;
    }

    /** Each row said by how it differs from the one before it and from the pixel before each. */
    private void filters(byte[] raw, int row, int step) {
        for (int y = 0; y < height; y++) {
            int line = y * (row + 1) + 1, above = line - row - 1, how = raw[line - 1];
            for (int i = 0; i < row; i++) {
                int left = i < step ? 0 : raw[line + i - step] & 255, up = y == 0 ? 0 : raw[above + i] & 255, corner = i < step || y == 0 ? 0 : raw[above + i - step] & 255;
                int guess = switch (how) {
                    case 0 -> 0;
                    case 1 -> left;
                    case 2 -> up;
                    case 3 -> (left + up) / 2;
                    case 4 -> {
                        int p = left + up - corner, a = Math.abs(p - left), b = Math.abs(p - up), c = Math.abs(p - corner);
                        yield a <= b && a <= c ? left : b <= c ? up : corner;
                    }
                    default -> throw refused("a PNG file with a filter of its own");
                };
                raw[line + i] = (byte) (raw[line + i] + guess);
            }
        }
    }

    private int bit() {
        if (held == 0) {
            if (at >= packed.length) throw refused("a PNG file whose data end early");
            bits = packed[at++] & 255;
            held = 8;
        }
        int b = bits & 1;
        bits >>= 1;
        held--;
        return b;
    }

    private int bits(int n) {
        int v = 0;
        for (int i = 0; i < n; i++) v |= bit() << i;
        return v;
    }

    /** The codes of those lengths: how many of each length, then the symbols in the order of their codes. */
    private static int[][] codes(int[] lengths, int from, int size) {
        int[] counts = new int[16], next = new int[16], symbols = new int[size];
        for (int i = 0; i < size; i++) counts[lengths[from + i]]++;
        counts[0] = 0;
        for (int i = 1; i < 16; i++) next[i] = next[i - 1] + counts[i - 1];
        for (int i = 0; i < size; i++) if (lengths[from + i] != 0) symbols[next[lengths[from + i]]++] = i;
        return new int[][] {counts, symbols};
    }

    private int symbol(int[][] codes) {
        int code = 0, first = 0, index = 0;
        for (int length = 1; length < 16; length++) {
            code |= bit();
            int count = codes[0][length];
            if (code - count < first) return codes[1][index + code - first];
            index += count;
            first = first + count << 1;
            code <<= 1;
        }
        throw refused("a PNG file whose data are wrong");
    }

    private void inflate(byte[] out) {
        at = 2;
        int to = 0;
        for (boolean last = false; !last; ) {
            last = bit() == 1;
            int kind = bits(2);
            if (kind == 0) {
                held = 0;
                int length = packed[at] & 255 | (packed[at + 1] & 255) << 8;
                at += 4;
                System.arraycopy(packed, at, out, to, length);
                at += length;
                to += length;
                continue;
            }
            int[] lengths = new int[320];
            int[][] letters, distances;
            if (kind == 1) {
                for (int i = 0; i < 288; i++) lengths[i] = i < 144 ? 8 : i < 256 ? 9 : i < 280 ? 7 : 8;
                letters = codes(lengths, 0, 288);
                for (int i = 0; i < 30; i++) lengths[i] = 5;
                distances = codes(lengths, 0, 30);
            } else {
                int many = bits(5) + 257, far = bits(5) + 1, own = bits(4) + 4;
                for (int i = 0; i < own; i++) lengths[ORDER[i]] = bits(3);
                int[][] how = codes(lengths, 0, 19);
                lengths = new int[320];
                for (int i = 0; i < many + far; ) {
                    int s = symbol(how);
                    if (s < 16) {
                        lengths[i++] = s;
                        continue;
                    }
                    int same = s == 16 ? lengths[i - 1] : 0, times = s == 16 ? 3 + bits(2) : s == 17 ? 3 + bits(3) : 11 + bits(7);
                    for (int n = 0; n < times; n++) lengths[i++] = same;
                }
                letters = codes(lengths, 0, many);
                distances = codes(lengths, many, far);
            }
            for (int s = symbol(letters); s != 256; s = symbol(letters)) {
                if (s < 256) {
                    out[to++] = (byte) s;
                    continue;
                }
                int length = LENGTHS[s - 257] + bits(LENGTH_BITS[s - 257]), d = symbol(distances), back = DISTANCES[d] + bits(DISTANCE_BITS[d]);
                for (int i = 0; i < length; i++, to++) out[to] = out[to - back];
            }
        }
    }
}
