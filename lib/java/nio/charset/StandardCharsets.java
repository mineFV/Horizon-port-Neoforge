package java.nio.charset;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.util.Arrays;

/**
 * The model of java.nio.charset.StandardCharsets: UTF-8, ISO-8859-1, US-ASCII, UTF-16, UTF-16BE,
 * and UTF-16LE with full stateful CharsetEncoder and CharsetDecoder implementations.
 */
public final class StandardCharsets {
    private static final int K_UTF8 = 0;
    private static final int K_LATIN1 = 1;
    private static final int K_ASCII = 2;
    private static final int K_UTF16BE = 3;
    private static final int K_UTF16LE = 4;
    private static final int K_UTF16 = 5;

    private StandardCharsets() {}

    public static final Charset US_ASCII = new Builtin("US-ASCII", new String[]{
            "iso-ir-6", "ANSI_X3.4-1986", "ISO_646.irv:1983", "ASCII", "ISO646-US",
            "us", "IBM367", "cp367", "csASCII", "default", "646", "iso_646.irv:1991", "ANSI_X3.4-1968"
    }, K_ASCII);

    public static final Charset ISO_8859_1 = new Builtin("ISO-8859-1", new String[]{
            "iso-ir-100", "ISO_8859-1", "latin1", "l1", "IBM819", "cp819", "csISOLatin1",
            "819", "IBM-819", "ISO8859_1", "ISO_8859-1:1987", "ISO_8859_1", "8859_1", "ISO8859-1"
    }, K_LATIN1);

    public static final Charset UTF_8 = new Builtin("UTF-8", new String[]{
            "UTF8", "unicode-1-1-utf-8"
    }, K_UTF8);

    public static final Charset UTF_16BE = new Builtin("UTF-16BE", new String[]{
            "UTF_16BE", "ISO-10646-UCS-2", "X-UTF-16BE", "UnicodeBigUnmarked"
    }, K_UTF16BE);

    public static final Charset UTF_16LE = new Builtin("UTF-16LE", new String[]{
            "UTF_16LE", "X-UTF-16LE", "UnicodeLittleUnmarked"
    }, K_UTF16LE);

    public static final Charset UTF_16 = new Builtin("UTF-16", new String[]{
            "UTF_16", "unicode", "utf16", "UnicodeBig"
    }, K_UTF16);

    static final Charset[] ALL = {US_ASCII, ISO_8859_1, UTF_8, UTF_16BE, UTF_16LE, UTF_16};

    static final class Builtin extends Charset {
        private final int kind;

        Builtin(String name, String[] aliases, int kind) {
            super(name, aliases);
            this.kind = kind;
        }

        @Override
        public boolean contains(Charset cs) {
            if (cs == null) return false;
            if (this.equals(cs)) return true;
            return switch (kind) {
                case K_UTF8, K_UTF16, K_UTF16BE, K_UTF16LE -> true;
                case K_LATIN1 -> cs.equals(US_ASCII);
                default -> false;
            };
        }

        @Override
        public CharsetDecoder newDecoder() {
            return switch (kind) {
                case K_UTF8 -> new Utf8Decoder(this);
                case K_LATIN1 -> new SingleByteDecoder(this, false);
                case K_ASCII -> new SingleByteDecoder(this, true);
                case K_UTF16BE -> new Utf16Decoder(this, 1);
                case K_UTF16LE -> new Utf16Decoder(this, 2);
                case K_UTF16 -> new Utf16Decoder(this, 0);
                default -> throw new AssertionError();
            };
        }

        @Override
        public CharsetEncoder newEncoder() {
            return switch (kind) {
                case K_UTF8 -> new Utf8Encoder(this);
                case K_LATIN1 -> new SingleByteEncoder(this, 0xFF);
                case K_ASCII -> new SingleByteEncoder(this, 0x7F);
                case K_UTF16BE -> new Utf16Encoder(this, false, false);
                case K_UTF16LE -> new Utf16Encoder(this, true, false);
                case K_UTF16 -> new Utf16Encoder(this, false, true);
                default -> throw new AssertionError();
            };
        }

