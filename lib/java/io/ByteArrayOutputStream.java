package java.io;

import java.nio.charset.Charset;
import java.nio.charset.IllegalCharsetNameException;
import java.nio.charset.StandardCharsets;
import java.nio.charset.UnsupportedCharsetException;
import java.util.Arrays;
import java.util.Objects;

/** The model of java.io.ByteArrayOutputStream: growable in-memory byte sink. */
public class ByteArrayOutputStream extends OutputStream {
    protected byte[] buf;
    protected int count;

    public ByteArrayOutputStream() {
        this(32);
    }

    public ByteArrayOutputStream(int size) {
        if (size < 0) throw new IllegalArgumentException("Negative initial size: ".concat(Integer.toString(size)));
        this.buf = new byte[size];
    }

    private void reserve(int needed) {
        if (needed <= buf.length) return;
        int doubled = buf.length << 1;
        int next = Math.max(needed, doubled < 0 ? Integer.MAX_VALUE - 8 : doubled);
        buf = Arrays.copyOf(buf, next);
    }

    @Override
    public synchronized void write(int b) {
        reserve(count + 1);
        buf[count++] = (byte) b;
    }

    @Override
    public synchronized void write(byte[] b, int off, int len) {
        Objects.checkFromIndexSize(off, len, b.length);
        reserve(count + len);
        System.arraycopy(b, off, buf, count, len);
        count += len;
    }

    public void writeBytes(byte[] b) {
        write(b, 0, b.length);
    }

    public synchronized void writeTo(OutputStream out) throws IOException {
        out.write(buf, 0, count);
    }

    public synchronized void reset() {
        count = 0;
    }

    public synchronized byte[] toByteArray() {
        return Arrays.copyOf(buf, count);
    }

    public synchronized int size() {
        return count;
    }

    @Override
    public synchronized String toString() {
        return new String(buf, 0, count, StandardCharsets.UTF_8);
    }

    public synchronized String toString(String charsetName) throws UnsupportedEncodingException {
        Objects.requireNonNull(charsetName);
        try {
            return new String(buf, 0, count, Charset.forName(charsetName));
        } catch (IllegalCharsetNameException | UnsupportedCharsetException e) {
            throw new UnsupportedEncodingException(charsetName);
        }
    }

    public synchronized String toString(Charset charset) {
        return new String(buf, 0, count, charset);
    }

    @Deprecated
    public synchronized String toString(int hibyte) {
        char[] chars = new char[count];
        int hi = (hibyte & 0xFF) << 8;
        for (int i = 0; i < count; i++) chars[i] = (char) (hi | (buf[i] & 0xFF));
        return new String(chars);
    }

    @Override
    public void close() throws IOException {}
}
