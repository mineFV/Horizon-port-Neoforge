package java.io;

import java.util.Objects;

/**
 * The model of java.io.PushbackInputStream: wraps an InputStream with a fixed-capacity pushback
 * buffer so unread bytes are returned before further underlying reads.
 */
public class PushbackInputStream extends FilterInputStream {
    protected byte[] buf;
    protected int pos;

    public PushbackInputStream(InputStream in, int size) {
        super(in);
        if (size <= 0) throw new IllegalArgumentException("size <= 0");
        this.buf = new byte[size];
        this.pos = size;
    }

    public PushbackInputStream(InputStream in) {
        this(in, 1);
    }

    private void checkOpen() throws IOException {
        if (in == null) throw new IOException("Stream closed");
    }

    @Override
    public int read() throws IOException {
        checkOpen();
        if (pos < buf.length) return buf[pos++] & 0xFF;
        return super.read();
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        checkOpen();
        Objects.checkFromIndexSize(off, len, b.length);
        if (len == 0) return 0;
        int pushed = buf.length - pos;
        if (pushed > 0) {
            int take = Math.min(pushed, len);
            System.arraycopy(buf, pos, b, off, take);
            pos += take;
            off += take;
            len -= take;
            if (len == 0) return take;
            int more = super.read(b, off, len);
            return more == -1 ? take : take + more;
        }
        return super.read(b, off, len);
    }

    public void unread(int b) throws IOException {
        checkOpen();
        if (pos == 0) throw new IOException("Push back buffer is full");
        buf[--pos] = (byte) b;
    }

    public void unread(byte[] b, int off, int len) throws IOException {
        checkOpen();
        Objects.checkFromIndexSize(off, len, b.length);
        if (len > pos) throw new IOException("Push back buffer is full");
        pos -= len;
        System.arraycopy(b, off, buf, pos, len);
    }

    public void unread(byte[] b) throws IOException {
        unread(b, 0, b.length);
    }

    @Override
    public int available() throws IOException {
        checkOpen();
        int pushed = buf.length - pos;
        int below = super.available();
        return pushed > Integer.MAX_VALUE - below ? Integer.MAX_VALUE : pushed + below;
    }

    @Override
    public long skip(long n) throws IOException {
        checkOpen();
        if (n <= 0L) return 0L;
        long skipped = buf.length - pos;
        if (skipped > 0L) {
            if (n < skipped) skipped = n;
            pos += (int) skipped;
            n -= skipped;
        }
        if (n > 0L) skipped += super.skip(n);
        return skipped;
    }

    @Override
    public boolean markSupported() {
        return false;
    }

    @Override
    public synchronized void mark(int readlimit) {}

    @Override
    public synchronized void reset() throws IOException {
        throw new IOException("mark/reset not supported");
    }

    @Override
    public synchronized void close() throws IOException {
        if (in == null) return;
        in.close();
        in = null;
        buf = null;
    }
}
