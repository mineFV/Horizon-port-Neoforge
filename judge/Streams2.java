package judge;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.LineNumberReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.PushbackReader;
import java.io.SequenceInputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.CharBuffer;
import java.nio.DoubleBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.nio.ShortBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.zip.Adler32;
import java.util.zip.CRC32;
import java.util.zip.Deflater;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.util.zip.Inflater;

public final class Streams2 {
    private static final int KINDS = 50;

    private Streams2() {}

    @FunctionalInterface
    private interface Action {
        Object run() throws Exception;
    }

    private static final class Rng {
        private long s;

        Rng(int seed) {
            this.s = ((long) seed * 0x9E3779B97F4A7C15L) ^ 0xBF58476D1CE4E5B9L;
        }

        long nextLong() {
            long z = (s += 0x9E3779B97F4A7C15L);
            z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
            z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
            return z ^ (z >>> 31);
        }

        int nextInt(int bound) {
            return Math.floorMod(nextLong(), bound);
        }

        int range(int lo, int hi) {
            return lo + nextInt(hi - lo + 1);
        }

        boolean nextBool() {
            return (nextLong() & 1L) != 0;
        }

        <T> T pick(T[] arr) {
            return arr[nextInt(arr.length)];
        }

        byte[] nextBytes(int len) {
            byte[] b = new byte[len];
            for (int i = 0; i < len; i++) b[i] = (byte) nextInt(256);
            return b;
        }
    }

    private static void rec(StringBuilder sb, String tag, Action act) {
        sb.append(tag).append('=');
        try {
            Object v = act.run();
            sb.append(v);
        } catch (Throwable t) {
            sb.append("EXC:").append(t.getClass().getSimpleName());
        }
        sb.append('\n');
    }

    private static String hex(byte[] b) {
        return HexFormat.of().formatHex(b);
    }

    private static String normNL(String s) {
        return s.replace("\r\n", "\n");
    }

    private static byte[] deflateAll(byte[] data, int level, int strategy, boolean nowrap, byte[] dict) {
        Deflater def = new Deflater(level, nowrap);
        try {
            def.setStrategy(strategy);
            if (dict != null) def.setDictionary(dict);
            def.setInput(data);
            def.finish();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[64];
            while (!def.finished()) {
                int c = def.deflate(buf);
                if (c == 0 && def.needsInput()) break;
                out.write(buf, 0, c);
            }
            return out.toByteArray();
        } finally {
            def.end();
        }
    }

    private static byte[] inflateAll(byte[] comp, boolean nowrap, byte[] dict) throws Exception {
        Inflater inf = new Inflater(nowrap);
        try {
            inf.setInput(comp);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[64];
            while (!inf.finished()) {
                int c = inf.inflate(buf);
                if (c == 0) {
                    if (inf.needsDictionary()) {
                        if (dict == null) throw new IllegalStateException("needsDict");
                        inf.setDictionary(dict);
                    } else if (inf.needsInput()) {
                        break;
                    }
                } else {
                    out.write(buf, 0, c);
                }
            }
            return out.toByteArray();
        } finally {
            inf.end();
        }
    }

