package java.util.zip;

import java.io.IOException;
import java.io.OutputStream;

/** The model of java.util.zip.GZIPOutputStream (RFC 1952). */
public class GZIPOutputStream extends DeflaterOutputStream {
    protected CRC32 crc = new CRC32();

    public GZIPOutputStream(OutputStream out, int size) throws IOException {
        this(out, size, false);
    }

    public GZIPOutputStream(OutputStream out, int size, boolean syncFlush) throws IOException {
        super(out, new Deflater(Deflater.DEFAULT_COMPRESSION, true), size, syncFlush);
        out.write(new byte[]{
                (byte) 0x1F, (byte) 0x8B, Deflater.DEFLATED, 0,
                0, 0, 0, 0,
                0, (byte) 0xFF
        });
        crc.reset();
    }

    public GZIPOutputStream(OutputStream out) throws IOException {
        this(out, 512, false);
    }

    public GZIPOutputStream(OutputStream out, boolean syncFlush) throws IOException {
        this(out, 512, syncFlush);
    }

    @Override
    public synchronized void write(byte[] buf, int off, int len) throws IOException {
        super.write(buf, off, len);
        crc.update(buf, off, len);
    }

    @Override
    public void finish() throws IOException {
        if (!def.finished()) {
            def.finish();
            while (!def.finished()) {
                int n = def.deflate(buf, 0, buf.length);
                if (def.finished() && n <= buf.length - 8) {
                    writeTrailer(buf, n);
                    out.write(buf, 0, n + 8);
                    return;
                }
                if (n > 0) out.write(buf, 0, n);
            }
            byte[] trailer = new byte[8];
            writeTrailer(trailer, 0);
            out.write(trailer);
        }
    }

    @Override
    public void close() throws IOException {
        try {
            super.close();
        } finally {
            def.end();
        }
    }

    private void writeTrailer(byte[] dst, int off) {
        int c = (int) crc.getValue();
        int sz = def.getTotalIn();
        dst[off] = (byte) c;
        dst[off + 1] = (byte) (c >>> 8);
        dst[off + 2] = (byte) (c >>> 16);
        dst[off + 3] = (byte) (c >>> 24);
        dst[off + 4] = (byte) sz;
        dst[off + 5] = (byte) (sz >>> 8);
        dst[off + 6] = (byte) (sz >>> 16);
        dst[off + 7] = (byte) (sz >>> 24);
    }
}