        byte[] encodeChars(char[] units) {
            if (kind == K_UTF16 || kind == K_UTF16BE || kind == K_UTF16LE) {
                if (units.length == 0) return new byte[0];
                boolean little = (kind == K_UTF16LE);
                boolean bom = (kind == K_UTF16);
                byte[] out = new byte[(units.length + (bom ? 1 : 0)) * 2];
                int n = 0;
                if (bom) {
                    out[n++] = (byte) 0xFE;
                    out[n++] = (byte) 0xFF;
                }
                for (int i = 0; i < units.length; i++) {
                    char c = units[i];
                    if (Character.isHighSurrogate(c) && i + 1 < units.length && Character.isLowSurrogate(units[i + 1])) {
                        char lo = units[++i];
                        put16(out, n, c, little);
                        n += 2;
                        put16(out, n, lo, little);
                        n += 2;
                    } else if (Character.isSurrogate(c)) {
                        put16(out, n, '\uFFFD', little);
                        n += 2;
                    } else {
                        put16(out, n, c, little);
                        n += 2;
                    }
                }
                return out;
            }
            byte[] out = new byte[kind == K_UTF8 ? units.length * 3 : units.length];
            int n = 0;
            for (int i = 0; i < units.length; i++) {
                char c = units[i];
                boolean pair = Character.isHighSurrogate(c) && i + 1 < units.length && Character.isLowSurrogate(units[i + 1]);
                if (kind != K_UTF8) {
                    int limit = kind == K_LATIN1 ? 0xFF : 0x7F;
                    if (c <= limit) {
                        out[n++] = (byte) c;
                    } else {
                        if (pair) i++;
                        out[n++] = (byte) '?';
                    }
                } else if (c < 0x80) {
                    out[n++] = (byte) c;
                } else if (c < 0x800) {
                    out[n++] = (byte) (0xC0 | (c >> 6));
                    out[n++] = (byte) (0x80 | (c & 0x3F));
                } else if (pair) {
                    int cp = Character.toCodePoint(c, units[++i]);
                    if (out.length < n + 4) out = Arrays.copyOf(out, out.length + 4);
                    out[n++] = (byte) (0xF0 | (cp >> 18));
                    out[n++] = (byte) (0x80 | ((cp >> 12) & 0x3F));
                    out[n++] = (byte) (0x80 | ((cp >> 6) & 0x3F));
                    out[n++] = (byte) (0x80 | (cp & 0x3F));
                } else if (Character.isSurrogate(c)) {
                    out[n++] = (byte) '?';
                } else {
                    out[n++] = (byte) (0xE0 | (c >> 12));
                    out[n++] = (byte) (0x80 | ((c >> 6) & 0x3F));
                    out[n++] = (byte) (0x80 | (c & 0x3F));
                }
            }
            return n == out.length ? out : Arrays.copyOf(out, n);
        }

        private static void put16(byte[] out, int pos, char c, boolean little) {
            if (little) {
                out[pos] = (byte) c;
                out[pos + 1] = (byte) (c >>> 8);
            } else {
                out[pos] = (byte) (c >>> 8);
                out[pos + 1] = (byte) c;
            }
        }

