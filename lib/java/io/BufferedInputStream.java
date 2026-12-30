package java.io;

import java.util.Arrays;
import java.util.Objects;

/**
 * The model of java.io.BufferedInputStream: buffers reads from an underlying InputStream with
 * expandable mark/reset retention up to marklimit.
 */
public class BufferedInputStream extends FilterInputStream {
    private static final int INITIAL_SIZE = 8192;

    protected volatile byte[] buf;
    protected int count;
    protected int pos;
    protected int markpos = -1;
    protected int marklimit;

    public BufferedInputStream(InputStream in) {
        this(in, INITIAL_SIZE);
    }

    public BufferedInputStream(InputStream in, int size) {
        super(in);
        if (size <= 0) throw new IllegalArgumentException("Buffer size <= 0");
        this.buf = new byte[size];
    }

    private InputStream activeIn() throws IOException {
        InputStream stream = in;
        if (stream == null) throw new IOException("Stream closed");
        return stream;
    }

    private byte[] activeBuf() throws IOException {
        byte[] data = buf;
        if (data == null) throw new IOException("Stream closed");
        return data;
    }

    private void replenish() throws IOException {
        byte[] data = activeBuf();
        if (markpos < 0) {
            pos = 0;
        } else if (pos >= data.length) {
            if (markpos > 0) {
                int keep = pos - markpos;
                System.arraycopy(data, markpos, data, 0, keep);
                pos = keep;
                markpos = 0;
            } else if (data.length >= marklimit) {
                markpos = -1;
                pos = 0;
            } else {
                int target = Math.min(marklimit, data.length > (Integer.MAX_VALUE >> 1) ? Integer.MAX_VALUE - 8 : data.length * 2);
                data = Arrays.copyOf(data, Math.max(target, pos + 1));
                buf = data;
            }
        }
        count = pos;
        int got = activeIn().read(data, pos, data.length - pos);
        if (got > 0) count = pos + got;
    }

    @Override
    public synchronized int read() throws IOException {
        if (pos >= count) {
            replenish();
            if (pos >= count) return -1;
        }
        return activeBuf()[pos++] & 0xFF;
    }

    private int readOnce(byte[] dst, int off, int len) throws IOException {
        int buffered = count - pos;
        if (buffered <= 0) {
            if (len >= activeBuf().length && markpos < 0) {
                return activeIn().read(dst, off, len);
            }
            replenish();
            buffered = count - pos;
            if (buffered <= 0) return -1;
        }
        int take = Math.min(buffered, len);
        System.arraycopy(activeBuf(), pos, dst, off, take);
        pos += take;
        return take;
    }

    @Override
    public synchronized int read(byte[] b, int off, int len) throws IOException {
        activeBuf();
        Objects.checkFromIndexSize(off, len, b.length);
        if (len == 0) return 0;
        int total = 0;
        while (true) {
            int got = readOnce(b, off + total, len - total);
            if (got <= 0) return total == 0 ? got : total;
            total += got;
            if (total >= len) return total;
            InputStream stream = in;
            if (stream != null && stream.available() <= 0) return total;
        }
    }

    @Override
    public synchronized long skip(long n) throws IOException {
        activeBuf();
        if (n <= 0L) return 0L;
        long buffered = count - pos;
        if (buffered <= 0L) {
            if (markpos < 0) return activeIn().skip(n);
            replenish();
            buffered = count - pos;
            if (buffered <= 0L) return 0L;
        }
        long take = Math.min(buffered, n);
        pos += (int) take;
        return take;
    }

    @Override
    public synchronized int available() throws IOException {
        int buffered = count - pos;
        int below = activeIn().available();
        return buffered > Integer.MAX_VALUE - below ? Integer.MAX_VALUE : buffered + below;
    }

    @Override
    public synchronized void mark(int readlimit) {
        marklimit = readlimit;
        markpos = pos;
    }

    @Override
    public synchronized void reset() throws IOException {
        activeBuf();
        if (markpos < 0) throw new IOException("Resetting to invalid mark");
        pos = markpos;
    }

    @Override
    public boolean markSupported() {
        return true;
    }

    @Override
    public void close() throws IOException {
        byte[] data = buf;
        InputStream stream = in;
        buf = null;
        in = null;
        if (stream != null) stream.close();
        if (data == null) return;
    }
}
