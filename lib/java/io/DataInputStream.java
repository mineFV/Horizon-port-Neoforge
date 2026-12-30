package java.io;

import java.util.Objects;

/**
 * The model of java.io.DataInputStream: reads big-endian Java primitives and modified UTF-8
 * strings from an underlying InputStream.
 */
public class DataInputStream extends FilterInputStream implements DataInput {
    private final byte[] scratch = new byte[8];

    public DataInputStream(InputStream in) {
        super(in);
    }

    @Override
    public final int read(byte[] b) throws IOException {
        return in.read(b, 0, b.length);
    }

    @Override
    public final int read(byte[] b, int off, int len) throws IOException {
        return in.read(b, off, len);
    }

    @Override
    public final void readFully(byte[] b) throws IOException {
        readFully(b, 0, b.length);
    }

    @Override
    public final void readFully(byte[] b, int off, int len) throws IOException {
        Objects.checkFromIndexSize(off, len, b.length);
        int done = 0;
        while (done < len) {
            int got = in.read(b, off + done, len - done);
            if (got < 0) throw new EOFException();
            done += got;
        }
    }

    @Override
    public final int skipBytes(int n) throws IOException {
        int total = 0;
        int cur;
        while (total < n && (cur = (int) in.skip(n - total)) > 0) {
            total += cur;
        }
        return total;
    }

    @Override
    public final boolean readBoolean() throws IOException {
        int v = in.read();
        if (v < 0) throw new EOFException();
        return v != 0;
    }

    @Override
    public final byte readByte() throws IOException {
        int v = in.read();
        if (v < 0) throw new EOFException();
        return (byte) v;
    }

    @Override
    public final int readUnsignedByte() throws IOException {
        int v = in.read();
        if (v < 0) throw new EOFException();
        return v;
    }

    @Override
    public final short readShort() throws IOException {
        readFully(scratch, 0, 2);
        return (short) (((scratch[0] & 0xFF) << 8) | (scratch[1] & 0xFF));
    }

    @Override
    public final int readUnsignedShort() throws IOException {
        readFully(scratch, 0, 2);
        return ((scratch[0] & 0xFF) << 8) | (scratch[1] & 0xFF);
    }

    @Override
    public final char readChar() throws IOException {
        readFully(scratch, 0, 2);
        return (char) (((scratch[0] & 0xFF) << 8) | (scratch[1] & 0xFF));
    }

    @Override
    public final int readInt() throws IOException {
        readFully(scratch, 0, 4);
        return ((scratch[0] & 0xFF) << 24)
                | ((scratch[1] & 0xFF) << 16)
                | ((scratch[2] & 0xFF) << 8)
                | (scratch[3] & 0xFF);
    }

    @Override
    public final long readLong() throws IOException {
        readFully(scratch, 0, 8);
        return ((long) (scratch[0] & 0xFF) << 56)
                | ((long) (scratch[1] & 0xFF) << 48)
                | ((long) (scratch[2] & 0xFF) << 40)
                | ((long) (scratch[3] & 0xFF) << 32)
                | ((long) (scratch[4] & 0xFF) << 24)
                | ((long) (scratch[5] & 0xFF) << 16)
                | ((long) (scratch[6] & 0xFF) << 8)
                | (long) (scratch[7] & 0xFF);
    }

    @Override
    public final float readFloat() throws IOException {
        return Float.intBitsToFloat(readInt());
    }

    @Override
    public final double readDouble() throws IOException {
        return Double.longBitsToDouble(readLong());
    }

    @Override
    @Deprecated
    public final String readLine() throws IOException {
        int c = in.read();
        if (c == -1) return null;
        StringBuilder sb = new StringBuilder();
        while (c != -1 && c != '\n') {
            if (c == '\r') {
                int next = in.read();
                if (next != '\n' && next != -1) {
                    if (!(in instanceof PushbackInputStream)) in = new PushbackInputStream(in);
                    ((PushbackInputStream) in).unread(next);
                }
                break;
            }
            sb.append((char) c);
            c = in.read();
        }
        return sb.toString();
    }

    @Override
    public final String readUTF() throws IOException {
        return readUTF(this);
    }

    public static String readUTF(DataInput in) throws IOException {
        int byteLen = in.readUnsignedShort();
        byte[] raw = new byte[byteLen];
        in.readFully(raw, 0, byteLen);
        char[] chars = new char[byteLen];
        int outPos = 0;
        int i = 0;
        while (i < byteLen) {
            int b1 = raw[i] & 0xFF;
            int tag = b1 >>> 4;
            if (tag <= 7) {
                chars[outPos++] = (char) b1;
                i++;
            } else if (tag == 12 || tag == 13) {
                if (i + 1 >= byteLen) throw new UTFDataFormatException("malformed input: partial character at end");
                int b2 = raw[i + 1] & 0xFF;
                if ((b2 & 0xC0) != 0x80) throw new UTFDataFormatException("malformed input around byte " + (i + 2));
                chars[outPos++] = (char) (((b1 & 0x1F) << 6) | (b2 & 0x3F));
                i += 2;
            } else if (tag == 14) {
                if (i + 2 >= byteLen) throw new UTFDataFormatException("malformed input: partial character at end");
                int b2 = raw[i + 1] & 0xFF;
                int b3 = raw[i + 2] & 0xFF;
                if ((b2 & 0xC0) != 0x80 || (b3 & 0xC0) != 0x80) {
                    throw new UTFDataFormatException("malformed input around byte " + (i + 2));
                }
                chars[outPos++] = (char) (((b1 & 0x0F) << 12) | ((b2 & 0x3F) << 6) | (b3 & 0x3F));
                i += 3;
            } else {
                throw new UTFDataFormatException("malformed input around byte " + (i + 1));
            }
        }
        return new String(chars, 0, outPos);
    }
}
