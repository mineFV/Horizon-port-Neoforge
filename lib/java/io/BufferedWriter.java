package java.io;

import java.util.Objects;

/** The model of java.io.BufferedWriter: buffers characters written to an underlying Writer. */
public class BufferedWriter extends Writer {
    private static final int INITIAL_CAP = 8192;

    private Writer sink;
    private char[] buf;
    private int count;

    public BufferedWriter(Writer out) {
        this(out, INITIAL_CAP);
    }

    public BufferedWriter(Writer out, int sz) {
        super(out);
        if (sz <= 0) throw new IllegalArgumentException("Buffer size <= 0");
        this.sink = out;
        this.buf = new char[sz];
    }

    private void checkOpen() throws IOException {
        if (sink == null) throw new IOException("Stream closed");
    }

    private void drainBuffer() throws IOException {
        synchronized (lock) {
            checkOpen();
            if (count > 0) {
                sink.write(buf, 0, count);
                count = 0;
            }
        }
    }

    @Override
    public void write(int c) throws IOException {
        synchronized (lock) {
            checkOpen();
            if (count >= buf.length) drainBuffer();
            buf[count++] = (char) c;
        }
    }

    @Override
    public void write(char[] cbuf, int off, int len) throws IOException {
        synchronized (lock) {
            checkOpen();
            Objects.checkFromIndexSize(off, len, cbuf.length);
            if (len == 0) return;
            if (len >= buf.length) {
                drainBuffer();
                sink.write(cbuf, off, len);
                return;
            }
            int cur = off;
            int end = off + len;
            while (cur < end) {
                int take = Math.min(buf.length - count, end - cur);
                System.arraycopy(cbuf, cur, buf, count, take);
                cur += take;
                count += take;
                if (count >= buf.length) drainBuffer();
            }
        }
    }

    @Override
    public void write(String s, int off, int len) throws IOException {
        synchronized (lock) {
            checkOpen();
            Objects.checkFromIndexSize(off, len, s.length());
            int cur = off;
            int end = off + len;
            while (cur < end) {
                int take = Math.min(buf.length - count, end - cur);
                s.getChars(cur, cur + take, buf, count);
                cur += take;
                count += take;
                if (count >= buf.length) drainBuffer();
            }
        }
    }

    public void newLine() throws IOException {
        write("\n");
    }

    @Override
    public void flush() throws IOException {
        synchronized (lock) {
            drainBuffer();
            sink.flush();
        }
    }

    @Override
    public void close() throws IOException {
        synchronized (lock) {
            if (sink == null) return;
            try (Writer w = sink) {
                drainBuffer();
            } finally {
                sink = null;
                buf = null;
            }
        }
    }
}
