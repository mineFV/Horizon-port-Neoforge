package java.io;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * The model of java.io.BufferedReader: buffers characters from an underlying Reader, supporting
 * line reading (LF, CR, CRLF), streaming lines(), and expandable mark/reset.
 */
public class BufferedReader extends Reader {
    private static final int INITIAL_CAP = 8192;

    private Reader source;
    private char[] buf;
    private int limit;
    private int pos;
    private int markPos = -1;
    private int markCap;
    private boolean pendingLf;
    private boolean markedPendingLf;

    public BufferedReader(Reader in, int sz) {
        super(in);
        if (sz <= 0) throw new IllegalArgumentException("Buffer size <= 0");
        this.source = in;
        this.buf = new char[sz];
    }

    public BufferedReader(Reader in) {
        this(in, INITIAL_CAP);
    }

    private void checkOpen() throws IOException {
        if (source == null) throw new IOException("Stream closed");
    }

    private void reload() throws IOException {
        int dst;
        if (markPos < 0) {
            dst = 0;
        } else {
            int span = pos - markPos;
            if (span >= markCap) {
                markPos = -1;
                markCap = 0;
                dst = 0;
            } else {
                if (markCap <= buf.length) {
                    System.arraycopy(buf, markPos, buf, 0, span);
                    markPos = 0;
                    dst = span;
                } else {
                    char[] bigger = new char[markCap];
                    System.arraycopy(buf, markPos, bigger, 0, span);
                    buf = bigger;
                    markPos = 0;
                    dst = span;
                }
                pos = dst;
                limit = dst;
            }
        }
        int got;
        do {
            got = source.read(buf, dst, buf.length - dst);
        } while (got == 0);
        if (got > 0) {
            limit = dst + got;
            pos = dst;
        }
    }

    @Override
    public int read() throws IOException {
        synchronized (lock) {
            checkOpen();
            while (true) {
                if (pos >= limit) {
                    reload();
                    if (pos >= limit) return -1;
                }
                if (pendingLf) {
                    pendingLf = false;
                    if (buf[pos] == '\n') {
                        pos++;
                        continue;
                    }
                }
                return buf[pos++];
            }
        }
    }

    private int readSegment(char[] dst, int off, int len) throws IOException {
        if (pos >= limit) {
            if (len >= buf.length && markPos < 0 && !pendingLf) {
                return source.read(dst, off, len);
            }
            reload();
        }
        if (pos >= limit) return -1;
        if (pendingLf) {
            pendingLf = false;
            if (buf[pos] == '\n') {
                pos++;
                if (pos >= limit) reload();
                if (pos >= limit) return -1;
            }
        }
        int take = Math.min(len, limit - pos);
        System.arraycopy(buf, pos, dst, off, take);
        pos += take;
        return take;
    }

    @Override
    public int read(char[] cbuf, int off, int len) throws IOException {
        synchronized (lock) {
            checkOpen();
            Objects.checkFromIndexSize(off, len, cbuf.length);
            if (len == 0) return 0;
            int total = readSegment(cbuf, off, len);
            if (total <= 0) return total;
            while (total < len && source.ready()) {
                int more = readSegment(cbuf, off + total, len - total);
                if (more <= 0) break;
                total += more;
            }
            return total;
        }
    }

    /** Reads one line, optionally ignoring a trailing LF carried over from a prior CR. */
    String readNextLine(boolean omitInitialLf, boolean[] sawTerminator) throws IOException {
        StringBuilder acc = null;
        synchronized (lock) {
            checkOpen();
            boolean skipLf = omitInitialLf || pendingLf;
            while (true) {
                if (pos >= limit) reload();
                if (pos >= limit) {
                    if (acc != null && acc.length() > 0) return acc.toString();
                    return null;
                }
                if (skipLf && buf[pos] == '\n') pos++;
                pendingLf = false;
                skipLf = false;

                int start = pos;
                boolean eol = false;
                char stopChar = 0;
                while (pos < limit) {
                    char c = buf[pos];
                    if (c == '\n' || c == '\r') {
                        eol = true;
                        stopChar = c;
                        break;
                    }
                    pos++;
                }
                if (eol) {
                    String line;
                    if (acc == null) {
                        line = new String(buf, start, pos - start);
                    } else {
                        acc.append(buf, start, pos - start);
                        line = acc.toString();
                    }
                    pos++;
                    if (stopChar == '\r') pendingLf = true;
                    if (sawTerminator != null) sawTerminator[0] = true;
                    return line;
                }
                if (acc == null) acc = new StringBuilder(80);
                acc.append(buf, start, pos - start);
            }
        }
    }

    public String readLine() throws IOException {
        return readNextLine(false, null);
    }

    @Override
    public long skip(long n) throws IOException {
        if (n < 0L) throw new IllegalArgumentException("skip value is negative");
        synchronized (lock) {
            checkOpen();
            long left = n;
            while (left > 0L) {
                if (pos >= limit) reload();
                if (pos >= limit) break;
                if (pendingLf) {
                    pendingLf = false;
                    if (buf[pos] == '\n') {
                        pos++;
                        continue;
                    }
                }
                long avail = limit - pos;
                if (left <= avail) {
                    pos += (int) left;
                    left = 0L;
                    break;
                }
                left -= avail;
                pos = limit;
            }
            return n - left;
        }
    }

    @Override
    public boolean ready() throws IOException {
        synchronized (lock) {
            checkOpen();
            if (pendingLf) {
                if (pos >= limit && source.ready()) reload();
                if (pos < limit) {
                    if (buf[pos] == '\n') pos++;
                    pendingLf = false;
                }
            }
            return pos < limit || source.ready();
        }
    }

    @Override
    public boolean markSupported() {
        return true;
    }

    @Override
    public void mark(int readAheadLimit) throws IOException {
        if (readAheadLimit < 0) throw new IllegalArgumentException("Read-ahead limit < 0");
        synchronized (lock) {
            checkOpen();
            markCap = readAheadLimit;
            markPos = pos;
            markedPendingLf = pendingLf;
        }
    }

    @Override
    public void reset() throws IOException {
        synchronized (lock) {
            checkOpen();
            if (markPos < 0) {
                throw new IOException(markPos == -2 ? "Mark invalid" : "Stream not marked");
            }
            pos = markPos;
            pendingLf = markedPendingLf;
        }
    }

    @Override
    public void close() throws IOException {
        synchronized (lock) {
            if (source == null) return;
            try {
                source.close();
            } finally {
                source = null;
                buf = null;
            }
        }
    }

    public Stream<String> lines() {
        Iterator<String> iter = new Iterator<>() {
            private String queued;

            @Override
            public boolean hasNext() {
                if (queued != null) return true;
                try {
                    queued = readLine();
                    return queued != null;
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }

            @Override
            public String next() {
                if (queued != null || hasNext()) {
                    String line = queued;
                    queued = null;
                    return line;
                }
                throw new NoSuchElementException();
            }
        };
        return StreamSupport.stream(
                Spliterators.spliteratorUnknownSize(iter, Spliterator.ORDERED | Spliterator.NONNULL),
                false);
    }
}
