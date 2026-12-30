package java.io;

import java.util.Arrays;
import java.util.Objects;

/** The model of java.io.InputStream: bytes read one after another, by its specification. */
public abstract class InputStream implements Closeable {
    public InputStream() {}

    public static InputStream nullInputStream() {
        return new InputStream() {
            private volatile boolean closed;

            private void verifyOpen() throws IOException {
                if (closed) throw new IOException("Stream closed");
            }

            @Override
            public int available() throws IOException {
                verifyOpen();
                return 0;
            }

            @Override
            public int read() throws IOException {
                verifyOpen();
                return -1;
            }

            @Override
            public int read(byte[] b, int off, int len) throws IOException {
                Objects.checkFromIndexSize(off, len, b.length);
                if (len == 0) return 0;
                verifyOpen();
                return -1;
            }

            @Override
            public byte[] readAllBytes() throws IOException {
                verifyOpen();
                return new byte[0];
            }

            @Override
            public int readNBytes(byte[] b, int off, int len) throws IOException {
                Objects.checkFromIndexSize(off, len, b.length);
                verifyOpen();
                return 0;
            }

            @Override
            public byte[] readNBytes(int len) throws IOException {
                if (len < 0) throw new IllegalArgumentException("len < 0");
                verifyOpen();
                return new byte[0];
            }

            @Override
            public long skip(long n) throws IOException {
                verifyOpen();
                return 0L;
            }

            @Override
            public void skipNBytes(long n) throws IOException {
                verifyOpen();
                if (n > 0L) throw new EOFException();
            }

            @Override
            public long transferTo(OutputStream out) throws IOException {
                Objects.requireNonNull(out);
                verifyOpen();
                return 0L;
            }

            @Override
            public void close() {
                closed = true;
            }
        };
    }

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
            if (size == all.length) {
                int nextCap = all.length >= (Integer.MAX_VALUE >> 1) ? Integer.MAX_VALUE - 8 : all.length * 2;
                all = Arrays.copyOf(all, Math.min(len, Math.max(nextCap, size + 1)));
            }
            int n = read(all, size, Math.min(all.length, len) - size);
            if (n < 0) break;
            size += n;
        }
        return size == all.length ? all : Arrays.copyOf(all, size);
    }

    public int readNBytes(byte[] b, int off, int len) throws IOException {
        Objects.checkFromIndexSize(off, len, b.length);
        int total = 0;
        while (total < len) {
            int n = read(b, off + total, len - total);
            if (n < 0) break;
            total += n;
        }
        return total;
    }

    public long skip(long n) throws IOException {
        if (n <= 0L) return 0L;
        long left = n;
        byte[] scratch = new byte[(int) Math.min(2048L, left)];
        while (left > 0L) {
            int got = read(scratch, 0, (int) Math.min(scratch.length, left));
            if (got < 0) break;
            left -= got;
        }
        return n - left;
    }

    public void skipNBytes(long n) throws IOException {
        while (n > 0L) {
            long skipped = skip(n);
            if (skipped > 0L && skipped <= n) {
                n -= skipped;
            } else if (skipped == 0L) {
                if (read() == -1) throw new EOFException();
                n--;
            } else {
                throw new IOException("Unable to skip exactly");
            }
        }
    }

    public int available() throws IOException {
        return 0;
    }

    @Override
    public void close() throws IOException {}

    public void mark(int readlimit) {}

    public void reset() throws IOException {
        throw new IOException("mark/reset not supported");
    }

    public boolean markSupported() {
        return false;
    }

    public long transferTo(OutputStream out) throws IOException {
        Objects.requireNonNull(out);
        long moved = 0L;
        byte[] buf = new byte[8192];
        int n;
        while ((n = read(buf, 0, buf.length)) >= 0) {
            out.write(buf, 0, n);
            moved += n;
        }
        return moved;
    }
}