        char[] decodeBytes(byte[] bytes, int offset, int length) {
            if (kind == K_LATIN1) {
                char[] out = new char[length];
                for (int i = 0; i < length; i++) out[i] = (char) (bytes[offset + i] & 0xFF);
                return out;
            }
            if (kind == K_ASCII) {
                char[] out = new char[length];
                for (int i = 0; i < length; i++) {
                    byte b = bytes[offset + i];
                    out[i] = b >= 0 ? (char) b : '\uFFFD';
                }
                return out;
            }
            if (kind == K_UTF16 || kind == K_UTF16BE || kind == K_UTF16LE) {
                int pos = offset;
                int end = offset + length;
                boolean little = (kind == K_UTF16LE);
                if (kind == K_UTF16 && length >= 2) {
                    int b0 = bytes[pos] & 0xFF;
                    int b1 = bytes[pos + 1] & 0xFF;
                    if (b0 == 0xFE && b1 == 0xFF) {
                        little = false;
                        pos += 2;
                    } else if (b0 == 0xFF && b1 == 0xFE) {
                        little = true;
                        pos += 2;
                    }
                }
                char[] out = new char[(end - pos + 1) / 2];
                int n = 0;
                while (pos + 1 < end) {
                    int b0 = bytes[pos] & 0xFF;
                    int b1 = bytes[pos + 1] & 0xFF;
                    char c = little ? (char) ((b1 << 8) | b0) : (char) ((b0 << 8) | b1);
                    pos += 2;
                    if (Character.isHighSurrogate(c)) {
                        if (pos + 1 < end) {
                            int b2 = bytes[pos] & 0xFF;
                            int b3 = bytes[pos + 1] & 0xFF;
                            char lo = little ? (char) ((b3 << 8) | b2) : (char) ((b2 << 8) | b3);
                            if (Character.isLowSurrogate(lo)) {
                                out[n++] = c;
                                out[n++] = lo;
                                pos += 2;
                                continue;
                            }
                        }
                        out[n++] = '\uFFFD';
                    } else if (Character.isLowSurrogate(c)) {
                        out[n++] = '\uFFFD';
                    } else {
                        out[n++] = c;
                    }
                }
                if (pos < end) out[n++] = '\uFFFD';
                return n == out.length ? out : Arrays.copyOf(out, n);
            }
            // UTF-8 maximal-subpart U+FFFD replacement
            char[] out = new char[length];
            int n = 0;
            int end = offset + length;
            for (int i = offset; i < end; ) {
                int b1 = bytes[i] & 0xFF;
                if (b1 < 0x80) {
                    out[n++] = (char) b1;
                    i++;
                } else if (b1 >= 0xC2 && b1 <= 0xDF) {
                    if (i + 1 < end && (bytes[i + 1] & 0xC0) == 0x80) {
                        out[n++] = (char) (((b1 & 0x1F) << 6) | (bytes[i + 1] & 0x3F));
                        i += 2;
                    } else {
                        out[n++] = '\uFFFD';
                        i++;
                    }
                } else if (b1 >= 0xE0 && b1 <= 0xEF) {
                    int lo2 = (b1 == 0xE0) ? 0xA0 : 0x80;
                    int hi2 = (b1 == 0xED) ? 0x9F : 0xBF;
                    if (i + 1 < end) {
                        int b2 = bytes[i + 1] & 0xFF;
                        if (b2 >= lo2 && b2 <= hi2) {
                            if (i + 2 < end && (bytes[i + 2] & 0xC0) == 0x80) {
                                out[n++] = (char) (((b1 & 0x0F) << 12) | ((b2 & 0x3F) << 6) | (bytes[i + 2] & 0x3F));
                                i += 3;
                            } else {
                                out[n++] = '\uFFFD';
                                i += 2;
                            }
                        } else {
                            out[n++] = '\uFFFD';
                            i++;
                        }
                    } else {
                        out[n++] = '\uFFFD';
                        i++;
                    }
                } else if (b1 >= 0xF0 && b1 <= 0xF4) {
                    int lo2 = (b1 == 0xF0) ? 0x90 : 0x80;
                    int hi2 = (b1 == 0xF4) ? 0x8F : 0xBF;
                    if (i + 1 < end) {
                        int b2 = bytes[i + 1] & 0xFF;
                        if (b2 >= lo2 && b2 <= hi2) {
                            if (i + 2 < end && (bytes[i + 2] & 0xC0) == 0x80) {
                                int b3 = bytes[i + 2] & 0xFF;
                                if (i + 3 < end && (bytes[i + 3] & 0xC0) == 0x80) {
                                    int cp = ((b1 & 0x07) << 18) | ((b2 & 0x3F) << 12)
                                            | ((b3 & 0x3F) << 6) | (bytes[i + 3] & 0x3F);
                                    out[n++] = Character.highSurrogate(cp);
                                    out[n++] = Character.lowSurrogate(cp);
                                    i += 4;
                                } else {
                                    out[n++] = '\uFFFD';
                                    i += 3;
                                }
                            } else {
                                out[n++] = '\uFFFD';
                                i += 2;
                            }
                        } else {
                            out[n++] = '\uFFFD';
                            i++;
                        }
                    } else {
                        out[n++] = '\uFFFD';
                        i++;
                    }
                } else {
                    out[n++] = '\uFFFD';
                    i++;
                }
            }
            return n == out.length ? out : Arrays.copyOf(out, n);
        }
    }

