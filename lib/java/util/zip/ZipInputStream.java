package java.util.zip;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.PushbackInputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * The model of java.util.zip.ZipInputStream: streams entries from a ZIP archive supporting both
 * STORED and DEFLATED methods, data descriptors, and CRC/size validation.
 */
public class ZipInputStream extends InflaterInputStream {
    private static final int LOCSIG = 0x04034B50;
    private static final int EXTSIG = 0x08074B50;
    private static final int CENSIG = 0x02014B50;
    private static final int ENDSIG = 0x06054B50;

    private final Charset charset;
    private final CRC32 crc = new CRC32();
    private final byte[] tmp = new byte[512];
    private ZipEntry current;
    private int currentFlag;
    private long storedRemaining;
    private boolean entryEof;
    private boolean closed;

    public ZipInputStream(InputStream in) {
        this(in, StandardCharsets.UTF_8);
    }

    public ZipInputStream(InputStream in, Charset charset) {
        super(new PushbackInputStream(Objects.requireNonNull(in, "in is null"), 512), new Inflater(true), 512);
        this.charset = Objects.requireNonNull(charset, "charset is null");
    }

    private void verifyOpen() throws IOException {
        if (closed) throw new IOException("Stream closed");
    }

    public ZipEntry getNextEntry() throws IOException {
        verifyOpen();
        if (current != null) closeEntry();
        crc.reset();
        inf.reset();
        current = readLocalHeader();
        if (current == null) return null;
        if (current.method == ZipEntry.STORED) {
            storedRemaining = current.size;
        }
        entryEof = false;
        return current;
    }

    public void closeEntry() throws IOException {
        verifyOpen();
        while (read(tmp, 0, tmp.length) != -1) {
            // drain entry
        }
        entryEof = true;
    }

    @Override
    public int available() throws IOException {
        verifyOpen();
        return entryEof ? 0 : 1;
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        verifyOpen();
        Objects.checkFromIndexSize(off, len, b.length);
        if (len == 0) return 0;
        if (current == null) return -1;
        if (current.method == ZipEntry.DEFLATED) {
            int n = super.read(b, off, len);
            if (n == -1) {
                finishEntry(current);
                current = null;
                entryEof = true;
                return -1;
            }
            crc.update(b, off, n);
            return n;
        }
        if (current.method == ZipEntry.STORED) {
            if (storedRemaining <= 0L) {
                finishEntry(current);
                current = null;
                entryEof = true;
                return -1;
            }
            int take = (int) Math.min(len, storedRemaining);
            int got = in.read(b, off, take);
            if (got == -1) throw new ZipException("unexpected EOF");
            crc.update(b, off, got);
            storedRemaining -= got;
            return got;
        }
        throw new ZipException("invalid compression method");
    }

    @Override
    public long skip(long n) throws IOException {
        if (n < 0L) throw new IllegalArgumentException("negative skip length");
        verifyOpen();
        int max = (int) Math.min(n, Integer.MAX_VALUE);
        int total = 0;
        while (total < max) {
            int chunk = Math.min(max - total, tmp.length);
            int got = read(tmp, 0, chunk);
            if (got == -1) {
                entryEof = true;
                break;
            }
            total += got;
        }
        return total;
    }

    @Override
    public void close() throws IOException {
        if (!closed) {
            super.close();
            inf.end();
            closed = true;
        }
    }

    protected ZipEntry createZipEntry(String name) {
        return new ZipEntry(name);
    }

    private ZipEntry readLocalHeader() throws IOException {
        byte[] hdr = new byte[30];
        try {
            readFully(hdr, 0, 30);
        } catch (EOFException e) {
            return null;
        }
        int sig = get32(hdr, 0);
        if (sig == CENSIG || sig == ENDSIG) return null;
        if (sig != LOCSIG) return null;
        currentFlag = get16(hdr, 6);
        int method = get16(hdr, 8);
        int dosTime = get32(hdr, 10);
        long entryCrc = get32(hdr, 14) & 0xFFFFFFFFL;
        long csize = get32(hdr, 18) & 0xFFFFFFFFL;
        long size = get32(hdr, 22) & 0xFFFFFFFFL;
        int nameLen = get16(hdr, 26);
        int extraLen = get16(hdr, 28);

        byte[] nameBytes = new byte[nameLen];
        readFully(nameBytes, 0, nameLen);
        Charset cs = (currentFlag & 0x0800) != 0 ? StandardCharsets.UTF_8 : charset;
        ZipEntry e = createZipEntry(new String(nameBytes, cs));
        e.method = method;
        e.time = ZipOutputStream.dosToJavaTime(dosTime);
        if ((currentFlag & 8) == 0) {
            e.crc = entryCrc;
            e.csize = csize;
            e.size = size;
        }
        if (extraLen > 0) {
            byte[] extra = new byte[extraLen];
            readFully(extra, 0, extraLen);
            e.setExtra(extra);
        }
        return e;
    }

    private void finishEntry(ZipEntry e) throws IOException {
        if (e.method == ZipEntry.DEFLATED) {
            int rem = inf.getRemaining();
            if (rem > 0) {
                ((PushbackInputStream) in).unread(buf, this.len - rem, rem);
            }
            if ((currentFlag & 8) != 0) {
                byte[] dd = new byte[16];
                readFully(dd, 0, 12);
                int first = get32(dd, 0);
                if (first == EXTSIG) {
                    readFully(dd, 12, 4);
                    e.crc = get32(dd, 4) & 0xFFFFFFFFL;
                    e.csize = get32(dd, 8) & 0xFFFFFFFFL;
                    e.size = get32(dd, 12) & 0xFFFFFFFFL;
                } else {
                    e.crc = first & 0xFFFFFFFFL;
                    e.csize = get32(dd, 4) & 0xFFFFFFFFL;
                    e.size = get32(dd, 8) & 0xFFFFFFFFL;
                }
            }
            if (e.size != inf.getBytesWritten()) {
                throw new ZipException("invalid entry size (expected " + e.size + " but got " + inf.getBytesWritten() + " bytes)");
            }
            if (e.csize != inf.getBytesRead()) {
                throw new ZipException("invalid entry compressed size (expected " + e.csize + " but got " + inf.getBytesRead() + " bytes)");
            }
        }
        if (e.crc != crc.getValue()) {
            throw new ZipException("invalid entry CRC (expected 0x" + Long.toHexString(e.crc)
                    + " but got 0x" + Long.toHexString(crc.getValue()) + ")");
        }
    }

    private void readFully(byte[] b, int off, int len) throws IOException {
        while (len > 0) {
            int n = in.read(b, off, len);
            if (n == -1) throw new EOFException();
            off += n;
            len -= n;
        }
    }

    private static int get16(byte[] b, int off) {
        return (b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8);
    }

    private static int get32(byte[] b, int off) {
        return get16(b, off) | (get16(b, off + 2) << 16);
    }
}
