package java.util.zip;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Objects;

/**
 * The model of java.util.zip.ZipOutputStream: writes PKWARE ZIP archives supporting STORED and
 * DEFLATED entries, data descriptors, central directory records, comments, and custom Charsets.
 */
public class ZipOutputStream extends DeflaterOutputStream {
    public static final int STORED = ZipEntry.STORED;
    public static final int DEFLATED = ZipEntry.DEFLATED;

    private static final int LOCSIG = 0x04034B50;
    private static final int EXTSIG = 0x08074B50;
    private static final int CENSIG = 0x02014B50;
    private static final int ENDSIG = 0x06054B50;

    private static final class Record {
        final ZipEntry entry;
        final long offset;
        final int flag;
        final int dosTime;

        Record(ZipEntry entry, long offset, int flag, int dosTime) {
            this.entry = entry;
            this.offset = offset;
            this.flag = flag;
            this.dosTime = dosTime;
        }
    }

    private final Charset charset;
    private final ArrayList<Record> entries = new ArrayList<>();
    private final HashSet<String> names = new HashSet<>();
    private final CRC32 crc = new CRC32();
    private Record current;
    private long written;
    private long entryStart;
    private int defaultMethod = DEFLATED;
    private byte[] commentBytes = new byte[0];
    private boolean finished;
    private boolean closed;

    public ZipOutputStream(OutputStream out) {
        this(out, StandardCharsets.UTF_8);
    }

    public ZipOutputStream(OutputStream out, Charset charset) {
        super(Objects.requireNonNull(out, "out is null"), new Deflater(Deflater.DEFAULT_COMPRESSION, true));
        this.charset = Objects.requireNonNull(charset, "charset is null");
    }

    private void verifyOpen() throws IOException {
        if (closed) throw new IOException("Stream closed");
    }

    public void setComment(String comment) {
        if (comment != null) {
            byte[] b = comment.getBytes(charset);
            if (b.length > 0xFFFF) throw new IllegalArgumentException("ZIP file comment too long.");
            this.commentBytes = b;
        }
    }

    public void setMethod(int method) {
        if (method != DEFLATED && method != STORED) throw new IllegalArgumentException("invalid compression method");
        this.defaultMethod = method;
    }

    public void setLevel(int level) {
        def.setLevel(level);
    }

    public void putNextEntry(ZipEntry e) throws IOException {
        verifyOpen();
        if (current != null) closeEntry();
        if (e.time == -1L) e.setTime(System.currentTimeMillis());
        if (e.method == -1) e.method = defaultMethod;
        int flag = charset.equals(StandardCharsets.UTF_8) ? 0x0800 : 0;
        if (e.method == STORED) {
            if (e.size == -1L) throw new ZipException("STORED entry missing size");
            if (e.crc == -1L) throw new ZipException("STORED entry missing crc-32");
            if (e.csize == -1L) e.csize = e.size;
            else if (e.csize != e.size) throw new ZipException("STORED entry where compressed != uncompressed size");
        } else {
            if (e.size == -1L || e.csize == -1L || e.crc == -1L) {
                flag |= 8; // data descriptor
            }
        }
        if (!names.add(e.name)) throw new ZipException("duplicate entry: " + e.name);
        int dosTime = javaToDosTime(e.time);
        Record rec = new Record(e, written, flag, dosTime);
        writeLocalHeader(rec);
        current = rec;
        entries.add(rec);
        entryStart = written;
        crc.reset();
    }

    public void closeEntry() throws IOException {
        verifyOpen();
        if (current == null) return;
        ZipEntry e = current.entry;
        if (e.method == DEFLATED) {
            def.finish();
            while (!def.finished()) deflate();
            if ((current.flag & 8) == 0) {
                if (e.size != def.getBytesRead()) {
                    throw new ZipException("invalid entry size (expected " + e.size + " but got " + def.getBytesRead() + " bytes)");
                }
                if (e.csize != def.getBytesWritten()) {
                    throw new ZipException("invalid entry compressed size (expected " + e.csize + " but got " + def.getBytesWritten() + " bytes)");
                }
                if (e.crc != crc.getValue()) {
                    throw new ZipException("invalid entry CRC-32 (expected 0x" + Long.toHexString(e.crc)
                            + " but got 0x" + Long.toHexString(crc.getValue()) + ")");
                }
            } else {
                e.size = def.getBytesRead();
                e.csize = def.getBytesWritten();
                e.crc = crc.getValue();
                writeDataDescriptor(e);
            }
            def.reset();
            written += e.csize;
        } else {
            if (e.size != written - entryStart) {
                throw new ZipException("invalid entry size (expected " + e.size + " but got " + (written - entryStart) + " bytes)");
            }
            if (e.crc != crc.getValue()) {
                throw new ZipException("invalid entry crc-32 (expected 0x" + Long.toHexString(e.crc)
                        + " but got 0x" + Long.toHexString(crc.getValue()) + ")");
            }
        }
        crc.reset();
        current = null;
    }