    private static final class SingleByteDecoder extends CharsetDecoder {
        private final boolean ascii;

        SingleByteDecoder(Charset cs, boolean ascii) {
            super(cs, 1.0f, 1.0f);
            this.ascii = ascii;
        }

        @Override
        protected CoderResult decodeLoop(ByteBuffer in, CharBuffer out) {
            while (in.hasRemaining()) {
                if (!out.hasRemaining()) return CoderResult.OVERFLOW;
                byte b = in.get();
                if (ascii && b < 0) {
                    in.position(in.position() - 1);
                    return CoderResult.malformedForLength(1);
                }
                out.put((char) (b & 0xFF));
            }
            return CoderResult.UNDERFLOW;
        }
    }

    private static final class SingleByteEncoder extends CharsetEncoder {
        private final int maxChar;

        SingleByteEncoder(Charset cs, int maxChar) {
            super(cs, 1.0f, 1.0f);
            this.maxChar = maxChar;
        }

        @Override
        protected CoderResult encodeLoop(CharBuffer in, ByteBuffer out) {
            while (in.hasRemaining()) {
                char c = in.get(in.position());
                if (c <= maxChar) {
                    if (!out.hasRemaining()) return CoderResult.OVERFLOW;
                    in.get();
                    out.put((byte) c);
                } else if (Character.isHighSurrogate(c)) {
                    if (in.remaining() < 2) return CoderResult.UNDERFLOW;
                    char lo = in.get(in.position() + 1);
                    return Character.isLowSurrogate(lo)
                            ? CoderResult.unmappableForLength(2)
                            : CoderResult.malformedForLength(1);
                } else if (Character.isLowSurrogate(c)) {
                    return CoderResult.malformedForLength(1);
                } else {
                    return CoderResult.unmappableForLength(1);
                }
            }
            return CoderResult.UNDERFLOW;
        }
    }

    private static final class Utf8Decoder extends CharsetDecoder {
        Utf8Decoder(Charset cs) {
            super(cs, 1.0f, 1.0f);
        }