    public static String run(int n) {
        Rng r = new Rng(n);
        StringBuilder sb = new StringBuilder(1024);
        int kind = Math.floorMod(n, KINDS);
        sb.append("k=").append(kind).append('\n');

        try {
        switch (kind) {
            case 0 -> { // ByteArrayInputStream full API
                byte[] src = r.nextBytes(r.range(6, 20));
                ByteArrayInputStream bais = new ByteArrayInputStream(src, 1, src.length - 2);
                rec(sb, "init", () -> bais.available() + "," + bais.markSupported());
                rec(sb, "r1", () -> bais.read());
                bais.mark(5);
                byte[] tmp = new byte[3];
                int n1 = bais.read(tmp, 0, 3);
                long sk = bais.skip(2);
                bais.reset();
                byte[] nb = new byte[4];
                int n2 = bais.readNBytes(nb, 0, 4);
                ByteArrayOutputStream tr = new ByteArrayOutputStream();
                long transferred = bais.transferTo(tr);
                rec(sb, "ops", () -> n1 + ":" + hex(tmp) + "|sk=" + sk + "|n2=" + n2 + ":" + hex(nb)
                        + "|tr=" + transferred + ":" + hex(tr.toByteArray()) + "|eof=" + bais.read());
                ByteArrayInputStream bais2 = new ByteArrayInputStream(src);
                rec(sb, "all", () -> Arrays.equals(src, bais2.readAllBytes()));
                bais.close();
                rec(sb, "bad", () -> new ByteArrayInputStream(null));
            }
            case 1 -> { // ByteArrayOutputStream full API
                ByteArrayOutputStream baos = new ByteArrayOutputStream(4);
                byte[] part = r.nextBytes(r.range(3, 12));
                baos.write(65);
                baos.write(part, 1, part.length - 1);
                baos.writeBytes(new byte[]{66, 67});
                ByteArrayOutputStream dst = new ByteArrayOutputStream();
                baos.writeTo(dst);
                rec(sb, "sz", () -> baos.size() + "|eq=" + Arrays.equals(baos.toByteArray(), dst.toByteArray())
                        + "|hex=" + hex(baos.toByteArray()));
                baos.reset();
                baos.writeBytes("caf\u00e9".getBytes(StandardCharsets.UTF_8));
                rec(sb, "str", () -> baos.size() + "|" + baos.toString(StandardCharsets.UTF_8)
                        + "|" + baos.toString("ISO-8859-1"));
                baos.close();
                rec(sb, "badSz", () -> new ByteArrayOutputStream(-1));
            }
            case 2 -> { // BufferedInputStream & BufferedOutputStream
                byte[] src = r.nextBytes(r.range(10, 40));
                int bsz = r.range(2, 12);
                ByteArrayOutputStream raw = new ByteArrayOutputStream();
                try (BufferedOutputStream bos = new BufferedOutputStream(raw, bsz)) {
                    bos.write(src[0]);
                    bos.write(src, 1, src.length - 1);
                    bos.flush();
                }
                rec(sb, "bos", () -> Arrays.equals(src, raw.toByteArray()));
                try (BufferedInputStream bis = new BufferedInputStream(new ByteArrayInputStream(src), bsz)) {
                    rec(sb, "ms", () -> bis.markSupported() + "," + bis.available());
                    int first = bis.read();
                    bis.mark(bsz + 5);
                    byte[] a = new byte[4];
                    int r1 = bis.read(a, 0, 4);
                    long sk = bis.skip(2);
                    bis.reset();
                    byte[] b = new byte[4];
                    int r2 = bis.read(b, 0, 4);
                    ByteArrayOutputStream tr = new ByteArrayOutputStream();
                    long t = bis.transferTo(tr);
                    rec(sb, "bis", () -> first + "|" + r1 + "," + r2 + ",eq=" + Arrays.equals(a, b)
                            + "|sk=" + sk + "|t=" + t + "|tot=" + (1 + r2 + t == src.length));
                }
                rec(sb, "bad", () -> new BufferedInputStream(new ByteArrayInputStream(src), 0));
                rec(sb, "bad2", () -> new BufferedOutputStream(raw, 0));
            }
            case 3 -> { // DataOutputStream & DataInputStream all primitive types + writeBytes/writeChars
                ByteArrayOutputStream raw = new ByteArrayOutputStream();
                int iv = r.nextInt(1000000) - 500000;
                long lv = r.nextLong();
                float fv = Float.intBitsToFloat(r.nextInt(1000000));
                double dv = Double.longBitsToDouble((r.nextLong() & 0x7FF0_0000_0000_0000L) == 0x7FF0_0000_0000_0000L ? 0L : r.nextLong());
                try (DataOutputStream dos = new DataOutputStream(raw)) {
                    dos.write(0x5A);
                    dos.write(new byte[]{1, 2, 3}, 1, 2);
                    dos.writeBoolean(true);
                    dos.writeBoolean(false);
                    dos.writeByte(-5);
                    dos.writeByte(250);
                    dos.writeShort(-12345);
                    dos.writeShort(50000);
                    dos.writeChar('\u03A9');
                    dos.writeInt(iv);
                    dos.writeLong(lv);
                    dos.writeFloat(fv);
                    dos.writeDouble(dv);
                    dos.writeBytes("AB");
                    dos.writeChars("CD");
                    dos.flush();
                    rec(sb, "sz", () -> dos.size());
                }
                try (DataInputStream dis = new DataInputStream(new ByteArrayInputStream(raw.toByteArray()))) {
                    byte[] hdr = new byte[3];
                    int hRead = dis.read(hdr, 0, 3);
                    rec(sb, "rd", () -> hRead + ":" + hex(hdr) + "|" + dis.readBoolean() + "," + dis.readBoolean() + "," + dis.readByte() + "," + dis.readUnsignedByte()
                            + "," + dis.readShort() + "," + dis.readUnsignedShort() + "," + (int) dis.readChar()
                            + "," + (dis.readInt() == iv) + "," + (dis.readLong() == lv)
                            + "," + (Float.floatToIntBits(dis.readFloat()) == Float.floatToIntBits(fv))
                            + "," + (Double.doubleToLongBits(dis.readDouble()) == Double.doubleToLongBits(dv)));
                    byte[] ab = new byte[2];
                    dis.readFully(ab);
                    char c1 = dis.readChar();
                    char c2 = dis.readChar();
                    rec(sb, "tail", () -> new String(ab, StandardCharsets.US_ASCII) + "|" + c1 + c2);
                    rec(sb, "eof", () -> dis.readByte());
                }
            }
            case 4 -> { // DataOutputStream & DataInputStream modified UTF-8 (NUL, 2-byte, 3-byte, surrogate pairs, bad UTF)
                String[] texts = {"", "ascii", "a\u0000b", "\u0080\u00e9\u07ff", "\u0800\u4e2d\uffff", "\uD83D\uDE00\u0000!"};
                String txt = texts[r.nextInt(texts.length)];
                ByteArrayOutputStream raw = new ByteArrayOutputStream();
                try (DataOutputStream dos = new DataOutputStream(raw)) {
                    dos.writeUTF(txt);
                }
                byte[] bytes = raw.toByteArray();
                rec(sb, "modUtf", () -> hex(bytes));
                try (DataInputStream dis = new DataInputStream(new ByteArrayInputStream(bytes))) {
                    String back = dis.readUTF();
                    rec(sb, "rt", () -> back.equals(txt) + "|len=" + back.length());
                }
                try (DataInputStream dis = new DataInputStream(new ByteArrayInputStream(bytes))) {
                    rec(sb, "stat", () -> DataInputStream.readUTF((DataInput) dis).equals(txt));
                }
                byte[] badUtf = {0, 2, (byte) 0xFF, (byte) 0xFF};
                rec(sb, "badUtf", () -> new DataInputStream(new ByteArrayInputStream(badUtf)).readUTF());
                byte[] trunc = {0, 5, 65, 66};
                rec(sb, "trunc", () -> new DataInputStream(new ByteArrayInputStream(trunc)).readUTF());
            }
            case 5 -> { // DataInputStream read/readFully/skipBytes
                byte[] data = {1, 2, 3, 4, 5, 6, 7, 8};
                try (DataInputStream dis = new DataInputStream(new ByteArrayInputStream(data))) {
                    byte[] a = new byte[2];
                    int r1 = dis.read(a);
                    int sk = dis.skipBytes(2);
                    byte[] b = new byte[4];
                    dis.readFully(b, 1, 3);
                    rec(sb, "ops", () -> r1 + ":" + hex(a) + "|sk=" + sk + "|b=" + hex(b) + "|skEnd=" + dis.skipBytes(10));
                    rec(sb, "eof", () -> { dis.readFully(new byte[2]); return "ok"; });
                }
            }
            case 6 -> { // BufferedReader & StringReader full API
                String txt = "line1\nline2\r\nline3\rline4";
                try (BufferedReader br = new BufferedReader(new StringReader(txt), 8)) {
                    rec(sb, "rdy", () -> br.ready() + "," + br.markSupported());
                    int c = br.read();
                    br.mark(20);
                    char[] buf = new char[4];
                    int n1 = br.read(buf, 0, 4);
                    br.reset();
                    String l1 = br.readLine();
                    long sk = br.skip(2);
                    List<String> rest = br.lines().toList();
                    rec(sb, "br", () -> (char) c + "|" + n1 + ":" + new String(buf) + "|l1=" + l1 + "|sk=" + sk + "|rest=" + rest);
                }
                StringReader sr = new StringReader("abcdef");
                boolean srMeta = sr.ready() && sr.markSupported();
                sr.mark(10);
                int ch1 = sr.read();
                long sk = sr.skip(2);
                sr.reset();
                char[] cb = new char[3];
                int rn = sr.read(cb, 0, 3);
                sr.close();
                rec(sb, "sr", () -> srMeta + "|" + (char) ch1 + "|sk=" + sk + "|rn=" + rn + ":" + new String(cb));
                rec(sb, "closed", () -> sr.read());
            }
            case 7 -> { // StringWriter & PrintWriter full API
                StringWriter sw = new StringWriter(4);
                sw.write('A');
                sw.write("BCDEF", 1, 3);
                sw.write(new char[]{'x', 'y', 'z'}, 1, 2);
                sw.write("!");
                sw.append("hello").append("01234", 1, 4).append('#');
                sw.flush();
                sw.close();
                rec(sb, "sw", () -> sw.toString() + "|bufLen=" + sw.getBuffer().length());
                StringWriter pwBuf = new StringWriter();
                try (PrintWriter pw = new PrintWriter(pwBuf, true)) {
                    pw.print(true); pw.print(' '); pw.print(42); pw.print(' '); pw.print(99L);
                    pw.print(' '); pw.print(1.5f); pw.print(' '); pw.print(2.25d);
                    pw.print(new char[]{'!', '?'}); pw.print((String) null); pw.print(Integer.valueOf(7));
                    pw.println();
                    pw.println(false); pw.println('Z'); pw.println(-1); pw.println(-2L);
                    pw.println(0.5f); pw.println(0.25d); pw.println(new char[]{'o', 'k'});
                    pw.println("str"); pw.println((Object) null);
                    pw.printf(Locale.ROOT, "p=%04d", 12).format(Locale.ROOT, " f=%.1f", 3.5);
                    pw.append("end").append("ABCD", 1, 3).append('!');
                    pw.flush();
                    rec(sb, "pw", () -> pw.checkError() + "|" + normNL(pwBuf.toString()).replace("\n", "\\n"));
                }
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                try (PrintWriter pw2 = new PrintWriter(baos, false, StandardCharsets.UTF_8)) {
                    pw2.write("caf\u00e9");
                    pw2.write(new char[]{'!'});
                    pw2.write(new char[]{'a', 'b', 'c'}, 1, 2);
                    pw2.write("0123", 1, 2);
                    pw2.write(65);
                    pw2.flush();
                }
                rec(sb, "pw2", () -> baos.toString(StandardCharsets.UTF_8));
            }
            case 8 -> { // InputStreamReader & OutputStreamWriter with UTF-8, ISO-8859-1, US-ASCII, UTF-16
                Charset[] css = {StandardCharsets.UTF_8, StandardCharsets.ISO_8859_1, StandardCharsets.US_ASCII, StandardCharsets.UTF_16};
                Charset cs = css[r.nextInt(css.length)];
                String sample = cs == StandardCharsets.US_ASCII ? "Hello ASCII 0123!"
                        : cs == StandardCharsets.ISO_8859_1 ? "Caf\u00e9 \u00ff \u00a3"
                        : "Caf\u00e9 \u4e2d\u6587 \uD83D\uDE00!";
                ByteArrayOutputStream raw = new ByteArrayOutputStream();
                try (OutputStreamWriter osw = new OutputStreamWriter(raw, cs)) {
                    osw.write(sample.charAt(0));
                    osw.write(sample.toCharArray(), 1, sample.length() - 1);
                    osw.append("|", 0, 1).append((CharSequence) "ok");
                    osw.flush();
                    rec(sb, "enc", () -> cs.name() + "|" + osw.getEncoding() + "|bytes=" + hex(raw.toByteArray()));
                }
                try (InputStreamReader isr = new InputStreamReader(new ByteArrayInputStream(raw.toByteArray()), cs)) {
                    boolean rdy = isr.ready();
                    CharBuffer cb = CharBuffer.allocate(64);
                    int rd = isr.read(cb);
                    cb.flip();
                    rec(sb, "dec", () -> isr.getEncoding() + "|rdy=" + rdy + "|rd=" + rd + "|eq=" + cb.toString().equals(sample + "|ok"));
                }
            }
            case 9 -> { // InputStreamReader & OutputStreamWriter by charset name + CharsetDecoder/Encoder error actions
                ByteArrayOutputStream raw = new ByteArrayOutputStream();
                try (OutputStreamWriter osw = new OutputStreamWriter(raw, "UTF-8")) {
                    osw.write("abc\u00e9", 0, 4);
                    osw.flush();
                }
                try (InputStreamReader isr = new InputStreamReader(new ByteArrayInputStream(raw.toByteArray()), "UTF-8")) {
                    StringBuilder out = new StringBuilder();
                    int c;
                    while ((c = isr.read()) != -1) out.append((char) c);
                    rec(sb, "nm", () -> out.toString());
                }
                byte[] badUtf8 = {(byte) 0xFF, (byte) 0xFE, 65};
                try (InputStreamReader rep = new InputStreamReader(new ByteArrayInputStream(badUtf8),
                        StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPLACE))) {
                    char[] buf = new char[8];
                    int n1 = rep.read(buf, 0, 8);
                    rec(sb, "rep", () -> n1 + ":" + Arrays.toString(Arrays.copyOf(buf, n1)));
                }
                rec(sb, "rpt", () -> {
                    try (InputStreamReader rpt = new InputStreamReader(new ByteArrayInputStream(badUtf8),
                            StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT))) {
                        return rpt.read();
                    }
                });
                rec(sb, "unmap", () -> {
                    try (OutputStreamWriter osw = new OutputStreamWriter(new ByteArrayOutputStream(),
                            StandardCharsets.US_ASCII.newEncoder().onUnmappableCharacter(CodingErrorAction.REPORT))) {
                        osw.write("\u00e9");
                        osw.flush();
                        return "ok";
                    }
                });
                rec(sb, "badCs", () -> new InputStreamReader(new ByteArrayInputStream(new byte[0]), "NO_SUCH"));
            }
            case 10 -> { // SequenceInputStream (both constructors, empty parts, transferTo)
                byte[] a = r.nextBytes(r.range(0, 8));
                byte[] b = r.nextBytes(r.range(0, 8));
                byte[] c = r.nextBytes(r.range(1, 8));
                try (SequenceInputStream sis = new SequenceInputStream(new ByteArrayInputStream(a), new ByteArrayInputStream(b))) {
                    rec(sb, "av", () -> sis.available());
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    long t = sis.transferTo(out);
                    rec(sb, "s2", () -> t + "|len=" + out.size() + "|eq=" + (out.size() == a.length + b.length));
                }
                List<InputStream> list = List.of(new ByteArrayInputStream(a), new ByteArrayInputStream(new byte[0]),
                        new ByteArrayInputStream(b), new ByteArrayInputStream(c));
                try (SequenceInputStream sis = new SequenceInputStream(Collections.enumeration(list))) {
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    int x = sis.read();
                    if (x != -1) out.write(x);
                    byte[] buf = new byte[5];
                    int k;
                    while ((k = sis.read(buf, 0, buf.length)) != -1) out.write(buf, 0, k);
                    rec(sb, "en", () -> out.size() == a.length + b.length + c.length);
                }
            }
            case 11 -> { // PushbackReader full API & overflow/mark exceptions
                try (PushbackReader pr = new PushbackReader(new StringReader("abcdef"), 4)) {
                    rec(sb, "ms", () -> pr.markSupported() + "," + pr.ready());
                    int c1 = pr.read();
                    int c2 = pr.read();
                    pr.unread(c2);
                    pr.unread(c1);
                    char[] buf = new char[3];
                    int n1 = pr.read(buf, 0, 3);
                    pr.unread(new char[]{'X', 'Y'});
                    pr.unread(new char[]{'1', '2', '3'}, 1, 2);
                    rec(sb, "ovf", () -> { pr.unread('!'); return "ok"; });
                    long sk = pr.skip(2);
                    StringBuilder rest = new StringBuilder();
                    int ch;
                    while ((ch = pr.read()) != -1) rest.append((char) ch);
                    rec(sb, "res", () -> n1 + ":" + new String(buf) + "|sk=" + sk + "|rest=" + rest);
                    rec(sb, "mk", () -> { pr.mark(1); return "ok"; });
                    rec(sb, "rst", () -> { pr.reset(); return "ok"; });
                }
                rec(sb, "bad", () -> new PushbackReader(new StringReader("a"), 0));
            }
            case 12 -> { // LineNumberReader full API (LF, CR, CRLF, setLineNumber, mark/reset, skip)
                String src = "first\nsecond\r\nthird\rfourth";
                try (LineNumberReader lnr = new LineNumberReader(new StringReader(src), 16)) {
                    List<String> log = new ArrayList<>();
                    log.add("0:" + lnr.getLineNumber());
                    log.add(lnr.readLine() + "@" + lnr.getLineNumber());
                    lnr.mark(32);
                    int c = lnr.read();
                    lnr.skip(2);
                    char[] buf = new char[5];
                    lnr.read(buf, 0, 5);
                    log.add("mid:" + (char) c + "@" + lnr.getLineNumber());
                    lnr.reset();
                    log.add("rst@" + lnr.getLineNumber());
                    lnr.setLineNumber(10);
                    String line;
                    while ((line = lnr.readLine()) != null) {
                        log.add(line + "@" + lnr.getLineNumber());
                    }
                    rec(sb, "log", () -> log);
                }
            }
            case 13 -> { // CRC32 & Adler32 full API
                byte[] data = r.nextBytes(r.range(0, 50));
                CRC32 c1 = new CRC32();
                CRC32 c2 = new CRC32();
                Adler32 a1 = new Adler32();
                Adler32 a2 = new Adler32();
                rec(sb, "init", () -> c1.getValue() + "," + a1.getValue());
                c1.update(data);
                a1.update(data);
                if (data.length > 0) {
                    c2.update(data[0] & 0xFF);
                    a2.update(data[0] & 0xFF);
                    int mid = 1 + (data.length - 1) / 2;
                    c2.update(data, 1, mid - 1);
                    a2.update(data, 1, mid - 1);
                    c2.update(ByteBuffer.wrap(data, mid, data.length - mid));
                    a2.update(ByteBuffer.wrap(data, mid, data.length - mid));
                }
                rec(sb, "crc", () -> Long.toHexString(c1.getValue()) + "|eq=" + (c1.getValue() == c2.getValue()));
                rec(sb, "adl", () -> Long.toHexString(a1.getValue()) + "|eq=" + (a1.getValue() == a2.getValue()));
                c1.reset();
                a1.reset();
                rec(sb, "rst", () -> c1.getValue() + "," + a1.getValue());
            }
            case 14 -> { // Deflater & Inflater roundtrip (levels, strategies, nowrap; NEVER printing compressed bytes)
                int len = r.pick(new Integer[]{0, 1, 5, 64, 250});
                byte[] data = new byte[len];
                for (int i = 0; i < len; i++) data[i] = (byte) (i % 7 + r.nextInt(3));
                int level = r.pick(new Integer[]{Deflater.NO_COMPRESSION, Deflater.BEST_SPEED, Deflater.BEST_COMPRESSION, Deflater.DEFAULT_COMPRESSION, 5});
                int strat = r.pick(new Integer[]{Deflater.DEFAULT_STRATEGY, Deflater.FILTERED, Deflater.HUFFMAN_ONLY});
                boolean nowrap = r.nextBool();
                byte[] comp = deflateAll(data, level, strat, nowrap, null);
                byte[] out = inflateAll(comp, nowrap, null);
                Adler32 adl = new Adler32();
                adl.update(data);
                rec(sb, "rt", () -> "len=" + len + "|eq=" + Arrays.equals(data, out) + "|nowrap=" + nowrap
                        + "|adl=" + (int) adl.getValue());
            }
            case 15 -> { // Deflater & Inflater preset dictionary, ByteBuffer API, SYNC_FLUSH/FULL_FLUSH, reset
                byte[] dict = "the quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.US_ASCII);
                byte[] data = "the quick brown fox and the lazy dog!".getBytes(StandardCharsets.US_ASCII);
                Deflater def = new Deflater();
                Inflater inf = new Inflater();
                try {
                    def.setDictionary(ByteBuffer.wrap(dict));
                    def.setInput(ByteBuffer.wrap(data));
                    def.finish();
                    ByteBuffer cbuf = ByteBuffer.allocate(256);
                    while (!def.finished()) def.deflate(cbuf);
                    cbuf.flip();
                    long read1 = def.getBytesRead();
                    int totIn1 = def.getTotalIn();
                    int adl1 = def.getAdler();
                    inf.setInput(cbuf);
                    ByteBuffer obuf = ByteBuffer.allocate(256);
                    int r0 = inf.inflate(obuf);
                    boolean needsD = inf.needsDictionary();
                    if (needsD) inf.setDictionary(ByteBuffer.wrap(dict));
                    while (!inf.finished()) inf.inflate(obuf);
                    obuf.flip();
                    byte[] out = new byte[obuf.remaining()];
                    obuf.get(out);
                    rec(sb, "dict", () -> "r0=" + r0 + "|nd=" + needsD + "|eq=" + Arrays.equals(data, out)
                            + "|in=" + read1 + "," + totIn1 + "|out=" + inf.getBytesWritten() + "," + inf.getTotalOut()
                            + "|rem=" + inf.getRemaining() + "|adl=" + (adl1 == inf.getAdler()));
                    def.reset();
                    inf.reset();
                    def.setLevel(Deflater.BEST_SPEED);
                    def.setInput(data);
                    ByteBuffer syncOut = ByteBuffer.allocate(256);
                    def.deflate(syncOut, Deflater.SYNC_FLUSH);
                    syncOut.flip();
                    inf.setInput(syncOut);
                    byte[] out2 = new byte[data.length];
                    int n2 = inf.inflate(out2);
                    rec(sb, "sync", () -> n2 + "|eq=" + Arrays.equals(data, out2));
                } finally {
                    def.end();
                    inf.end();
                }
            }
            case 16 -> { // Deflater & Inflater wrong data & illegal args
                rec(sb, "badLvl", () -> new Deflater(10));
                rec(sb, "badStr", () -> { Deflater d = new Deflater(); try { d.setStrategy(99); } finally { d.end(); } return "ok"; });
                rec(sb, "corrupt", () -> {
                    Inflater inf = new Inflater();
                    try {
                        inf.setInput(new byte[]{0x78, (byte) 0x9C, (byte) 0xFF, (byte) 0xFF, 0x00});
                        return inf.inflate(new byte[32]);
                    } finally {
                        inf.end();
                    }
                });
                rec(sb, "badHdr", () -> {
                    Inflater inf = new Inflater();
                    try {
                        inf.setInput(new byte[]{0x00, 0x00, 0x01, 0x02});
                        return inf.inflate(new byte[32]);
                    } finally {
                        inf.end();
                    }
                });
            }
            case 17 -> { // GZIPOutputStream & GZIPInputStream roundtrip & corrupt GZIP
                byte[] data = r.nextBytes(r.pick(new Integer[]{0, 1, 13, 128}));
                boolean sync = r.nextBool();
                ByteArrayOutputStream raw = new ByteArrayOutputStream();
                try (GZIPOutputStream gz = new GZIPOutputStream(raw, 64, sync)) {
                    gz.write(data, 0, data.length);
                    gz.finish();
                }
                ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
                try (GZIPInputStream gi = new GZIPInputStream(new ByteArrayInputStream(raw.toByteArray()), 64)) {
                    byte[] tmp = new byte[17];
                    int rd;
                    while ((rd = gi.read(tmp, 0, tmp.length)) != -1) outBuf.write(tmp, 0, rd);
                }
                byte[] out = outBuf.toByteArray();
                rec(sb, "rt", () -> "magic=" + Integer.toHexString(GZIPInputStream.GZIP_MAGIC)
                        + "|sync=" + sync + "|eq=" + Arrays.equals(data, out) + "|len=" + out.length);
                rec(sb, "badMagic", () -> new GZIPInputStream(new ByteArrayInputStream(new byte[]{1, 2, 3, 4})));
                rec(sb, "trunc", () -> {
                    byte[] gzBytes = raw.toByteArray();
                    try (GZIPInputStream gi = new GZIPInputStream(new ByteArrayInputStream(gzBytes, 0, Math.max(2, gzBytes.length - 4)))) {
                        return gi.readAllBytes().length;
                    }
                });
            }
            case 18 -> { // ByteBuffer allocate/wrap/direct, order, basic get/put, slice, duplicate, readOnly
                boolean direct = r.nextBool();
                ByteOrder ord = r.nextBool() ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN;
                ByteBuffer bb = direct ? ByteBuffer.allocateDirect(32) : ByteBuffer.allocate(32);
                bb.order(ord);
                bb.put((byte) 0x12).putShort((short) 0x3456).putChar('\u1234').putInt(0x11223344)
                  .putLong(0x0102030405060708L).putFloat(1.5f).putDouble(-2.25d);
                bb.flip();
                rec(sb, "meta", () -> "dir=" + bb.isDirect() + ",arr=" + bb.hasArray() + ",ro=" + bb.isReadOnly()
                        + ",ord=" + bb.order() + ",pos=" + bb.position() + ",lim=" + bb.limit() + ",cap=" + bb.capacity());
                rec(sb, "vals", () -> bb.get() + "," + Integer.toHexString(bb.getShort() & 0xFFFF)
                        + "," + Integer.toHexString(bb.getChar()) + "," + Integer.toHexString(bb.getInt())
                        + "," + Long.toHexString(bb.getLong()) + "," + bb.getFloat() + "," + bb.getDouble());
                bb.rewind();
                ByteBuffer dup = bb.duplicate();
                ByteBuffer sl = bb.slice(3, 8);
                ByteBuffer ro = bb.asReadOnlyBuffer();
                rec(sb, "views", () -> "dupEq=" + bb.equals(dup) + ",h=" + (bb.hashCode() == dup.hashCode())
                        + ",slCap=" + sl.capacity() + ",slOrd=" + sl.order() + ",ro=" + ro.isReadOnly() + ",roArr=" + ro.hasArray());
                rec(sb, "roPut", () -> ro.put((byte) 1));
            }
            case 19 -> { // ByteBuffer absolute gets/puts, bulk array & buffer transfers, compact, mark/reset, compareTo, mismatch
                byte[] backing = new byte[16];
                ByteBuffer bb = ByteBuffer.wrap(backing, 2, 10);
                bb.order(ByteOrder.LITTLE_ENDIAN);
                bb.put(0, (byte) 7).putShort(1, (short) 0x0102).putChar(3, 'Z').putInt(5, 0xAABBCCDD);
                ByteBuffer bb2 = ByteBuffer.allocate(24).order(ByteOrder.BIG_ENDIAN);
                bb2.putLong(0, 0x0102030405060708L).putFloat(8, 2.5f).putDouble(12, -3.5d);
                byte[] g1 = new byte[2], g2 = new byte[2];
                bb2.get(g1, 0, 2); bb2.get(2, g2);
                bb2.clear();
                bb2.put(new byte[]{1, 2}).put(new byte[]{3, 4, 5}, 1, 2).put(6, new byte[]{7, 8}).put(8, new byte[]{9, 10, 11}, 1, 2);
                rec(sb, "abs", () -> bb.arrayOffset() + "|" + bb.get(0) + "," + bb.getShort(1) + "," + bb.getChar(3)
                        + "," + Integer.toHexString(bb.getInt(5))
                        + "|bb2=" + Long.toHexString(bb2.getLong(0)) + "," + bb2.getFloat(8) + "," + bb2.getDouble(12)
                        + "|g=" + hex(g1) + "," + hex(g2));
                bb.position(2).mark().position(5);
                bb.reset();
                int afterReset = bb.position();
                bb.compact();
                rec(sb, "cmpct", () -> "rst=" + afterReset + "|pos=" + bb.position() + ",lim=" + bb.limit());
                ByteBuffer a = ByteBuffer.wrap(new byte[]{1, 2, 3, 4});
                ByteBuffer b = ByteBuffer.wrap(new byte[]{1, 2, 5, 4});
                rec(sb, "cm", () -> Integer.signum(a.compareTo(b)) + "," + a.mismatch(b) + "," + a.mismatch(a.duplicate()));
                byte[] dst = new byte[3];
                a.get(1, dst, 0, 3);
                b.put(1, a, 0, 2);
                rec(sb, "bulk", () -> hex(dst) + "|" + hex(b.array()));
            }
            case 20 -> { // ByteBuffer.asIntBuffer in BIG_ENDIAN & LITTLE_ENDIAN
                ByteOrder ord = r.nextBool() ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN;
                ByteBuffer bb = ByteBuffer.allocate(24).order(ord);
                IntBuffer ib = bb.asIntBuffer();
                ib.put(0x01020304).put(1, -1).put(new int[]{10, 20, 30}, 1, 2);
                ib.position(4).put(99);
                ib.flip();
                int[] arr = new int[ib.remaining()];
                ib.get(arr);
                rec(sb, "ib", () -> ord + "|ord=" + ib.order() + "|arr=" + Arrays.toString(arr)
                        + "|raw=" + hex(bb.array()) + "|hasArr=" + ib.hasArray());
                IntBuffer ro = ib.rewind().asReadOnlyBuffer();
                rec(sb, "ro", () -> ro.isReadOnly() + "," + ib.equals(ro) + "," + ib.hashCode());
                rec(sb, "roPut", () -> ro.put(1));
            }
            case 21 -> { // ByteBuffer.asLongBuffer in BIG_ENDIAN & LITTLE_ENDIAN
                ByteOrder ord = r.nextBool() ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN;
                ByteBuffer bb = ByteBuffer.allocate(24).order(ord);
                LongBuffer lb = bb.asLongBuffer();
                lb.put(0x0102030405060708L).put(-1L).put(42L);
                lb.flip();
                long[] out = new long[3];
                lb.get(out);
                LongBuffer sl = lb.rewind().slice(1, 2);
                rec(sb, "lb", () -> ord + "|ord=" + lb.order() + "|out=" + Arrays.toString(out)
                        + "|sl=" + sl.get(0) + "," + sl.get(1) + "|raw=" + hex(bb.array()));
                LongBuffer wrap = LongBuffer.wrap(new long[]{10, 20, 30});
                rec(sb, "cmp", () -> Integer.signum(lb.compareTo(wrap)) + "," + lb.mismatch(wrap) + "," + wrap.hasArray());
            }
            case 22 -> { // ByteBuffer.asShortBuffer in BIG_ENDIAN & LITTLE_ENDIAN
                ByteOrder ord = r.nextBool() ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN;
                ByteBuffer bb = ByteBuffer.allocate(12).order(ord);
                ShortBuffer sbv = bb.asShortBuffer();
                sbv.put((short) 0x1234).put((short) -1).put(new short[]{10, 20, 30});
                sbv.flip();
                short[] out = new short[sbv.remaining()];
                sbv.get(out);
                rec(sb, "sb", () -> ord + "|ord=" + sbv.order() + "|out=" + Arrays.toString(out) + "|raw=" + hex(bb.array()));
                ShortBuffer dup = sbv.rewind().duplicate();
                dup.position(1).compact();
                rec(sb, "dup", () -> dup.position() + "," + dup.limit() + "," + sbv.get(0));
            }
            case 23 -> { // ByteBuffer.asCharBuffer + CharBuffer CharSequence/Appendable/Readable API
                ByteOrder ord = r.nextBool() ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN;
                ByteBuffer bb = ByteBuffer.allocate(16).order(ord);
                CharBuffer cb = bb.asCharBuffer();
                cb.put("Hi\u03A9!").append('X').append("0123", 1, 3);
                cb.flip();
                rec(sb, "cb", () -> ord + "|ord=" + cb.order() + "|str=" + cb.toString() + "|len=" + cb.length()
                        + "|emp=" + cb.isEmpty() + "|c2=" + (int) cb.charAt(2) + "|sub=" + cb.subSequence(1, 4)
                        + "|chars=" + cb.chars().boxed().toList() + "|raw=" + hex(bb.array()));
                CharBuffer dst = CharBuffer.allocate(4);
                int rd = cb.read(dst);
                dst.flip();
                rec(sb, "rd", () -> rd + ":" + dst + "|wrap=" + CharBuffer.wrap("hello", 1, 4));
            }
            case 24 -> { // ByteBuffer.asFloatBuffer & asDoubleBuffer in BIG_ENDIAN & LITTLE_ENDIAN
                ByteOrder ord = r.nextBool() ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN;
                ByteBuffer bb1 = ByteBuffer.allocate(16).order(ord);
                FloatBuffer fb = bb1.asFloatBuffer();
                fb.put(0.0f).put(-0.0f).put(1.5f).put(Float.NaN);
                fb.flip();
                rec(sb, "fb", () -> ord + "|ord=" + fb.order() + "|eqSelf=" + fb.equals(fb.duplicate())
                        + "|cmp=" + fb.compareTo(fb.duplicate()) + "|raw=" + hex(bb1.array()));
                ByteBuffer bb2 = ByteBuffer.allocate(24).order(ord);
                DoubleBuffer db = bb2.asDoubleBuffer();
                db.put(-0.0d).put(3.25d).put(Double.POSITIVE_INFINITY);
                db.flip();
                double[] da = new double[3];
                db.get(da);
                rec(sb, "db", () -> ord + "|ord=" + db.order() + "|da=" + Arrays.toString(da) + "|raw=" + hex(bb2.array()));
            }
            case 25 -> { // ByteBuffer & views exceptions (underflow, overflow, readOnly, invalidMark, bounds)
                ByteBuffer bb = ByteBuffer.allocate(4);
                bb.putInt(1);
                rec(sb, "ovf", () -> bb.put((byte) 1));
                bb.flip();
                bb.getInt();
                rec(sb, "unf", () -> bb.get());
                rec(sb, "mark", () -> ByteBuffer.allocate(4).reset());
                rec(sb, "negCap", () -> ByteBuffer.allocate(-1));
                rec(sb, "badPos", () -> bb.position(10));
                rec(sb, "badLim", () -> bb.limit(10));
                rec(sb, "badGet", () -> bb.get(-1));
                rec(sb, "badGetI", () -> bb.getInt(2));
                rec(sb, "roComp", () -> bb.asReadOnlyBuffer().compact());
                rec(sb, "roArr", () -> bb.asReadOnlyBuffer().array());
                rec(sb, "dirArr", () -> ByteBuffer.allocateDirect(4).array());
            }
            case 26 -> { // ByteBuffer alignmentOffset & alignedSlice (heap & direct)
                ByteBuffer bb = ByteBuffer.allocateDirect(32);
                int unit = r.pick(new Integer[]{1, 2, 4, 8});
                int idx = r.range(0, 15);
                int off = bb.alignmentOffset(idx, unit);
                ByteBuffer aligned = bb.position(idx).alignedSlice(unit);
                rec(sb, "al", () -> "u=" + unit + ",idx=" + idx + ",off=" + off
                        + "|remMod=" + (aligned.capacity() % unit) + "|valid=" + (off >= 0 && off < unit));
                rec(sb, "badU", () -> bb.alignmentOffset(0, 3));
                rec(sb, "badI", () -> bb.alignmentOffset(-1, 4));
            }
            case 27 -> { // MessageDigest MD5, SHA-1, SHA-256 in pieces, ByteBuffer, clone, reset, isEqual
                String algo = r.pick(new String[]{"MD5", "SHA-1", "SHA-256"});
                byte[] data = r.nextBytes(r.range(0, 90));
                MessageDigest md1 = MessageDigest.getInstance(algo);
                byte[] d1 = md1.digest(data);
                MessageDigest md2 = MessageDigest.getInstance(algo);
                int p1 = data.length / 3;
                int p2 = (2 * data.length) / 3;
                if (p1 > 0) {
                    md2.update(data[0]);
                    md2.update(data, 1, p1 - 1);
                }
                md2.update(Arrays.copyOfRange(data, p1, p2));
                MessageDigest cl = (MessageDigest) md2.clone();
                md2.update(ByteBuffer.wrap(data, p2, data.length - p2));
                cl.update(data, p2, data.length - p2);
                byte[] d2 = md2.digest();
                byte[] d3 = new byte[md2.getDigestLength() + 4];
                int n3 = cl.digest(d3, 2, md2.getDigestLength());
                rec(sb, "md", () -> md1.getAlgorithm() + ":" + md1.getDigestLength() + "|" + hex(d1)
                        + "|eq=" + MessageDigest.isEqual(d1, d2)
                        + "|cl=" + (n3 == d1.length && MessageDigest.isEqual(d1, Arrays.copyOfRange(d3, 2, 2 + n3))));
                md2.update((byte) 1);
                md2.reset();
                rec(sb, "rst", () -> MessageDigest.isEqual(md2.digest(), MessageDigest.getInstance(algo).digest()));
                rec(sb, "badAlg", () -> MessageDigest.getInstance("NO_SUCH_DIGEST"));
                rec(sb, "badBuf", () -> md2.digest(new byte[2], 0, 2));
            }
            case 28 -> { // HexFormat formatting & parsing byte arrays
                String delim = r.pick(new String[]{"", ":", ", "});
                String pre = r.pick(new String[]{"", "0x"});
                String suf = r.pick(new String[]{"", "h"});
                boolean upper = r.nextBool();
                HexFormat hfBase = HexFormat.ofDelimiter(delim).withPrefix(pre).withSuffix(suf);
                HexFormat hf = upper ? hfBase.withUpperCase() : hfBase.withLowerCase();
                byte[] data = r.nextBytes(r.range(0, 10));
                String s1 = hf.formatHex(data);
                StringBuilder app = new StringBuilder();
                hf.formatHex(app, data);
                byte[] p1 = hf.parseHex(s1);
                byte[] p2 = hf.parseHex(s1.toCharArray(), 0, s1.length());
                rec(sb, "hf", () -> hf.delimiter() + "|" + hf.prefix() + "|" + hf.suffix() + "|" + hf.isUpperCase()
                        + "|" + s1 + "|appEq=" + s1.equals(app.toString())
                        + "|rt=" + Arrays.equals(data, p1) + "," + Arrays.equals(data, p2));
                if (data.length >= 2) {
                    String sub = hf.formatHex(data, 1, data.length);
                    StringBuilder app2 = new StringBuilder();
                    hf.formatHex(app2, data, 1, data.length);
                    rec(sb, "sub", () -> sub + "|eq=" + sub.equals(app2.toString()));
                }
                rec(sb, "eq", () -> hf.equals(HexFormat.of().withDelimiter(delim).withPrefix(pre).withSuffix(suf)
                        .withUpperCase()) + "|" + hf.hashCode() + "|" + hf);
            }
            case 29 -> { // HexFormat primitive digits & static parse/check methods
                HexFormat hf = r.nextBool() ? HexFormat.of() : HexFormat.of().withUpperCase();
                byte bv = (byte) r.nextInt(256);
                char cv = (char) r.nextInt(65536);
                short sv = (short) r.nextInt(65536);
                int iv = r.range(-100000, 100000);
                long lv = r.nextLong();
                StringBuilder app = new StringBuilder();
                hf.toHexDigits(app, bv);
                rec(sb, "dig", () -> hf.toHighHexDigit(bv) + "" + hf.toLowHexDigit(bv) + "|" + app
                        + "|" + hf.toHexDigits(bv) + "|" + hf.toHexDigits(cv) + "|" + hf.toHexDigits(sv)
                        + "|" + hf.toHexDigits(iv) + "|" + hf.toHexDigits(lv) + "|" + hf.toHexDigits(lv, 6));
                String hexI = hf.toHexDigits(iv);
                String hexL = hf.toHexDigits(lv);
                rec(sb, "from", () -> HexFormat.isHexDigit('a') + "," + HexFormat.isHexDigit('G')
                        + "," + HexFormat.fromHexDigit('f') + "," + HexFormat.fromHexDigit('A')
                        + "," + (HexFormat.fromHexDigits(hexI) == iv)
                        + "," + (HexFormat.fromHexDigits("xx" + hexI + "yy", 2, 10) == iv)
                        + "," + (HexFormat.fromHexDigitsToLong(hexL) == lv)
                        + "," + (HexFormat.fromHexDigitsToLong("!" + hexL + "!", 1, 17) == lv));
                rec(sb, "bad1", () -> HexFormat.fromHexDigit('g'));
                rec(sb, "bad2", () -> HexFormat.fromHexDigits("123456789"));
                rec(sb, "bad3", () -> HexFormat.of().parseHex("abc"));
                rec(sb, "bad4", () -> HexFormat.ofDelimiter(":").parseHex("aa-bb"));
            }
            case 30 -> { // ByteBuffer slice/duplicate/view mutation sharing
                ByteBuffer bb = ByteBuffer.allocate(16).order(ByteOrder.BIG_ENDIAN);
                ByteBuffer sl = bb.position(4).limit(12).slice();
                IntBuffer ib = sl.order(ByteOrder.LITTLE_ENDIAN).asIntBuffer();
                ib.put(0, 0x11223344).put(1, 0x55667788);
                rec(sb, "raw", () -> hex(bb.array()));
                ByteBuffer dup = sl.duplicate();
                dup.put(0, (byte) 0xFF);
                rec(sb, "after", () -> Integer.toHexString(ib.get(0)) + "|" + hex(bb.array()));
            }
            case 31 -> { // ByteBuffer direct vs heap views in both orders
                ByteOrder ord = r.nextBool() ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN;
                ByteBuffer h = ByteBuffer.allocate(16).order(ord);
                ByteBuffer d = ByteBuffer.allocateDirect(16).order(ord);
                int iv = r.nextInt(1000000) - 500000;
                long lv = r.nextLong();
                h.putInt(iv).putLong(lv).putFloat(1.25f).flip();
                d.putInt(iv).putLong(lv).putFloat(1.25f).flip();
                rec(sb, "eq", () -> h.equals(d) + "," + (h.hashCode() == d.hashCode())
                        + "," + h.compareTo(d) + "," + h.mismatch(d)
                        + "," + h.asIntBuffer().equals(d.asIntBuffer())
                        + "," + h.asLongBuffer().equals(d.asLongBuffer()));
            }
            case 32 -> { // Primitive buffers standalone allocate/wrap/slice/put(Buffer)/compact/mismatch
                IntBuffer a = IntBuffer.allocate(6);
                a.put(new int[]{1, 2, 3, 4});
                a.flip();
                IntBuffer b = IntBuffer.wrap(new int[]{0, 1, 2, 9, 4, 0}, 1, 4);
                rec(sb, "ib", () -> a.arrayOffset() + "," + b.arrayOffset() + "|" + a.mismatch(b)
                        + "|" + Integer.signum(a.compareTo(b)));
                IntBuffer dst = IntBuffer.allocate(5);
                dst.put(a);
                dst.put(0, b, 2, 2);
                rec(sb, "dst", () -> Arrays.toString(dst.array()));
            }
            case 33 -> { // FloatBuffer & DoubleBuffer NaN and -0.0 equals/compareTo/mismatch
                FloatBuffer f1 = FloatBuffer.wrap(new float[]{-0.0f, Float.NaN});
                FloatBuffer f2 = FloatBuffer.wrap(new float[]{+0.0f, Float.NaN});
                DoubleBuffer d1 = DoubleBuffer.wrap(new double[]{-0.0d, Double.NaN});
                DoubleBuffer d2 = DoubleBuffer.wrap(new double[]{+0.0d, Double.NaN});
                rec(sb, "f", () -> f1.equals(f2) + "," + f1.compareTo(f2) + "," + f1.mismatch(f2));
                rec(sb, "d", () -> d1.equals(d2) + "," + d1.compareTo(d2) + "," + d1.mismatch(d2));
            }
            case 34 -> { // ByteBuffer byte[] signedness in compareTo & mismatch
                ByteBuffer a = ByteBuffer.wrap(new byte[]{(byte) 0x7F});
                ByteBuffer b = ByteBuffer.wrap(new byte[]{(byte) 0x80});
                rec(sb, "sgn", () -> Integer.signum(a.compareTo(b)) + "," + a.mismatch(b) + "," + a.equals(b));
            }
            case 35 -> { // BufferedInputStream mark invalidation when exceeding marklimit
                byte[] data = new byte[30];
                for (int i = 0; i < data.length; i++) data[i] = (byte) i;
                try (BufferedInputStream bis = new BufferedInputStream(new ByteArrayInputStream(data), 4)) {
                    bis.mark(4);
                    for (int i = 0; i < 4; i++) bis.read();
                    bis.reset();
                    rec(sb, "ok", () -> bis.read());
                    bis.mark(4);
                    for (int i = 0; i < 20; i++) bis.read();
                    rec(sb, "inv", () -> { bis.reset(); return "ok"; });
                }
            }
            case 36 -> { // BufferedReader mark/reset & empty/trailing newlines
                String s = r.pick(new String[]{"", "\n", "\r", "\r\n", "a\n\nb\r\n", "no-nl"});
                try (BufferedReader br = new BufferedReader(new StringReader(s), 4)) {
                    List<String> lines = new ArrayList<>();
                    String l;
                    while ((l = br.readLine()) != null) lines.add("<" + l + ">");
                    rec(sb, "l", () -> lines);
                }
            }
            case 37 -> { // UTF-16 BOM handling in OutputStreamWriter & InputStreamReader
                String s = "A\u00e9\u4e2d\uD83D\uDE00";
                for (Charset cs : new Charset[]{StandardCharsets.UTF_16, StandardCharsets.UTF_16BE, StandardCharsets.UTF_16LE}) {
                    ByteArrayOutputStream raw = new ByteArrayOutputStream();
                    try (OutputStreamWriter osw = new OutputStreamWriter(raw, cs)) {
                        osw.write(s);
                    }
                    byte[] bytes = raw.toByteArray();
                    try (InputStreamReader isr = new InputStreamReader(new ByteArrayInputStream(bytes), cs)) {
                        char[] buf = new char[16];
                        int rd = isr.read(buf);
                        rec(sb, cs.name(), () -> hex(bytes) + "|rt=" + new String(buf, 0, rd).equals(s));
                    }
                }
            }
            case 38 -> { // Deflater & Inflater with FULL_FLUSH and multi-chunk streaming
                byte[] p1 = "hello world hello world ".getBytes(StandardCharsets.US_ASCII);
                byte[] p2 = "second chunk second chunk".getBytes(StandardCharsets.US_ASCII);
                Deflater def = new Deflater();
                Inflater inf = new Inflater();
                try {
                    byte[] cbuf = new byte[512];
                    def.setInput(p1);
                    int c1 = def.deflate(cbuf, 0, cbuf.length, Deflater.FULL_FLUSH);
                    def.setInput(p2);
                    def.finish();
                    int c2 = def.deflate(cbuf, c1, cbuf.length - c1, Deflater.NO_FLUSH);
                    inf.setInput(cbuf, 0, c1 + c2);
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    byte[] ob = new byte[16];
                    while (!inf.finished()) {
                        int k = inf.inflate(ob, 0, ob.length);
                        if (k == 0 && inf.needsInput()) break;
                        out.write(ob, 0, k);
                    }
                    String res = out.toString(StandardCharsets.US_ASCII);
                    rec(sb, "ff", () -> res.equals(new String(p1, StandardCharsets.US_ASCII) + new String(p2, StandardCharsets.US_ASCII))
                            + "|in=" + def.getBytesRead() + "|out=" + inf.getBytesWritten());
                } finally {
                    def.end();
                    inf.end();
                }
            }
            case 39 -> { // GZIPInputStream concatenated GZIP members
                byte[] a = "first-member;".getBytes(StandardCharsets.US_ASCII);
                byte[] b = "second-member!".getBytes(StandardCharsets.US_ASCII);
                ByteArrayOutputStream cat = new ByteArrayOutputStream();
                try (GZIPOutputStream g1 = new GZIPOutputStream(cat)) { g1.write(a); }
                try (GZIPOutputStream g2 = new GZIPOutputStream(cat)) { g2.write(b); }
                try (GZIPInputStream gi = new GZIPInputStream(new ByteArrayInputStream(cat.toByteArray()))) {
                    rec(sb, "cat", () -> new String(gi.readAllBytes(), StandardCharsets.US_ASCII));
                }
            }
            case 40 -> { // MessageDigest empty & known-vector check for MD5, SHA-1, SHA-256
                String msg = r.pick(new String[]{"", "abc", "The quick brown fox jumps over the lazy dog"});
                byte[] bytes = msg.getBytes(StandardCharsets.UTF_8);
                for (String alg : new String[]{"MD5", "SHA-1", "SHA-256"}) {
                    rec(sb, alg, () -> hex(MessageDigest.getInstance(alg).digest(bytes)));
                }
            }
            case 41 -> { // HexFormat parseHex slice & odd/invalid/case-insensitive
                HexFormat hf = HexFormat.ofDelimiter("-").withPrefix("<").withSuffix(">");
                String txt = "XXX<0a>-<FF>-<1b>YYY";
                byte[] b1 = hf.parseHex(txt, 3, txt.length() - 3);
                byte[] b2 = hf.parseHex(txt.toCharArray(), 3, txt.length() - 3);
                rec(sb, "ok", () -> hex(b1) + "|eq=" + Arrays.equals(b1, b2));
                rec(sb, "empty", () -> hf.parseHex("").length + "|" + hf.formatHex(new byte[0]));
                rec(sb, "badPre", () -> hf.parseHex("[0a]"));
                rec(sb, "badRng", () -> hf.parseHex(txt, 5, 2));
            }
            case 42 -> { // DataOutputStream & DataInputStream special floats/doubles (NaN, Inf, -0.0)
                ByteArrayOutputStream raw = new ByteArrayOutputStream();
                try (DataOutputStream dos = new DataOutputStream(raw)) {
                    dos.writeFloat(Float.NaN);
                    dos.writeFloat(Float.POSITIVE_INFINITY);
                    dos.writeFloat(-0.0f);
                    dos.writeDouble(Double.NaN);
                    dos.writeDouble(Double.NEGATIVE_INFINITY);
                    dos.writeDouble(-0.0d);
                }
                try (DataInputStream dis = new DataInputStream(new ByteArrayInputStream(raw.toByteArray()))) {
                    rec(sb, "f", () -> Float.isNaN(dis.readFloat()) + "," + dis.readFloat()
                            + "," + Integer.toHexString(Float.floatToIntBits(dis.readFloat())));
                    rec(sb, "d", () -> Double.isNaN(dis.readDouble()) + "," + dis.readDouble()
                            + "," + Long.toHexString(Double.doubleToLongBits(dis.readDouble())));
                }
            }
            case 43 -> { // LineNumberReader CR/LF edge cases with single-char read
                String src = "a\r\nb\rc\n";
                try (LineNumberReader lnr = new LineNumberReader(new StringReader(src))) {
                    StringBuilder log = new StringBuilder();
                    int ch;
                    while ((ch = lnr.read()) != -1) {
                        log.append(ch).append('@').append(lnr.getLineNumber()).append(',');
                    }
                    rec(sb, "seq", () -> log.toString());
                }
            }
            case 44 -> { // PushbackReader default 1-char buffer constructor & bulk read interleaving
                try (PushbackReader pr = new PushbackReader(new StringReader("hello"))) {
                    int c = pr.read();
                    pr.unread(c);
                    rec(sb, "ov", () -> { pr.unread('!'); return "ok"; });
                    char[] b = new char[5];
                    int n1 = pr.read(b, 0, 5);
                    rec(sb, "rd", () -> n1 + ":" + new String(b));
                }
            }
            case 45 -> { // CharBuffer bulk put(String, start, end), get(idx, char[]), put(idx, char[])
                CharBuffer cb = CharBuffer.allocate(10);
                cb.put("0123456789", 2, 7);
                cb.put(0, new char[]{'A', 'B'});
                char[] out = new char[3];
                cb.get(1, out);
                cb.flip();
                rec(sb, "cb", () -> cb.toString() + "|out=" + new String(out));
            }
            case 46 -> { // ByteBuffer put(ByteBuffer) overlapping/same-buffer & empty transfers
                ByteBuffer bb = ByteBuffer.wrap(new byte[]{1, 2, 3, 4, 5, 6});
                rec(sb, "self", () -> bb.put(bb));
                ByteBuffer src = ByteBuffer.wrap(new byte[]{9, 8});
                bb.position(2);
                bb.put(src);
                rec(sb, "after", () -> hex(bb.array()) + "|p=" + bb.position() + "," + src.position());
                ByteBuffer src2 = ByteBuffer.wrap(new byte[]{1, 2, 3, 4, 5, 6, 7});
                rec(sb, "ovf", () -> bb.put(src2));
            }
            case 47 -> { // CRC32 & Adler32 known vectors ("123456789") & empty
                byte[] vec = "123456789".getBytes(StandardCharsets.US_ASCII);
                CRC32 c = new CRC32();
                c.update(vec);
                Adler32 a = new Adler32();
                a.update(vec);
                rec(sb, "vec", () -> Long.toHexString(c.getValue()) + "|" + Long.toHexString(a.getValue()));
            }
            case 48 -> { // SequenceInputStream close closes remaining streams & empty enumeration
                try (SequenceInputStream empty = new SequenceInputStream(Collections.emptyEnumeration())) {
                    rec(sb, "emp", () -> empty.available() + "," + empty.read());
                }
                int[] closed = {0};
                InputStream s1 = new ByteArrayInputStream(new byte[]{1}) {
                    @Override public void close() { closed[0] |= 1; }
                };
                InputStream s2 = new ByteArrayInputStream(new byte[]{2}) {
                    @Override public void close() { closed[0] |= 2; }
                };
                SequenceInputStream sis = new SequenceInputStream(s1, s2);
                sis.close();
                rec(sb, "cls", () -> closed[0] + "|after=" + sis.read());
            }
            default -> { // case 49: Null & bounds handling across Streams2 classes
                rec(sb, "n1", () -> new StringReader(null));
                rec(sb, "n2", () -> ByteBuffer.wrap(null));
                rec(sb, "n3", () -> MessageDigest.getInstance(null));
                rec(sb, "n4", () -> HexFormat.of().formatHex((byte[]) null));
                rec(sb, "n5", () -> HexFormat.of().parseHex((CharSequence) null));
                rec(sb, "n6", () -> new ByteArrayInputStream(new byte[4]).read(null, 0, 1));
                rec(sb, "n7", () -> { new DataOutputStream(new ByteArrayOutputStream()).writeUTF(null); return "ok"; });
                rec(sb, "n8", () -> { new CRC32().update((byte[]) null, 0, 1); return "ok"; });
            }
        }
        } catch (Throwable t) {
            sb.append("EXC:").append(t.getClass().getSimpleName()).append('\n');
        }
        return sb.toString();
    }
}