    @Override
    public synchronized void write(byte[] b, int off, int len) throws IOException {
        verifyOpen();
        Objects.checkFromIndexSize(off, len, b.length);
        if (len == 0) return;
        if (current == null) throw new ZipException("no current ZIP entry");
        ZipEntry e = current.entry;
        if (e.method == DEFLATED) {
            super.write(b, off, len);
        } else {
            if (written - entryStart + len > e.size) {
                throw new ZipException("attempt to write past end of STORED entry");
            }
            out.write(b, off, len);
            written += len;
        }
        crc.update(b, off, len);
    }

    @Override
    public void finish() throws IOException {
        verifyOpen();
        if (finished) return;
        if (current != null) closeEntry();
        long cdOffset = written;
        for (Record rec : entries) {
            writeCentralHeader(rec);
        }
        long cdSize = written - cdOffset;
        writeEndRecord(cdOffset, cdSize);
        finished = true;
    }

    @Override
    public void close() throws IOException {
        if (!closed) {
            try {
                finish();
            } finally {
                def.end();
                out.close();
                closed = true;
            }
        }
    }

    private void writeLocalHeader(Record rec) throws IOException {
        ZipEntry e = rec.entry;
        byte[] nameBytes = e.name.getBytes(charset);
        int extraLen = e.extra != null ? e.extra.length : 0;
        int version = e.method == STORED ? 10 : 20;
        write32(LOCSIG);
        write16(version);
        write16(rec.flag);
        write16(e.method);
        write32(rec.dosTime);
        if ((rec.flag & 8) != 0) {
            write32(0);
            write32(0);
            write32(0);
        } else {
            write32((int) e.crc);
            write32((int) e.csize);
            write32((int) e.size);
        }
        write16(nameBytes.length);
        write16(extraLen);
        writeRaw(nameBytes);
        if (extraLen > 0) writeRaw(e.extra);
    }

    private void writeDataDescriptor(ZipEntry e) throws IOException {
        write32(EXTSIG);
        write32((int) e.crc);
        write32((int) e.csize);
        write32((int) e.size);
    }

    private void writeCentralHeader(Record rec) throws IOException {
        ZipEntry e = rec.entry;
        byte[] nameBytes = e.name.getBytes(charset);
        byte[] comment = e.comment != null ? e.comment.getBytes(charset) : new byte[0];
        int extraLen = e.extra != null ? e.extra.length : 0;
        int version = e.method == STORED ? 10 : 20;
        write32(CENSIG);
        write16(version);
        write16(version);
        write16(rec.flag);
        write16(e.method);
        write32(rec.dosTime);
        write32((int) e.crc);
        write32((int) e.csize);
        write32((int) e.size);
        write16(nameBytes.length);
        write16(extraLen);
        write16(comment.length);
        write16(0); // disk start
        write16(0); // internal attrs
        write32(0); // external attrs
        write32((int) rec.offset);
        writeRaw(nameBytes);
        if (extraLen > 0) writeRaw(e.extra);
        if (comment.length > 0) writeRaw(comment);
    }

    private void writeEndRecord(long cdOffset, long cdSize) throws IOException {
        write32(ENDSIG);
        write16(0);
        write16(0);
        write16(entries.size());
        write16(entries.size());
        write32((int) cdSize);
        write32((int) cdOffset);
        write16(commentBytes.length);
        if (commentBytes.length > 0) writeRaw(commentBytes);
    }

    private void write16(int v) throws IOException {
        out.write(v & 0xFF);
        out.write((v >>> 8) & 0xFF);
        written += 2;
    }

    private void write32(int v) throws IOException {
        out.write(v & 0xFF);
        out.write((v >>> 8) & 0xFF);
        out.write((v >>> 16) & 0xFF);
        out.write((v >>> 24) & 0xFF);
        written += 4;
    }

    private void writeRaw(byte[] data) throws IOException {
        out.write(data, 0, data.length);
        written += data.length;
    }

    /** Converts epoch milliseconds to MS-DOS date/time in UTC (year 1980..2107). */
    static int javaToDosTime(long millis) {
        long secs = Math.floorDiv(millis, 1000L);
        long days = Math.floorDiv(secs, 86400L);
        int tod = (int) (secs - days * 86400L);
        java.time.LocalDate d = java.time.LocalDate.ofEpochDay(days);
        int year = d.getYear();
        if (year < 1980) return (1 << 21) | (1 << 16);
        int h = tod / 3600;
        int m = (tod % 3600) / 60;
        int s = tod % 60;
        return ((year - 1980) << 25) | (d.getMonthValue() << 21) | (d.getDayOfMonth() << 16)
                | (h << 11) | (m << 5) | (s >>> 1);
    }

    static long dosToJavaTime(int dos) {
        int year = ((dos >>> 25) & 0x7F) + 1980;
        int month = (dos >>> 21) & 0x0F;
        int day = (dos >>> 16) & 0x1F;
        int hour = (dos >>> 11) & 0x1F;
        int min = (dos >>> 5) & 0x3F;
        int sec = (dos & 0x1F) << 1;
        if (month < 1 || month > 12 || day < 1 || day > 31) return 0L;
        java.time.LocalDate d = java.time.LocalDate.of(year, month, Math.min(day, 28));
        long days = d.toEpochDay() + (day > 28 ? day - 28 : 0);
        return (days * 86400L + hour * 3600L + min * 60L + sec) * 1000L;
    }
}