        @Override
        protected CoderResult decodeLoop(ByteBuffer in, CharBuffer out) {
            while (in.hasRemaining()) {
                int p = in.position();
                int rem = in.limit() - p;
                int b1 = in.get(p) & 0xFF;
                if (b1 < 0x80) {
                    if (!out.hasRemaining()) return CoderResult.OVERFLOW;
                    in.position(p + 1);
                    out.put((char) b1);
                } else if (b1 >= 0xC2 && b1 <= 0xDF) {
                    if (rem < 2) return CoderResult.UNDERFLOW;
                    int b2 = in.get(p + 1) & 0xFF;
                    if ((b2 & 0xC0) != 0x80) return CoderResult.malformedForLength(1);
                    if (!out.hasRemaining()) return CoderResult.OVERFLOW;
                    in.position(p + 2);
                    out.put((char) (((b1 & 0x1F) << 6) | (b2 & 0x3F)));
                } else if (b1 >= 0xE0 && b1 <= 0xEF) {
                    int lo2 = (b1 == 0xE0) ? 0xA0 : 0x80;
                    int hi2 = (b1 == 0xED) ? 0x9F : 0xBF;
                    if (rem < 2) return CoderResult.UNDERFLOW;
                    int b2 = in.get(p + 1) & 0xFF;
                    if (b2 < lo2 || b2 > hi2) return CoderResult.malformedForLength(1);
                    if (rem < 3) return CoderResult.UNDERFLOW;
                    int b3 = in.get(p + 2) & 0xFF;
                    if ((b3 & 0xC0) != 0x80) return CoderResult.malformedForLength(2);
                    if (!out.hasRemaining()) return CoderResult.OVERFLOW;
                    in.position(p + 3);
                    out.put((char) (((b1 & 0x0F) << 12) | ((b2 & 0x3F) << 6) | (b3 & 0x3F)));
                } else if (b1 >= 0xF0 && b1 <= 0xF4) {
                    int lo2 = (b1 == 0xF0) ? 0x90 : 0x80;
                    int hi2 = (b1 == 0xF4) ? 0x8F : 0xBF;
                    if (rem < 2) return CoderResult.UNDERFLOW;
                    int b2 = in.get(p + 1) & 0xFF;
                    if (b2 < lo2 || b2 > hi2) return CoderResult.malformedForLength(1);
                    if (rem < 3) return CoderResult.UNDERFLOW;
                    int b3 = in.get(p + 2) & 0xFF;
                    if ((b3 & 0xC0) != 0x80) return CoderResult.malformedForLength(2);
                    if (rem < 4) return CoderResult.UNDERFLOW;
                    int b4 = in.get(p + 3) & 0xFF;
                    if ((b4 & 0xC0) != 0x80) return CoderResult.malformedForLength(3);
                    if (out.remaining() < 2) return CoderResult.OVERFLOW;
                    int cp = ((b1 & 0x07) << 18) | ((b2 & 0x3F) << 12) | ((b3 & 0x3F) << 6) | (b4 & 0x3F);
                    in.position(p + 4);
                    out.put(Character.highSurrogate(cp));
                    out.put(Character.lowSurrogate(cp));
                } else {
                    return CoderResult.malformedForLength(1);
                }
            }
            return CoderResult.UNDERFLOW;
        }
    }

    private static final class Utf8Encoder extends CharsetEncoder {
        Utf8Encoder(Charset cs) {
            super(cs, 1.1f, 3.0f);
        }

        @Override
        protected CoderResult encodeLoop(CharBuffer in, ByteBuffer out) {
            while (in.hasRemaining()) {
                int p = in.position();
                char c = in.get(p);
                if (c < 0x80) {
                    if (!out.hasRemaining()) return CoderResult.OVERFLOW;
                    in.position(p + 1);
                    out.put((byte) c);
                } else if (c < 0x800) {
                    if (out.remaining() < 2) return CoderResult.OVERFLOW;
                    in.position(p + 1);
                    out.put((byte) (0xC0 | (c >> 6)));
                    out.put((byte) (0x80 | (c & 0x3F)));
                } else if (Character.isHighSurrogate(c)) {
                    if (in.remaining() < 2) return CoderResult.UNDERFLOW;
                    char lo = in.get(p + 1);
                    if (!Character.isLowSurrogate(lo)) return CoderResult.malformedForLength(1);
                    if (out.remaining() < 4) return CoderResult.OVERFLOW;
                    int cp = Character.toCodePoint(c, lo);
                    in.position(p + 2);
                    out.put((byte) (0xF0 | (cp >> 18)));
                    out.put((byte) (0x80 | ((cp >> 12) & 0x3F)));
                    out.put((byte) (0x80 | ((cp >> 6) & 0x3F)));
                    out.put((byte) (0x80 | (cp & 0x3F)));
                } else if (Character.isLowSurrogate(c)) {
                    return CoderResult.malformedForLength(1);
                } else {
                    if (out.remaining() < 3) return CoderResult.OVERFLOW;
                    in.position(p + 1);
                    out.put((byte) (0xE0 | (c >> 12)));
                    out.put((byte) (0x80 | ((c >> 6) & 0x3F)));
                    out.put((byte) (0x80 | (c & 0x3F)));
                }
            }
            return CoderResult.UNDERFLOW;
        }
    }

    private static final class Utf16Decoder extends CharsetDecoder {
        /** 0: auto BOM, 1: BE, 2: LE. */
        private final int initialMode;
        private int activeMode;

