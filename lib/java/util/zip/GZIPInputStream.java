package java.util.zip;

import java.io.ByteArrayInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.SequenceInputStream;

/**
 * The model of java.util.zip.GZIPInputStream (RFC 1952): validates GZIP headers, inflates members,
 * checks CRC32 and ISIZE trailers, and transparently continues across concatenated GZIP members.
 */
public class GZIPInputStream extends InflaterInputStream {
    public static final int GZIP_MAGIC = 0x8b1f;

    private static final int FHCRC = 2;
    private static final int FEXTRA = 4;
    private static final int FNAME = 8;
    private static final int FCOMMENT = 16;

    protected CRC32 crc = new CRC32();
    protected boolean eos;
    private boolean closed;

    public GZIPInputStream(InputStream in, int size) throws IOException {
        super(in, new Inflater(true), size);
        parseHeader(in);
    }

    public GZIPInputStream(InputStream in) throws IOException {
        this(in, 512);
    }

    private void verifyOpen() throws IOException {
        if (closed) throw new IOException("Stream closed");
    }

    @Override
    public int read(byte[] buf, int off, int len) throws IOException {
        verifyOpen();
        if (eos) return -1;
        int n = super.read(buf, off, len);
        if (n == -1) {
            if (verifyTrailer()) {
                eos = true;
            } else {
                return read(buf, off, len);
            }
        } else {
            crc.update(buf, off, n);
        }
        return n;
    }

    @Override
    public void close() throws IOException {
        if (!closed) {
            super.close();
            inf.end();
            eos = true;
            closed = true;
        }
    }

    private static int readU8(InputStream s, CRC32 hc) throws IOException {
        int b = s.read();
        if (b == -1) throw new EOFException();
        if (hc != null) hc.update(b);
        return b;
    }

    private static int readU16(InputStream s, CRC32 hc) throws IOException {
        int lo = readU8(s, hc);
        int hi = readU8(s, hc);
        return (hi << 8) | lo;
    }

    private static long readU32(InputStream s) throws IOException {
        long lo = readU16(s, null);
        long hi = readU16(s, null);
        return (hi << 16) | lo;
    }

    private int parseHeader(InputStream src) throws IOException {
        CRC32 hc = new CRC32();
        if (readU16(src, hc) != GZIP_MAGIC) {
            throw new ZipException("Not in GZIP format");
        }
        if (readU8(src, hc) != 8) {
            throw new ZipException("Unsupported compression method");
        }
        int flg = readU8(src, hc);
        // Skip MTIME(4), XFL(1), OS(1)
        for (int i = 0; i < 6; i++) readU8(src, hc);
        int count = 10;
        if ((flg & FEXTRA) != 0) {
            int xlen = readU16(src, hc);
            for (int i = 0; i < xlen; i++) readU8(src, hc);
            count += 2 + xlen;
        }
        if ((flg & FNAME) != 0) {
            do {
                count++;
            } while (readU8(src, hc) != 0);
        }
        if ((flg & FCOMMENT) != 0) {
            do {
                count++;
            } while (readU8(src, hc) != 0);
        }
        if ((flg & FHCRC) != 0) {
            int expected = (int) hc.getValue() & 0xFFFF;
            if (readU16(src, null) != expected) {
                throw new ZipException("Corrupt GZIP header");
            }
            count += 2;
        }
        crc.reset();
        return count;
    }

    /** Verifies the 8-byte trailer and checks if another concatenated GZIP member follows. */
    private boolean verifyTrailer() throws IOException {
        InputStream tail = in;
        int rem = inf.getRemaining();
        if (rem > 0) {
            tail = new SequenceInputStream(new ByteArrayInputStream(buf, len - rem, rem), tail);
        }
        long expectedCrc = readU32(tail);
        long expectedSize = readU32(tail);
        if (expectedCrc != crc.getValue() || expectedSize != (inf.getBytesWritten() & 0xFFFFFFFFL)) {
            throw new ZipException("Corrupt GZIP trailer");
        }
        // Check for concatenated member
        if (rem > 8 || in.available() > 0) {
            int hdrBytes;
            try {
                hdrBytes = parseHeader(tail);
            } catch (IOException notAnother) {
                return true;
            }
            inf.reset();
            int leftover = rem - 8 - hdrBytes;
            if (leftover > 0) {
                inf.setInput(buf, len - leftover, leftover);
            }
            return false;
        }
        return true;
    }
}
