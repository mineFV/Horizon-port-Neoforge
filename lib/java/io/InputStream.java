package java.io;

import java.util.Arrays;
import java.util.Objects;

/** The model of java.io.InputStream: bytes read one after another, by its specification. */
public abstract class InputStream implements Closeable {
    public InputStream() {}

    public abstract int read() throws IOException;

    public int read(byte[] b) throws IOException {
        return read(b, 0, b.length);
    }

    /** One byte read as read() does, then as many as come without its throwing. */
    public int read(byte[] b, int off, int len) throws IOException {
        Objects.checkFromIndexSize(off, len, b.length);
        if (len == 0) return 0;
        int first = read();
        if (first == -1) return -1;
        b[off] = (byte) first;
        int done = 1;
        try {
            for (; done < len; done++) {
                int next = read();
                if (next == -1) break;
                b[off + done] = (byte) next;
            }
        } catch (IOException e) {
            // Those read so far are given.
        }
        return done;
    }

    public byte[] readAllBytes() throws IOException {
        return readNBytes(Integer.MAX_VALUE);
    }

    public byte[] readNBytes(int len) throws IOException {
        if (len < 0) throw new IllegalArgumentException("len < 0");
        byte[] all = new byte[Math.min(len, 8192)];
        int size = 0;
        while (size < len) {
            if (size == all.length) all = Arrays.copyOf(all, all.length * 2);
            int n = read(all, size, Math.min(all.length, len) - size);
            if (n < 0) break;
            size += n;
        }
        return Arrays.copyOf(all, size);
    }

    public int available() throws IOException {
        return 0;
    }

    @Override
    public void close() throws IOException {}

    public boolean markSupported() {
        return false;
    }
}