        Utf16Decoder(Charset cs, int mode) {
            super(cs, 0.5f, 1.0f);
            this.initialMode = mode;
            this.activeMode = mode;
        }

        @Override
        protected void implReset() {
            activeMode = initialMode;
        }

        private char readUnit(ByteBuffer in, int pos, boolean little) {
            int b0 = in.get(pos) & 0xFF;
            int b1 = in.get(pos + 1) & 0xFF;
            return little ? (char) ((b1 << 8) | b0) : (char) ((b0 << 8) | b1);
        }

        @Override
        protected CoderResult decodeLoop(ByteBuffer in, CharBuffer out) {
            while (in.remaining() >= 2) {
                int p = in.position();
                if (activeMode == 0) {
                    int b0 = in.get(p) & 0xFF;
                    int b1 = in.get(p + 1) & 0xFF;
                    if (b0 == 0xFE && b1 == 0xFF) {
                        activeMode = 1;
                        in.position(p + 2);
                        continue;
                    } else if (b0 == 0xFF && b1 == 0xFE) {
                        activeMode = 2;
                        in.position(p + 2);
                        continue;
                    } else {
                        activeMode = 1;
                    }
                }
                boolean little = (activeMode == 2);
                char c = readUnit(in, p, little);
                if (Character.isHighSurrogate(c)) {
                    if (in.remaining() < 4) return CoderResult.UNDERFLOW;
                    char lo = readUnit(in, p + 2, little);
                    if (!Character.isLowSurrogate(lo)) return CoderResult.malformedForLength(2);
                    if (out.remaining() < 2) return CoderResult.OVERFLOW;
                    in.position(p + 4);
                    out.put(c);
                    out.put(lo);
                } else if (Character.isLowSurrogate(c)) {
                    return CoderResult.malformedForLength(2);
                } else {
                    if (!out.hasRemaining()) return CoderResult.OVERFLOW;
                    in.position(p + 2);
                    out.put(c);
                }
            }
            return CoderResult.UNDERFLOW;
        }
    }

    private static final class Utf16Encoder extends CharsetEncoder {
        private final boolean little;
        private final boolean emitBom;
        private boolean bomPending;

        Utf16Encoder(Charset cs, boolean little, boolean emitBom) {
            super(cs, 2.0f, emitBom ? 4.0f : 2.0f,
                    little ? new byte[]{(byte) 0xFD, (byte) 0xFF} : new byte[]{(byte) 0xFF, (byte) 0xFD});
            this.little = little;
            this.emitBom = emitBom;
            this.bomPending = emitBom;
        }

        @Override
        protected void implReset() {
            bomPending = emitBom;
        }

        private void emitUnit(ByteBuffer out, char c) {
            if (little) {
                out.put((byte) c);
                out.put((byte) (c >>> 8));
            } else {
                out.put((byte) (c >>> 8));
                out.put((byte) c);
            }
        }

        @Override
        protected CoderResult encodeLoop(CharBuffer in, ByteBuffer out) {
            if (bomPending && in.hasRemaining()) {
                if (out.remaining() < 2) return CoderResult.OVERFLOW;
                emitUnit(out, '\uFEFF');
                bomPending = false;
            }
            while (in.hasRemaining()) {
                int p = in.position();
                char c = in.get(p);
                if (Character.isHighSurrogate(c)) {
                    if (in.remaining() < 2) return CoderResult.UNDERFLOW;
                    char lo = in.get(p + 1);
                    if (!Character.isLowSurrogate(lo)) return CoderResult.malformedForLength(1);
                    if (out.remaining() < 4) return CoderResult.OVERFLOW;
                    in.position(p + 2);
                    emitUnit(out, c);
                    emitUnit(out, lo);
                } else if (Character.isLowSurrogate(c)) {
                    return CoderResult.malformedForLength(1);
                } else {
                    if (out.remaining() < 2) return CoderResult.OVERFLOW;
                    in.position(p + 1);
                    emitUnit(out, c);
                }
            }
            return CoderResult.UNDERFLOW;
        }
    }
}
