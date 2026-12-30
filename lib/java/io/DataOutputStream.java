package java.io;

/**
 * The model of java.io.DataOutputStream: writes big-endian Java primitives and modified UTF-8
 * strings to an underlying OutputStream while counting bytes written.
 */
public class DataOutputStream extends FilterOutputStream implements DataOutput {
    protected int written;
    private final byte[] scratch = new byte[8];

    public DataOutputStream(OutputStream out) {
        super(out);
    }

    private void addWritten(int delta) {
        int next = written + delta;
        written = next < 0 ? Integer.MAX_VALUE : next;
    }

    @Override
    public synchronized void write(int b) throws IOException {
        out.write(b);
        addWritten(1);
    }

    @Override
    public synchronized void write(byte[] b, int off, int len) throws IOException {
        out.write(b, off, len);
        addWritten(len);
    }

    @Override
    public void flush() throws IOException {
        out.flush();
    }

    @Override
    public final void writeBoolean(boolean v) throws IOException {
        out.write(v ? 1 : 0);
        addWritten(1);
    }

    @Override
    public final void writeByte(int v) throws IOException {
        out.write(v);
        addWritten(1);
    }

    @Override
    public final void writeShort(int v) throws IOException {
        scratch[0] = (byte) (v >>> 8);
        scratch[1] = (byte) v;
        out.write(scratch, 0, 2);
        addWritten(2);
    }

    @Override
    public final void writeChar(int v) throws IOException {
        scratch[0] = (byte) (v >>> 8);
        scratch[1] = (byte) v;
        out.write(scratch, 0, 2);
        addWritten(2);
    }

    @Override
    public final void writeInt(int v) throws IOException {
        scratch[0] = (byte) (v >>> 24);
        scratch[1] = (byte) (v >>> 16);
        scratch[2] = (byte) (v >>> 8);
        scratch[3] = (byte) v;
        out.write(scratch, 0, 4);
        addWritten(4);
    }

    @Override
    public final void writeLong(long v) throws IOException {
        scratch[0] = (byte) (v >>> 56);
        scratch[1] = (byte) (v >>> 48);
        scratch[2] = (byte) (v >>> 40);
        scratch[3] = (byte) (v >>> 32);
        scratch[4] = (byte) (v >>> 24);
        scratch[5] = (byte) (v >>> 16);
        scratch[6] = (byte) (v >>> 8);
        scratch[7] = (byte) v;
        out.write(scratch, 0, 8);
        addWritten(8);
    }

    @Override
    public final void writeFloat(float v) throws IOException {
        writeInt(Float.floatToIntBits(v));
    }

    @Override
    public final void writeDouble(double v) throws IOException {
        writeLong(Double.doubleToLongBits(v));
    }

    @Override
    public final void writeBytes(String s) throws IOException {
        int len = s.length();
        for (int i = 0; i < len; i++) out.write((byte) s.charAt(i));
        addWritten(len);
    }

    @Override
    public final void writeChars(String s) throws IOException {
        int len = s.length();
        for (int i = 0; i < len; i++) {
            int c = s.charAt(i);
            out.write((c >>> 8) & 0xFF);
            out.write(c & 0xFF);
        }
        addWritten(len * 2);
    }

    @Override
    public final void writeUTF(String str) throws IOException {
        int writtenBytes = encodeModifiedUtf(str, this);
        addWritten(writtenBytes);
    }

    private static int encodeModifiedUtf(String str, DataOutputStream dst) throws IOException {
        int chars = str.length();
        int byteLen = 0;
        for (int i = 0; i < chars; i++) {
            char c = str.charAt(i);
            if (c >= 0x0001 && c <= 0x007F) byteLen++;
            else if (c > 0x07FF) byteLen += 3;
            else byteLen += 2;
        }
        if (byteLen > 65535) {
            throw new UTFDataFormatException("encoded string too long: " + byteLen + " bytes");
        }
        byte[] packet = new byte[byteLen + 2];
        int p = 0;
        packet[p++] = (byte) (byteLen >>> 8);
        packet[p++] = (byte) byteLen;
        for (int i = 0; i < chars; i++) {
            char c = str.charAt(i);
            if (c >= 0x0001 && c <= 0x007F) {
                packet[p++] = (byte) c;
            } else if (c > 0x07FF) {
                packet[p++] = (byte) (0xE0 | ((c >>> 12) & 0x0F));
                packet[p++] = (byte) (0x80 | ((c >>> 6) & 0x3F));
                packet[p++] = (byte) (0x80 | (c & 0x3F));
            } else {
                packet[p++] = (byte) (0xC0 | ((c >>> 6) & 0x1F));
                packet[p++] = (byte) (0x80 | (c & 0x3F));
            }
        }
        dst.out.write(packet, 0, p);
        return p;
    }

    public final int size() {
        return written;
    }
}
