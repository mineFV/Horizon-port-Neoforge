package java.util.zip;

import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Objects;

/**
 * The model of java.util.zip.DeflaterOutputStream: compresses bytes written to an OutputStream
 * using a Deflater.
 */
public class DeflaterOutputStream extends FilterOutputStream {
    protected Deflater def;
    protected byte[] buf;

    private boolean closed;
    private final boolean syncFlush;
    private final boolean ownsDeflater;

    public DeflaterOutputStream(OutputStream out, Deflater def, int size, boolean syncFlush) {
        super(out);
        if (out == null || def == null) throw new NullPointerException();
        if (size <= 0) throw new IllegalArgumentException("buffer size <= 0");
        this.def = def;
        this.buf = new byte[size];
        this.syncFlush = syncFlush;
        this.ownsDeflater = false;
    }

    public DeflaterOutputStream(OutputStream out, Deflater def, int size) {
        this(out, def, size, false);
    }

    public DeflaterOutputStream(OutputStream out, Deflater def, boolean syncFlush) {
        this(out, def, 512, syncFlush);
    }

    public DeflaterOutputStream(OutputStream out, Deflater def) {
        this(out, def, 512, false);
    }

    public DeflaterOutputStream(OutputStream out, boolean syncFlush) {
        super(out);
        if (out == null) throw new NullPointerException();
        this.def = new Deflater();
        this.buf = new byte[512];
        this.syncFlush = syncFlush;
        this.ownsDeflater = true;
    }

    public DeflaterOutputStream(OutputStream out) {
        this(out, false);
    }

    @Override
    public void write(int b) throws IOException {
        write(new byte[]{(byte) b}, 0, 1);
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        if (def.finished()) throw new IOException("write beyond end of stream");
        Objects.checkFromIndexSize(off, len, b.length);
        if (len == 0) return;
        if (!def.finished()) {
            def.setInput(b, off, len);
            while (!def.needsInput()) deflate();
        }
    }

    public void finish() throws IOException {
        if (!def.finished()) {
            def.finish();
            while (!def.finished()) deflate();
        }
    }

    @Override
    public void close() throws IOException {
        if (!closed) {
            finish();
            if (ownsDeflater) def.end();
            out.close();
            closed = true;
        }
    }

    protected void deflate() throws IOException {
        int n = def.deflate(buf, 0, buf.length);
        if (n > 0) out.write(buf, 0, n);
    }

    @Override
    public void flush() throws IOException {
        if (syncFlush && !def.finished()) {
            int n;
            while ((n = def.deflate(buf, 0, buf.length, Deflater.SYNC_FLUSH)) > 0) {
                out.write(buf, 0, n);
                if (n < buf.length) break;
            }
        }
        out.flush();
    }
}
