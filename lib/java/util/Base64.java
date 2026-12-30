package java.util;

import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/** The model of java.util.Base64 implementing RFC 4648 (Basic, URL) and RFC 2045 (MIME). */
public class Base64 {
    private Base64() {}

    private static final char[] BASIC_ALPHABET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/".toCharArray();
    private static final char[] URL_ALPHABET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_".toCharArray();

    private static final int[] BASIC_REV = buildReverseTable(BASIC_ALPHABET);
    private static final int[] URL_REV = buildReverseTable(URL_ALPHABET);

    private static int[] buildReverseTable(char[] alpha) {
        int[] rev = new int[256];
        Arrays.fill(rev, -1);
        for (int i = 0; i < alpha.length; i++) rev[alpha[i]] = i;
        rev['='] = -2;
        return rev;
    }

    public static Encoder getEncoder() { return Encoder.BASIC; }

    public static Encoder getUrlEncoder() { return Encoder.URL; }

    public static Encoder getMimeEncoder() { return Encoder.MIME; }

    public static Encoder getMimeEncoder(int lineLength, byte[] lineSeparator) {
        Objects.requireNonNull(lineSeparator);
        for (byte b : lineSeparator) {
            if (BASIC_REV[b & 0xFF] != -1) {
                throw new IllegalArgumentException("Illegal base64 line separator character 0x" + Integer.toString(b & 0xFF, 16));
            }
        }
        int rounded = (lineLength >> 2) << 2;
        if (rounded <= 0) return Encoder.BASIC;
        return new Encoder(false, lineSeparator.clone(), rounded, true);
    }

    public static Decoder getDecoder() { return Decoder.BASIC; }

    public static Decoder getUrlDecoder() { return Decoder.URL; }

    public static Decoder getMimeDecoder() { return Decoder.MIME; }

    public static class Encoder {
        static final Encoder BASIC = new Encoder(false, null, -1, true);
        static final Encoder URL = new Encoder(true, null, -1, true);
        static final Encoder MIME = new Encoder(false, new byte[]{'\r', '\n'}, 76, true);

        private final boolean urlSafe;
        private final byte[] lineSep;
        private final int lineMax;
        private final boolean padded;

        private Encoder(boolean urlSafe, byte[] lineSep, int lineMax, boolean padded) {
            this.urlSafe = urlSafe;
            this.lineSep = lineSep;
            this.lineMax = lineMax;
            this.padded = padded;
        }

        public Encoder withoutPadding() {
            return padded ? new Encoder(urlSafe, lineSep, lineMax, false) : this;
        }

        private int encodedLength(int srcLen) {
            int len;
            if (padded) {
                len = 4 * ((srcLen + 2) / 3);
            } else {
                int rem = srcLen % 3;
                len = 4 * (srcLen / 3) + (rem == 0 ? 0 : rem + 1);
            }
            if (lineMax > 0 && len > 0) {
                len += ((len - 1) / lineMax) * lineSep.length;
            }
            return len;
        }

        public byte[] encode(byte[] src) {
            int outLen = encodedLength(src.length);
            byte[] dst = new byte[outLen];
            int written = encodeRange(src, 0, src.length, dst);
            return written == dst.length ? dst : Arrays.copyOf(dst, written);
        }

        public int encode(byte[] src, byte[] dst) {
            int needed = encodedLength(src.length);
            if (dst.length < needed) {
                throw new IllegalArgumentException("Output byte array is too small for encoding all input bytes");
            }
            return encodeRange(src, 0, src.length, dst);
        }

        public String encodeToString(byte[] src) {
            byte[] encoded = encode(src);
            return new String(encoded, StandardCharsets.ISO_8859_1);
        }

        public ByteBuffer encode(ByteBuffer buffer) {
            byte[] src = new byte[buffer.remaining()];
            buffer.get(src);
            return ByteBuffer.wrap(encode(src));
        }

        public OutputStream wrap(OutputStream os) {
            Objects.requireNonNull(os);
            return new EncodingStream(os, urlSafe ? URL_ALPHABET : BASIC_ALPHABET, lineSep, lineMax, padded);
        }

        private int encodeRange(byte[] src, int off, int end, byte[] dst) {
            char[] alpha = urlSafe ? URL_ALPHABET : BASIC_ALPHABET;
            int sp = off;
            int dp = 0;
            int col = 0;
            int fullEnd = off + ((end - off) / 3) * 3;
            while (sp < fullEnd) {
                int bits = ((src[sp++] & 0xFF) << 16) | ((src[sp++] & 0xFF) << 8) | (src[sp++] & 0xFF);
                dst[dp++] = (byte) alpha[(bits >>> 18) & 0x3F];
                dst[dp++] = (byte) alpha[(bits >>> 12) & 0x3F];
                dst[dp++] = (byte) alpha[(bits >>> 6) & 0x3F];
                dst[dp++] = (byte) alpha[bits & 0x3F];
                col += 4;
                if (lineMax > 0 && col == lineMax && sp < end) {
                    for (byte b : lineSep) dst[dp++] = b;
                    col = 0;
                }
            }
            int rem = end - sp;
            if (rem > 0) {
                int b0 = src[sp++] & 0xFF;
                dst[dp++] = (byte) alpha[b0 >>> 2];
                if (rem == 1) {
                    dst[dp++] = (byte) alpha[(b0 << 4) & 0x3F];
                    if (padded) {
                        dst[dp++] = '=';
                        dst[dp++] = '=';
                    }
                } else {
                    int b1 = src[sp] & 0xFF;
                    dst[dp++] = (byte) alpha[((b0 << 4) & 0x3F) | (b1 >>> 4)];
                    dst[dp++] = (byte) alpha[(b1 << 2) & 0x3F];
                    if (padded) dst[dp++] = '=';
                }
            }
            return dp;
        }
    }

