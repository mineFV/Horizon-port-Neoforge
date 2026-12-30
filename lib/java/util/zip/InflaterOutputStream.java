package java.util.zip;

import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Objects;

/**
 * The model of java.util.zip.InflaterOutputStream: decompresses bytes written to it and forwards
 * the inflated data to an underlying OutputStream.
 */
public class InflaterOutputStream extends FilterOutputStream {
    protected final Inflater inf;
    protected final byte[] buf;

    private final byte[] singleByte = new byte[1];
    private final boolean ownsInflater;
    private boolean closed;

    public InflaterOutputStream(OutputStream out) {
        super(out);
        if (out == null) throw new NullPointerException("Null output");
        this.inf = new Inflater();
        this.buf = new byte[512];
        this.ownsInflater = true;
    }

    public InflaterOutputStream(OutputStream out, Inflater infl) {
        this(out, infl, 512);
    }

    public InflaterOutputStream(OutputStream out, Inflater infl, int bufLen) {
        super(out);
        if (out == null) throw new NullPointerException("Null output");
        if (infl == null) throw new NullPointerException("Null inflater");
        if (bufLen <= 0) throw new IllegalArgumentException("Buffer size < 1");
        this.inf = infl;
        this.buf = new byte[bufLen];
        this.ownsInflater = false;
    }

    private void verifyOpen() throws IOException {
        if (closed) throw new IOException("Stream closed");
    }

    @Override
    public void close() throws IOException {
        if (!closed) {
            try {
                finish();
            } finally {
                if (ownsInflater) inf.end();
                out.close();
                closed = true;
            }
        }
    }

    @Override
    public void flush() throws IOException {
        verifyOpen();
        if (!inf.finished()) {
            try {
                while (!inf.finished() && !inf.needsInput()) {
                    int n = inf.inflate(buf, 0, buf.length);
                    if (n < 1) break;
                    out.write(buf, 0, n);
                }
                super.flush();
            } catch (DataFormatException ex) {
                String msg = ex.getMessage();
                throw new ZipException(msg != null ? msg : "Invalid ZLIB data format");
            }
        }
    }

    public void finish() throws IOException {
        verifyOpen();
        flush();
    }

    @Override
    public void write(int b) throws IOException {
        singleByte[0] = (byte) b;
        write(singleByte, 0, 1);
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        verifyOpen();
        Objects.checkFromIndexSize(off, len, b.length);
        if (len == 0) return;
        try {
            while (true) {
                if (inf.needsInput()) {
                    if (len < 1) break;
                    int chunk = Math.min(len, 512);
                    inf.setInput(b, off, chunk);
                    off += chunk;
                    len -= chunk;
                }
                int n;
                do {
                    n = inf.inflate(buf, 0, buf.length);
                    if (n > 0) out.write(buf, 0, n);
                } while (n > 0);
                if (inf.finished()) break;
                if (inf.needsDictionary()) throw new ZipException("ZLIB dictionary missing");
            }
        } catch (DataFormatException ex) {
            String msg = ex.getMessage();
            throw new ZipException(msg != null ? msg : "Invalid ZLIB data format");
        }
    }
}
