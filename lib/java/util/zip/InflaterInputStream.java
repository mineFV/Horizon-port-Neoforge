package java.util.zip;

import java.io.EOFException;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

/**
 * The model of java.util.zip.InflaterInputStream: decompresses bytes from an underlying
 * InputStream using an Inflater.
 */
public class InflaterInputStream extends FilterInputStream {
    protected Inflater inf;
    protected byte[] buf;
    protected int len;

    private boolean closed;
    private boolean reachEOF;
    private final boolean ownsInflater;
    private final byte[] singleByte = new byte[1];

    public InflaterInputStream(InputStream in, Inflater inf, int size) {
        super(in);
        if (in == null || inf == null) throw new NullPointerException();
        if (size <= 0) throw new IllegalArgumentException("buffer size <= 0");
        this.inf = inf;
        this.buf = new byte[size];
        this.ownsInflater = false;
    }

    public InflaterInputStream(InputStream in, Inflater inf) {
        this(in, inf, 512);
    }

    public InflaterInputStream(InputStream in) {
        super(in);
        if (in == null) throw new NullPointerException();
        this.inf = new Inflater();
        this.buf = new byte[512];
        this.ownsInflater = true;
    }

    private void verifyOpen() throws IOException {
        if (closed) throw new IOException("Stream closed");
    }

    @Override
    public int read() throws IOException {
        verifyOpen();
        return read(singleByte, 0, 1) == -1 ? -1 : singleByte[0] & 0xFF;
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        verifyOpen();
        Objects.checkFromIndexSize(off, len, b.length);
        if (len == 0) return 0;
        try {
            int n;
            while ((n = inf.inflate(b, off, len)) == 0) {
                if (inf.finished() || inf.needsDictionary()) {
                    reachEOF = true;
                    return -1;
                }
                if (inf.needsInput()) fill();
            }
            return n;
        } catch (DataFormatException e) {
            String msg = e.getMessage();
            throw new ZipException(msg != null ? msg : "Invalid ZLIB data format");
        }
    }

    @Override
    public int available() throws IOException {
        verifyOpen();
        return reachEOF ? 0 : 1;
    }

    @Override
    public long skip(long n) throws IOException {
        if (n < 0L) throw new IllegalArgumentException("negative skip length");
        verifyOpen();
        int max = (int) Math.min(n, Integer.MAX_VALUE);
        byte[] discard = new byte[Math.min(max, 512)];
        int total = 0;
        while (total < max) {
            int chunk = Math.min(max - total, discard.length);
            int got = read(discard, 0, chunk);
            if (got == -1) {
                reachEOF = true;
                break;
            }
            total += got;
        }
        return total;
    }

    @Override
    public void close() throws IOException {
        if (!closed) {
            if (ownsInflater) inf.end();
            in.close();
            closed = true;
        }
    }

    protected void fill() throws IOException {
        verifyOpen();
        len = in.read(buf, 0, buf.length);
        if (len == -1) throw new EOFException("Unexpected end of ZLIB input stream");
        inf.setInput(buf, 0, len);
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
}