    public static class Decoder {
        static final Decoder BASIC = new Decoder(false, false);
        static final Decoder URL = new Decoder(true, false);
        static final Decoder MIME = new Decoder(false, true);

        private final boolean urlSafe;
        private final boolean mime;

        private Decoder(boolean urlSafe, boolean mime) {
            this.urlSafe = urlSafe;
            this.mime = mime;
        }

        public byte[] decode(byte[] src) {
            byte[] dst = new byte[maxDecodedLength(src, 0, src.length)];
            int n = decodeRange(src, 0, src.length, dst);
            return n == dst.length ? dst : Arrays.copyOf(dst, n);
        }

        public byte[] decode(String src) {
            return decode(src.getBytes(StandardCharsets.ISO_8859_1));
        }

        public int decode(byte[] src, byte[] dst) {
            int max = maxDecodedLength(src, 0, src.length);
            if (dst.length < max) {
                throw new IllegalArgumentException("Output byte array is too small for decoding all input bytes");
            }
            return decodeRange(src, 0, src.length, dst);
        }

        public ByteBuffer decode(ByteBuffer buffer) {
            int pos = buffer.position();
            try {
                byte[] src = new byte[buffer.remaining()];
                buffer.get(src);
                return ByteBuffer.wrap(decode(src));
            } catch (IllegalArgumentException ex) {
                buffer.position(pos);
                throw ex;
            }
        }

        public InputStream wrap(InputStream is) {
            Objects.requireNonNull(is);
            return new DecodingStream(is, urlSafe ? URL_REV : BASIC_REV, mime);
        }

        private int maxDecodedLength(byte[] src, int sp, int end) {
            int[] rev = urlSafe ? URL_REV : BASIC_REV;
            int count = 0;
            int pad = 0;
            if (mime) {
                for (int i = sp; i < end; i++) {
                    int b = src[i] & 0xFF;
                    if (b == '=') { pad++; break; }
                    if (rev[b] >= 0) count++;
                }
            } else {
                count = end - sp;
                if (count == 0) return 0;
                if (count >= 1 && src[end - 1] == '=') {
                    pad++;
                    if (count >= 2 && src[end - 2] == '=') pad++;
                }
                count -= pad;
            }
            return (count * 3) / 4;
        }

        private int decodeRange(byte[] src, int sp, int end, byte[] dst) {
            int[] rev = urlSafe ? URL_REV : BASIC_REV;
            int dp = 0;
            int bits = 0;
            int shift = 18;
            while (sp < end) {
                int b = src[sp++] & 0xFF;
                int val = rev[b];
                if (val < 0) {
                    if (val == -2) { // '=' padding
                        if (shift == 18 || shift == 12) {
                            throw new IllegalArgumentException("Input byte array has wrong 4-byte ending unit");
                        }
                        if (shift == 6) {
                            // Need a second '='
                            int nextEq = -1;
                            while (sp < end) {
                                int nb = src[sp++] & 0xFF;
                                if (nb == '=') { nextEq = nb; break; }
                                if (!mime) throw new IllegalArgumentException("Input byte array has wrong 4-byte ending unit");
                                if (rev[nb] >= 0) throw new IllegalArgumentException("Input byte array has wrong 4-byte ending unit");
                            }
                            if (nextEq != '=') {
                                throw new IllegalArgumentException("Input byte array has wrong 4-byte ending unit");
                            }
                        }
                        // Ensure no trailing base64 data after padding
                        if (!mime && sp < end) {
                            throw new IllegalArgumentException("Input byte array has incorrect ending byte at " + sp);
                        }
                        break;
                    }
                    if (mime) continue;
                    throw new IllegalArgumentException("Illegal base64 character " + Integer.toString(b, 16));
                }
                bits |= val << shift;
                shift -= 6;
                if (shift < 0) {
                    dst[dp++] = (byte) (bits >> 16);
                    dst[dp++] = (byte) (bits >> 8);
                    dst[dp++] = (byte) bits;
                    bits = 0;
                    shift = 18;
                }
            }
            if (shift == 6) {
                dst[dp++] = (byte) (bits >> 16);
            } else if (shift == 0) {
                dst[dp++] = (byte) (bits >> 16);
                dst[dp++] = (byte) (bits >> 8);
            } else if (shift == 12) {
                throw new IllegalArgumentException("Last unit does not have enough valid bits");
            }
            return dp;
        }
    }

    private static final class EncodingStream extends FilterOutputStream {
        private final char[] alpha;
        private final byte[] lineSep;
        private final int lineMax;
        private final boolean padded;
        private int pendingCount;
        private int b0, b1;
        private int col;
        private boolean closed;

        EncodingStream(OutputStream out, char[] alpha, byte[] lineSep, int lineMax, boolean padded) {
            super(out);
            this.alpha = alpha;
            this.lineSep = lineSep;
            this.lineMax = lineMax;
            this.padded = padded;
        }

        private void maybeNewLine() throws IOException {
            if (lineMax > 0 && col == lineMax) {
                out.write(lineSep);
                col = 0;
            }
        }

        @Override
        public void write(int b) throws IOException {
            if (closed) throw new IOException("Stream is closed");
            b &= 0xFF;
            if (pendingCount == 0) {
                b0 = b;
                pendingCount = 1;
            } else if (pendingCount == 1) {
                b1 = b;
                pendingCount = 2;
            } else {
                maybeNewLine();
                int bits = (b0 << 16) | (b1 << 8) | b;
                out.write(alpha[(bits >>> 18) & 0x3F]);
                out.write(alpha[(bits >>> 12) & 0x3F]);
                out.write(alpha[(bits >>> 6) & 0x3F]);
                out.write(alpha[bits & 0x3F]);
                col += 4;
                pendingCount = 0;
            }
        }

        @Override
        public void write(byte[] buf, int off, int len) throws IOException {
            if (closed) throw new IOException("Stream is closed");
            Objects.checkFromIndexSize(off, len, buf.length);
            for (int i = 0; i < len; i++) write(buf[off + i]);
        }

        @Override
        public void close() throws IOException {
            if (closed) return;
            closed = true;
            if (pendingCount == 1) {
                maybeNewLine();
                out.write(alpha[b0 >>> 2]);
                out.write(alpha[(b0 << 4) & 0x3F]);
                if (padded) { out.write('='); out.write('='); }
            } else if (pendingCount == 2) {
                maybeNewLine();
                out.write(alpha[b0 >>> 2]);
                out.write(alpha[((b0 << 4) & 0x3F) | (b1 >>> 4)]);
                out.write(alpha[(b1 << 2) & 0x3F]);
                if (padded) out.write('=');
            }
            pendingCount = 0;
            out.close();
        }
    }

    private static final class DecodingStream extends InputStream {
        private final InputStream in;
        private final int[] rev;
        private final boolean mime;
        private final byte[] outBuf = new byte[3];
        private int outPos = 3;
        private int outEnd = 3;
        private boolean eof;
        private boolean closed;

        DecodingStream(InputStream in, int[] rev, boolean mime) {
            this.in = in;
            this.rev = rev;
            this.mime = mime;
        }

        @Override
        public int read() throws IOException {
            if (closed) throw new IOException("Stream is closed");
            if (outPos >= outEnd && !fillChunk()) return -1;
            return outBuf[outPos++] & 0xFF;
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            if (closed) throw new IOException("Stream is closed");
            Objects.checkFromIndexSize(off, len, b.length);
            if (len == 0) return 0;
            int total = 0;
            while (total < len) {
                if (outPos >= outEnd && !fillChunk()) {
                    return total == 0 ? -1 : total;
                }
                int avail = Math.min(len - total, outEnd - outPos);
                System.arraycopy(outBuf, outPos, b, off + total, avail);
                outPos += avail;
                total += avail;
            }
            return total;
        }

        private boolean fillChunk() throws IOException {
            if (eof) return false;
            int bits = 0;
            int count = 0;
            while (count < 4) {
                int v = in.read();
                if (v < 0) {
                    eof = true;
                    break;
                }
                int d = rev[v];
                if (d == -2) { // '='
                    if (count < 2) throw new IOException("Base64 stream has incorrect padding");
                    if (count == 2) {
                        int v2 = in.read();
                        if (v2 != '=') throw new IOException("Base64 stream has incorrect padding");
                    }
                    eof = true;
                    break;
                }
                if (d < 0) {
                    if (mime) continue;
                    throw new IOException("Illegal base64 character " + Integer.toString(v, 16));
                }
                bits = (bits << 6) | d;
                count++;
            }
            if (count == 0) return false;
            if (count == 1) throw new IOException("Base64 stream has one un-decoded dangling byte");
            outPos = 0;
            if (count == 4) {
                outBuf[0] = (byte) (bits >> 16);
                outBuf[1] = (byte) (bits >> 8);
                outBuf[2] = (byte) bits;
                outEnd = 3;
            } else if (count == 3) {
                bits <<= 6;
                outBuf[0] = (byte) (bits >> 16);
                outBuf[1] = (byte) (bits >> 8);
                outEnd = 2;
            } else {
                bits <<= 12;
                outBuf[0] = (byte) (bits >> 16);
                outEnd = 1;
            }
            return true;
        }

        @Override
        public void close() throws IOException {
            if (!closed) {
                closed = true;
                in.close();
            }
        }
    }
}
