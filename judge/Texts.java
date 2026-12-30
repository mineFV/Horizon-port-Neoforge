package judge;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.text.ChoiceFormat;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.FieldPosition;
import java.text.Format;
import java.text.MessageFormat;
import java.text.ParseException;
import java.text.ParsePosition;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Formattable;
import java.util.FormattableFlags;
import java.util.Formatter;
import java.util.IllegalFormatConversionException;
import java.util.List;
import java.util.Locale;
import java.util.MissingFormatArgumentException;
import java.util.Properties;
import java.util.Scanner;
import java.util.StringJoiner;
import java.util.UnknownFormatConversionException;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class Texts {
    private static final int KINDS = 48;

    private Texts() {}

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
            if (t instanceof URISyntaxException use) {
                sb.append('[').append(use.getIndex()).append(']');
            } else if (t instanceof ParseException pe) {
                sb.append('[').append(pe.getErrorOffset()).append(']');
            } else if (t instanceof MissingFormatArgumentException mfa) {
                sb.append('[').append(mfa.getFormatSpecifier()).append(']');
            } else if (t instanceof IllegalFormatConversionException ifc) {
                sb.append('[').append(ifc.getConversion()).append(']');
            } else if (t instanceof UnknownFormatConversionException ufc) {
                sb.append('[').append(ufc.getConversion()).append(']');
            }
        }
        sb.append('\n');
    }

    private static final class CustomFormattable implements Formattable {
        private final String text;

        CustomFormattable(String text) {
            this.text = text;
        }

        @Override
        public void formatTo(Formatter formatter, int flags, int width, int precision) {
            String s = text;
            if ((flags & FormattableFlags.ALTERNATE) != 0) s = "<" + s + ">";
            if ((flags & FormattableFlags.UPPERCASE) != 0) s = s.toUpperCase(Locale.ROOT);
            if (precision >= 0 && precision < s.length()) s = s.substring(0, precision);
            if (width > s.length()) {
                String pad = ".".repeat(width - s.length());
                s = (flags & FormattableFlags.LEFT_JUSTIFY) != 0 ? s + pad : pad + s;
            }
            formatter.format(Locale.ROOT, "%s", s);
        }
    }

    private static String normNL(String s) {
        return s.replace("\r\n", "\n");
    }

    public static String run(int n) {
        Rng r = new Rng(n);
        StringBuilder sb = new StringBuilder(1024);
        int kind = Math.floorMod(n, KINDS);
        sb.append("k=").append(kind).append('\n');

        try {
        switch (kind) {
            case 0 -> { // String.format & Formatter: texts %s/%S, booleans %b/%B, hashes %h/%H, %%, %n
                String str = r.pick(new String[]{"", "abc", "Hello World", "caf\u00e9", null});
                Object bArg = r.pick(new Object[]{Boolean.TRUE, Boolean.FALSE, null, "x", 0});
                Object hArg = r.pick(new Object[]{null, "abc", Integer.valueOf(42), Boolean.TRUE});
                rec(sb, "s", () -> String.format(Locale.ROOT, "[%s][%S][%8s][%-8s][%.3s][%8.3s]", str, str, str, str, str, str));
                rec(sb, "b", () -> String.format(Locale.ROOT, "[%b][%B][%6b][%-6.2B]", bArg, bArg, bArg, bArg));
                rec(sb, "h", () -> String.format(Locale.ROOT, "[%h][%H][%10h][%-10.4H]", hArg, hArg, hArg, hArg));
                rec(sb, "pn", () -> String.format(Locale.ROOT, "100%%") + "|nl="
                        + String.format(Locale.ROOT, "A%nB").equals("A" + System.lineSeparator() + "B"));
                rec(sb, "formattable", () -> {
                    CustomFormattable cf = new CustomFormattable("AbCdEf");
                    return String.format(Locale.ROOT, "%s|%#S|%10s|%-10.4s|%#12.5S", cf, cf, cf, cf, cf);
                });
            }
            case 1 -> { // String.format: integers %d, %o, %x, %X with all flags
                long v = r.pick(new Long[]{0L, 1L, -1L, 42L, -42L, 1234567L, -1234567L, (long) Integer.MIN_VALUE, Long.MAX_VALUE});
                rec(sb, "d", () -> String.format(Locale.ROOT, "%d|% d|%+d|%(d|%,d|%08d|%-8d|%+,012d", v, v, v, v, v, v, v, v));
                rec(sb, "ox", () -> String.format(Locale.ROOT, "%o|%#o|%x|%#x|%X|%#X|%08x|%-8X", v, v, v, v, v, v, v, v));
                rec(sb, "neg32", () -> String.format(Locale.ROOT, "%o|%x|%X", -1, -1, -1));
                rec(sb, "null", () -> String.format(Locale.ROOT, "%d|%o|%x", null, null, null));
            }
            case 2 -> { // String.format: floats %f, %e, %E, %g, %G, %a, %A with all flags & specials
                double v = r.pick(new Double[]{0.0, -0.0, 1.0, -1.5, 12345.6789, -0.00001234, 1e12, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY});
                rec(sb, "f", () -> String.format(Locale.ROOT, "%f|%.2f|%#010.0f|%+,12.3f|%(10.2f|%-10.2f|% .2f", v, v, v, v, v, v, v));
                rec(sb, "e", () -> String.format(Locale.ROOT, "%e|%.2E|%#.0e|%+.3e|%(e", v, v, v, v, v));
                rec(sb, "g", () -> String.format(Locale.ROOT, "%g|%.3g|%.4G|%+.2g", v, v, v, v));
                rec(sb, "a", () -> String.format(Locale.ROOT, "%a|%.3a|%A|%+.2A", v, v, v, v));
            }
            case 3 -> { // String.format: characters %c/%C, argument indexing 1$, <
                int cp = r.pick(new Integer[]{(int) 'a', (int) 'Z', (int) '0', 0x00E9, 0x1F600});
                rec(sb, "c", () -> String.format(Locale.ROOT, "[%c][%C][%4c][%-4C]", cp, cp, cp, cp));
                rec(sb, "nullC", () -> String.format(Locale.ROOT, "[%c][%C]", null, null));
                rec(sb, "idx", () -> String.format(Locale.ROOT, "%3$s-%1$d-%<04x-%2$b-%s", 255, true, "end"));
                rec(sb, "badCp", () -> String.format(Locale.ROOT, "%c", 0x110000));
            }
            case 4 -> { // Formatter constructors (Appendable, OutputStream, Locale), methods, close
                StringBuilder target = new StringBuilder("init:");
                try (Formatter fmt = new Formatter(target, Locale.ROOT)) {
                    fmt.format("x=%d", r.range(-50, 50));
                    fmt.format(Locale.ENGLISH, " y=%.2f", 1.25);
                    fmt.flush();
                    rec(sb, "app", () -> fmt.locale() + "|" + (fmt.out() == target) + "|" + fmt.ioException() + "|" + fmt);
                }
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                try (Formatter fmt2 = new Formatter(baos, StandardCharsets.UTF_8, Locale.ROOT)) {
                    fmt2.format("caf\u00e9:%d", 7);
                    fmt2.flush();
                }
                ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
                try (Formatter fmt3 = new Formatter(baos2, "ISO-8859-1", Locale.ROOT)) {
                    fmt3.format("ok:%x", 0xAB);
                    fmt3.flush();
                }
                try (Formatter fmt4 = new Formatter(Locale.ROOT)) {
                    fmt4.format("plain:%s", "hi");
                    rec(sb, "loc", () -> fmt4.toString() + "|" + baos.toString(StandardCharsets.UTF_8)
                            + "|" + baos2.toString(StandardCharsets.ISO_8859_1));
                }
                Formatter closed = new Formatter(Locale.ROOT);
                closed.close();
                rec(sb, "closed", () -> closed.format("%d", 1));
            }
            case 5 -> { // Formatter wrong format strings & exceptions
                rec(sb, "unkConv", () -> String.format(Locale.ROOT, "%q", 1));
                rec(sb, "badConv", () -> String.format(Locale.ROOT, "%d", "abc"));
                rec(sb, "badConvF", () -> String.format(Locale.ROOT, "%f", 42));
                rec(sb, "mismatch", () -> String.format(Locale.ROOT, "%+s", "a"));
                rec(sb, "dupFlag", () -> String.format(Locale.ROOT, "%--5s", "a"));
                rec(sb, "badFlags", () -> String.format(Locale.ROOT, "%-+5d", 1));
                rec(sb, "badPrec", () -> String.format(Locale.ROOT, "%.2d", 1));
                rec(sb, "badWidth", () -> String.format(Locale.ROOT, "%5n"));
                rec(sb, "missArg", () -> String.format(Locale.ROOT, "%s %s", "one"));
                rec(sb, "missArg2", () -> String.format(Locale.ROOT, "%<s", "one"));
                rec(sb, "missW", () -> String.format(Locale.ROOT, "%-d", 1));
                rec(sb, "pctW", () -> String.format(Locale.ROOT, "%5%"));
            }
            case 6 -> { // MessageFormat formatting: strings, numbers, choices, quoting
                int cnt = r.pick(new Integer[]{-1, 0, 1, 2, 5, 1000});
                double amt = r.range(-500, 500) / 4.0;
                MessageFormat mf = new MessageFormat(
                        "Item ''{0}'': {1,choice,-1#neg|0#none|1#one|1<{1,number,integer} items}, val={2,number,#0.00}",
                        Locale.ROOT);
                rec(sb, "fmt", () -> mf.format(new Object[]{"box", cnt, amt}));
                rec(sb, "stat", () -> MessageFormat.format("{1}+{0}={0}{1}", "A", "B"));
                rec(sb, "pat", () -> mf.toPattern() + "|loc=" + mf.getLocale());
                StringBuffer buf = new StringBuffer("P:");
                FieldPosition fp = new FieldPosition(MessageFormat.Field.ARGUMENT);
                mf.format((Object) new Object[]{"x", cnt, amt}, buf, fp);
                StringBuffer buf2 = new StringBuffer();
                mf.format(new Object[]{"x", cnt, amt}, buf2, new FieldPosition(0));
                rec(sb, "fp", () -> buf + "|" + fp.getBeginIndex() + "," + fp.getEndIndex() + "|eq=" + buf.toString().endsWith(buf2.toString()));
                rec(sb, "aci", () -> mf.formatToCharacterIterator(new Object[]{"x", cnt, amt}).getEndIndex());
            }
            case 7 -> { // MessageFormat parse, setFormats, clone, equals, hashCode, wrong patterns
                MessageFormat mf = new MessageFormat("a={0} b={1,number,integer}", Locale.ROOT);
                rec(sb, "p1", () -> Arrays.toString(mf.parse("a=hello b=42")));
                rec(sb, "p2", () -> {
                    ParsePosition pp = new ParsePosition(2);
                    Object[] res = mf.parse("XXa=hi b=99!", pp);
                    return Arrays.toString(res) + "@" + pp.getIndex() + "," + pp.getErrorIndex();
                });
                rec(sb, "po", () -> {
                    ParsePosition pp = new ParsePosition(0);
                    Object res = mf.parseObject("a=ok b=7", pp);
                    return Arrays.toString((Object[]) res) + "@" + pp.getIndex();
                });
                MessageFormat mf2 = (MessageFormat) mf.clone();
                rec(sb, "eq", () -> mf.equals(mf2) + "," + (mf.hashCode() == mf2.hashCode()));
                mf2.setLocale(Locale.ENGLISH);
                mf2.applyPattern("{0}::{1}");
                DecimalFormat df = new DecimalFormat("000", DecimalFormatSymbols.getInstance(Locale.ROOT));
                mf2.setFormat(0, df);
                mf2.setFormatByArgumentIndex(1, new ChoiceFormat("0#no|1#yes"));
                rec(sb, "cust", () -> mf2.format(new Object[]{7, 1}) + "|cnt=" + mf2.getFormats().length
                        + "," + mf2.getFormatsByArgumentIndex().length);
                mf2.setFormats(new Format[]{df, null});
                mf2.setFormatsByArgumentIndex(new Format[]{df, df});
                rec(sb, "cust2", () -> mf2.format(new Object[]{5, 9}));
                rec(sb, "bad1", () -> new MessageFormat("{0", Locale.ROOT));
                rec(sb, "bad2", () -> new MessageFormat("{abc}", Locale.ROOT));
                rec(sb, "badP", () -> mf.parse("wrong"));
            }
            case 8 -> { // Scanner basic tokens, lines, delimiters, radix, locale
                String text = "alpha  beta\tgamma\n10 20 ff\r\nlast line";
                try (Scanner sc = new Scanner(text).useLocale(Locale.ROOT)) {
                    rec(sb, "cfg", () -> sc.delimiter() + "|" + sc.locale() + "|" + sc.radix() + "|" + sc.ioException());
                    rec(sb, "tok", () -> sc.hasNext() + ":" + sc.next() + "," + sc.hasNext(Pattern.compile("b.*"))
                            + ":" + sc.next(Pattern.compile("b.*"))
                            + "," + sc.hasNext("g.*") + ":" + sc.next("gamma"));
                    sc.useRadix(16);
                    rec(sb, "rad", () -> sc.radix() + ":" + sc.nextInt() + "," + sc.nextInt(10) + "," + sc.nextInt());
                    rec(sb, "ln", () -> sc.nextLine() + "|" + sc.hasNextLine() + ":" + sc.nextLine());
                }
                try (Scanner sc2 = new Scanner("a,b,,c").useLocale(Locale.ROOT).useDelimiter(",")) {
                    List<String> list = sc2.tokens().toList();
                    rec(sb, "csv", () -> list);
                }
            }
            case 9 -> { // Scanner all primitive & BigInteger/BigDecimal next/hasNext methods
                String data = "true 127 1f -32768 ff 123456 1a 9999999999 7f 3.5 -2.25 12345678901234567890 ff 12.340";
                try (Scanner sc = new Scanner(data).useLocale(Locale.ROOT)) {
                    rec(sb, "bool", () -> sc.hasNextBoolean() + ":" + sc.nextBoolean());
                    rec(sb, "byte", () -> sc.hasNextByte() + ":" + sc.nextByte() + "|" + sc.hasNextByte(16) + ":" + sc.nextByte(16));
                    rec(sb, "short", () -> sc.hasNextShort() + ":" + sc.nextShort() + "|" + sc.hasNextShort(16) + ":" + sc.nextShort(16));
                    rec(sb, "int", () -> sc.hasNextInt() + ":" + sc.nextInt() + "|" + sc.hasNextInt(16) + ":" + sc.nextInt(16));
                    rec(sb, "long", () -> sc.hasNextLong() + ":" + sc.nextLong() + "|" + sc.hasNextLong(16) + ":" + sc.nextLong(16));
                    rec(sb, "fp", () -> sc.hasNextFloat() + ":" + sc.nextFloat() + "|" + sc.hasNextDouble() + ":" + sc.nextDouble());
                    rec(sb, "bi", () -> sc.hasNextBigInteger() + ":" + sc.nextBigInteger() + "|" + sc.hasNextBigInteger(16) + ":" + sc.nextBigInteger(16));
                    rec(sb, "bd", () -> sc.hasNextBigDecimal() + ":" + sc.nextBigDecimal());
                    rec(sb, "end", () -> sc.hasNext() + "|" + sc.hasNextInt());
                }
            }
            case 10 -> { // Scanner findInLine, findWithinHorizon, skip, match, findAll, reset, constructors
                String src = "key1=10;key2=20\nkey3=30";
                try (Scanner sc = new Scanner(new StringReader(src)).useLocale(Locale.ROOT)) {
                    String f1 = sc.findInLine("key(\\d)=(\\d+)");
                    MatchResult m1 = sc.match();
                    rec(sb, "fil", () -> f1 + "|g=" + m1.group(1) + "," + m1.group(2) + "|" + m1.start() + ".." + m1.end());
                    sc.skip(";");
                    rec(sb, "filP", () -> sc.findInLine(Pattern.compile("key2=\\d+")));
                    sc.skip(Pattern.compile("\\R"));
                    rec(sb, "fwh", () -> sc.findWithinHorizon("key\\d=\\d+", 20));
                }
                try (Scanner sc = new Scanner(new ByteArrayInputStream("aa1 bb2 cc3".getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8)
                        .useLocale(Locale.ROOT)) {
                    rec(sb, "fa1", () -> sc.findAll("[a-z]+(\\d)").map(MatchResult::group).toList());
                }
                try (Scanner sc = new Scanner(new ByteArrayInputStream("x1 y2".getBytes(StandardCharsets.UTF_8)), "UTF-8")
                        .useLocale(Locale.ROOT)) {
                    rec(sb, "fa2", () -> sc.findAll(Pattern.compile("[xy]\\d")).map(MatchResult::group).toList());
                }
                try (Scanner sc = new Scanner(Channels.newChannel(new ByteArrayInputStream("p q".getBytes(StandardCharsets.UTF_8))), StandardCharsets.UTF_8)
                        .useLocale(Locale.ROOT)) {
                    sc.useDelimiter(Pattern.compile(" ")).useRadix(16);
                    sc.reset().useLocale(Locale.ROOT);
                    rec(sb, "rst", () -> sc.radix() + "|" + sc.findWithinHorizon(Pattern.compile("p"), 5));
                }
            }
            case 11 -> { // Scanner exceptions (InputMismatch, NoSuchElement, IllegalState, remove, bad radix)
                try (Scanner sc = new Scanner("abc 999").useLocale(Locale.ROOT)) {
                    rec(sb, "imm", () -> sc.nextInt());
                    rec(sb, "rem", () -> { sc.remove(); return "ok"; });
                    rec(sb, "badRad", () -> sc.useRadix(1));
                    rec(sb, "badHor", () -> sc.findWithinHorizon("a", -1));
                    sc.next();
                    sc.nextInt();
                    rec(sb, "nse", () -> sc.next());
                }
                Scanner closed = new Scanner("hi").useLocale(Locale.ROOT);
                closed.close();
                rec(sb, "closed", () -> closed.hasNext());
                rec(sb, "noMatch", () -> new Scanner("hi").useLocale(Locale.ROOT).match());
            }
            case 12 -> { // Properties load (Reader & InputStream), escapes, comments, continuations
                String propText = "# comment\n! bang\nk1 = v1\nk2: v2\nk3 v3\n"
                        + "k4 = line1 \\\n   line2\n"
                        + "k\\=5 = \\u0041\\n\\t\\\\end\n"
                        + "empty=\n";
                Properties p1 = new Properties();
                p1.load(new StringReader(propText));
                Properties p2 = new Properties();
                p2.load(new ByteArrayInputStream(propText.getBytes(StandardCharsets.ISO_8859_1)));
                rec(sb, "eq", () -> p1.equals(p2) + "," + (p1.hashCode() == p2.hashCode()) + ",sz=" + p1.size());
                List<String> keys = new ArrayList<>(p1.stringPropertyNames());
                Collections.sort(keys);
                rec(sb, "keys", () -> keys);
                for (String k : keys) {
                    rec(sb, "v_" + k, () -> p1.getProperty(k).replace("\n", "\\n").replace("\t", "\\t"));
                }
            }
            case 13 -> { // Properties defaults, setProperty, getProperty, store roundtrip (Writer & OutputStream), list
                Properties def = new Properties();
                def.setProperty("d1", "fromDef");
                def.setProperty("shared", "defVal");
                Properties p = new Properties(def);
                p.setProperty("shared", "ownVal");
                p.setProperty("a=" + r.range(1, 9), "val\nwith:specials\\" + r.range(1, 9));
                rec(sb, "get", () -> p.getProperty("d1") + "|" + p.getProperty("shared")
                        + "|" + p.getProperty("missing") + "|" + p.getProperty("missing", "fb"));
                List<String> pnames = new ArrayList<>();
                Enumeration<?> en = p.propertyNames();
                while (en.hasMoreElements()) pnames.add(String.valueOf(en.nextElement()));
                Collections.sort(pnames);
                rec(sb, "pn", () -> pnames);
                StringWriter sw = new StringWriter();
                p.store(sw, "hdr");
                Properties rt1 = new Properties();
                rt1.load(new StringReader(sw.toString()));
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                p.store(baos, null);
                Properties rt2 = new Properties();
                rt2.load(new ByteArrayInputStream(baos.toByteArray()));
                rec(sb, "rt", () -> rt1.equals(rt2) + "|sz=" + rt1.size() + "|own=" + rt1.getProperty("shared") + "|d1=" + rt1.getProperty("d1"));
                StringWriter lw = new StringWriter();
                p.list(new PrintWriter(lw));
                List<String> lLines = new ArrayList<>(Arrays.asList(normNL(lw.toString()).split("\n")));
                Collections.sort(lLines);
                ByteArrayOutputStream lps = new ByteArrayOutputStream();
                p.list(new PrintStream(lps, true, StandardCharsets.UTF_8));
                rec(sb, "list", () -> lLines + "|psLen=" + normNL(lps.toString(StandardCharsets.UTF_8)).length());
            }
            case 14 -> { // Properties XML storeToXML / loadFromXML & invalid XML
                Properties p = new Properties(4);
                p.setProperty("k1", "hello & <world> \u00e9");
                p.setProperty("k2", "v" + r.range(1, 100));
                ByteArrayOutputStream b1 = new ByteArrayOutputStream();
                p.storeToXML(b1, "c1");
                ByteArrayOutputStream b2 = new ByteArrayOutputStream();
                p.storeToXML(b2, "c2", "UTF-8");
                ByteArrayOutputStream b3 = new ByteArrayOutputStream();
                p.storeToXML(b3, null, StandardCharsets.UTF_8);
                Properties r1 = new Properties();
                r1.loadFromXML(new ByteArrayInputStream(b1.toByteArray()));
                Properties r2 = new Properties();
                r2.loadFromXML(new ByteArrayInputStream(b2.toByteArray()));
                Properties r3 = new Properties();
                r3.loadFromXML(new ByteArrayInputStream(b3.toByteArray()));
                rec(sb, "xml", () -> r1.equals(p) + "," + r2.equals(p) + "," + r3.equals(p)
                        + "|" + r1.getProperty("k1") + "|" + r1.getProperty("k2"));
                rec(sb, "badXml", () -> {
                    new Properties().loadFromXML(new ByteArrayInputStream("<not-props/>".getBytes(StandardCharsets.UTF_8)));
                    return "ok";
                });
            }
            case 15 -> { // Properties Map/Hashtable methods & null checks
                Properties p = new Properties();
                p.put("a", "1");
                p.putIfAbsent("a", "2");
                p.putIfAbsent("b", "2");
                p.replace("b", "2", "20");
                p.replace("b", "21");
                p.computeIfAbsent("c", k -> "3");
                p.computeIfPresent("c", (k, v) -> v + "!");
                p.compute("d", (k, v) -> "4");
                p.merge("d", "5", (o, nv) -> o + "+" + nv);
                rec(sb, "ops", () -> p.size() + "," + p.isEmpty() + "," + p.contains("1") + "," + p.containsValue("21")
                        + "," + p.containsKey("c") + "," + p.get("c") + "," + p.getOrDefault("z", "def") + "," + p.get("d"));
                Properties cl = (Properties) p.clone();
                rec(sb, "cl", () -> cl.equals(p) + "," + cl.remove("a", "wrong") + "," + cl.remove("a", "1")
                        + "," + cl.remove("b") + "," + cl.size());
                cl.replaceAll((k, v) -> v + "_");
                cl.putAll(java.util.Map.of("m", "9"));
                int kCnt = 0;
                for (Enumeration<Object> ke = cl.keys(); ke.hasMoreElements(); ke.nextElement()) kCnt++;
                int eCnt = 0;
                for (Enumeration<Object> ee = cl.elements(); ee.hasMoreElements(); ee.nextElement()) eCnt++;
                int kcF = kCnt, ecF = eCnt;
                List<String> fe = new ArrayList<>();
                cl.forEach((k, v) -> fe.add(k + "=" + v));
                Collections.sort(fe);
                rec(sb, "fe", () -> fe + "|cnts=" + kcF + "," + ecF + "," + cl.keySet().size() + "," + cl.values().size() + "," + cl.entrySet().size());
                cl.clear();
                rec(sb, "clr", () -> cl.isEmpty() + "," + cl.size());
                rec(sb, "npe", () -> p.put(null, "x"));
                rec(sb, "npe2", () -> p.put("x", null));
            }
            case 16 -> { // StringJoiner full API & edge cases
                String delim = r.pick(new String[]{"", ",", " | ", "-"});
                String pre = r.pick(new String[]{"", "[", "<<"});
                String suf = r.pick(new String[]{"", "]", ">>"});
                StringJoiner sj = new StringJoiner(delim, pre, suf);
                rec(sb, "empty0", () -> sj.length() + ":" + sj);
                sj.setEmptyValue("EMPTY");
                rec(sb, "empty1", () -> sj.length() + ":" + sj);
                int cnt = r.range(0, 4);
                for (int i = 0; i < cnt; i++) {
                    sj.add(i == 2 ? null : "e" + i);
                }
                rec(sb, "filled", () -> sj.length() + ":" + sj);
                StringJoiner sj2 = new StringJoiner(":", "(", ")");
                sj2.add("x").add("y");
                sj.merge(sj2);
                sj.merge(new StringJoiner(delim));
                rec(sb, "merged", () -> sj.length() + ":" + sj);
                rec(sb, "simple", () -> new StringJoiner("/").add("a").add("").add("b").toString());
                rec(sb, "n1", () -> new StringJoiner(null));
                rec(sb, "n2", () -> sj.setEmptyValue(null));
                rec(sb, "n3", () -> sj.merge(null));
            }
            case 17 -> { // Base64 Basic encoder & decoder (all overloads + padding/no-padding)
                byte[] data = r.nextBytes(r.pick(new Integer[]{0, 1, 2, 3, 4, 5, 16, 33}));
                Base64.Encoder enc = Base64.getEncoder();
                Base64.Decoder dec = Base64.getDecoder();
                String s = enc.encodeToString(data);
                byte[] eb = enc.encode(data);
                byte[] dst = new byte[eb.length + 2];
                int n1 = enc.encode(data, dst);
                ByteBuffer bbOut = enc.encode(ByteBuffer.wrap(data));
                String np = enc.withoutPadding().encodeToString(data);
                rec(sb, "enc", () -> s + "|np=" + np + "|n1=" + n1 + "|bbLen=" + bbOut.remaining());
                byte[] d1 = dec.decode(s);
                byte[] d2 = dec.decode(eb);
                byte[] d3 = dec.decode(np);
                byte[] dDst = new byte[data.length + 2];
                int n2 = dec.decode(eb, dDst);
                ByteBuffer dBB = dec.decode(bbOut);
                byte[] d4 = new byte[dBB.remaining()];
                dBB.get(d4);
                rec(sb, "dec", () -> Arrays.equals(data, d1) + "," + Arrays.equals(data, d2)
                        + "," + Arrays.equals(data, d3) + "," + (n2 == data.length) + "," + Arrays.equals(data, d4));
            }
            case 18 -> { // Base64 URL & MIME encoders/decoders (incl. custom lineLength & separator)
                byte[] data = r.nextBytes(r.pick(new Integer[]{0, 1, 2, 3, 57, 60, 80}));
                String url = Base64.getUrlEncoder().encodeToString(data);
                String urlNp = Base64.getUrlEncoder().withoutPadding().encodeToString(data);
                byte[] urlDec = Base64.getUrlDecoder().decode(url);
                byte[] urlDecNp = Base64.getUrlDecoder().decode(urlNp);
                String mime = Base64.getMimeEncoder().encodeToString(data);
                byte[] mimeDec = Base64.getMimeDecoder().decode(mime);
                Base64.Encoder customMime = Base64.getMimeEncoder(12, new byte[]{'\n'});
                String cm = customMime.encodeToString(data);
                byte[] cmDec = Base64.getMimeDecoder().decode(cm);
                rec(sb, "url", () -> (url.length() <= 60 ? url : url.substring(0, 60))
                        + "|rt=" + Arrays.equals(data, urlDec) + "," + Arrays.equals(data, urlDecNp));
                rec(sb, "mime", () -> "len=" + mime.length() + "|rt=" + Arrays.equals(data, mimeDec)
                        + "|cmLines=" + cm.split("\n", -1).length + "|cmRt=" + Arrays.equals(data, cmDec));
                rec(sb, "badSep", () -> Base64.getMimeEncoder(8, new byte[]{'A'}));
            }
            case 19 -> { // Base64 streams (wrap OutputStream & InputStream) & bad inputs
                byte[] data = r.nextBytes(r.range(0, 90));
                for (int mode = 0; mode < 3; mode++) {
                    Base64.Encoder enc = mode == 0 ? Base64.getEncoder()
                            : mode == 1 ? Base64.getUrlEncoder() : Base64.getMimeEncoder();
                    Base64.Decoder dec = mode == 0 ? Base64.getDecoder()
                            : mode == 1 ? Base64.getUrlDecoder() : Base64.getMimeDecoder();
                    ByteArrayOutputStream raw = new ByteArrayOutputStream();
                    try (OutputStream os = enc.wrap(raw)) {
                        os.write(data, 0, data.length / 2);
                        os.write(data, data.length / 2, data.length - data.length / 2);
                    }
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    try (InputStream is = dec.wrap(new ByteArrayInputStream(raw.toByteArray()))) {
                        byte[] buf = new byte[13];
                        int rd;
                        while ((rd = is.read(buf)) != -1) out.write(buf, 0, rd);
                    }
                    rec(sb, "m" + mode, () -> Arrays.equals(data, out.toByteArray()) + "|encLen=" + raw.size());
                }
                rec(sb, "bad1", () -> Base64.getDecoder().decode("A"));
                rec(sb, "bad2", () -> Base64.getDecoder().decode("ab!d"));
                rec(sb, "bad3", () -> Base64.getDecoder().decode("ab=c"));
                rec(sb, "bad4", () -> Base64.getEncoder().encode(new byte[]{1, 2, 3}, new byte[2]));
                rec(sb, "badStr", () -> {
                    try (InputStream is = Base64.getDecoder().wrap(new ByteArrayInputStream("$$$".getBytes(StandardCharsets.US_ASCII)))) {
                        return is.readAllBytes().length;
                    }
                });
            }
            case 20 -> { // URI parsing & all getters (hierarchical, opaque, IPv6, percent-encoded, unicode)
                String[] uris = {
                    "https://user:p%40ss@example.com:8443/a/b%20c/d?q=1&r=%2F#frag%231",
                    "mailto:user@example.com",
                    "http://[2001:db8::1]:8080/path",
                    "urn:isbn:0451450523",
                    "//host.example/rel/path?x=1",
                    "/only/path#f",
                    "file:///tmp/a%20b",
                    "https://example.com/caf\u00e9?a=b"
                };
                String uStr = uris[r.nextInt(uris.length)];
                URI u = URI.create(uStr);
                rec(sb, "str", () -> u.toString() + "|ascii=" + u.toASCIIString());
                rec(sb, "flags", () -> "abs=" + u.isAbsolute() + ",op=" + u.isOpaque() + ",sch=" + u.getScheme());
                rec(sb, "auth", () -> u.getRawAuthority() + "|" + u.getAuthority() + "|" + u.getRawUserInfo()
                        + "|" + u.getUserInfo() + "|" + u.getHost() + "|" + u.getPort());
                rec(sb, "parts", () -> u.getRawPath() + "|" + u.getPath() + "|" + u.getRawQuery() + "|" + u.getQuery()
                        + "|" + u.getRawFragment() + "|" + u.getFragment());
                rec(sb, "ssp", () -> u.getRawSchemeSpecificPart() + "|" + u.getSchemeSpecificPart());
            }
            case 21 -> { // URI multi-arg constructors, parseServerAuthority, toURL, compareTo, equals, hashCode
                rec(sb, "c7", () -> new URI("http", "u:p", "example.com", 80, "/a b", "k=v 1", "f 2"));
                rec(sb, "c5", () -> new URI("http", "example.com:80", "/a/b", "q=1", "f"));
                rec(sb, "c4", () -> new URI("https", "example.com", "/x/y", "frag"));
                rec(sb, "c3", () -> new URI("mailto", "a@b.com", "top"));
                rec(sb, "psa", () -> new URI("http://host:80/a").parseServerAuthority());
                rec(sb, "psaBad", () -> new URI("http://bad_host:abc/a").parseServerAuthority());
                rec(sb, "url", () -> URI.create("https://example.com:443/a/b?c=1#d").toURL().toExternalForm());
                URI u1 = URI.create("http://EXAMPLE.COM/a");
                URI u2 = URI.create("http://example.com/a");
                URI u3 = URI.create("http://example.com/b");
                rec(sb, "cmp", () -> u1.equals(u2) + "," + (u1.hashCode() == u2.hashCode())
                        + "," + Integer.signum(u1.compareTo(u2)) + "," + Integer.signum(u2.compareTo(u3)));
            }
            case 22 -> { // URI normalize, resolve, relativize
                URI base = URI.create(r.pick(new String[]{
                    "http://example.com/a/b/c/d;p?q",
                    "http://example.com/a/b/",
                    "https://host:8080/x/y/z"
                }));
                String rel = r.pick(new String[]{
                    "g", "./g", "g/", "/g", "//g", "?y", "g?y", "#s", "g#s",
                    ".", "./", "..", "../", "../g", "../..", "../../g", "../../../g",
                    "a/b/../c/./d", "http://other.org/k"
                });
                URI resolved = base.resolve(rel);
                URI resolved2 = base.resolve(URI.create(rel));
                URI norm = resolved.normalize();
                URI relativized = base.relativize(norm);
                rec(sb, "base", () -> base);
                rec(sb, "res", () -> resolved + "|eq=" + resolved.equals(resolved2));
                rec(sb, "norm", () -> norm);
                rec(sb, "rel", () -> relativized + "|rt=" + base.resolve(relativized));
            }
            case 23 -> { // URI wrong syntax exceptions
                String[] bad = {
                    "http://exa mple.com", "://missing.scheme", "1bad://host",
                    "http://[::1", "http://host:notaport/a", "http://host/%2", "http://host/%ZZ"
                };
                String b = bad[r.nextInt(bad.length)];
                rec(sb, "ctor", () -> new URI(b));
                rec(sb, "create", () -> URI.create(b));
                rec(sb, "relUrl", () -> URI.create("/relative/only").toURL());
                rec(sb, "nullU", () -> new URI((String) null));
            }
            case 24 -> { // URLEncoder & URLDecoder full API & edge cases
                String[] samples = {
                    "", "hello world", "a+b=c&d/e?f#g", "-_.*AZaz09",
                    "caf\u00e9 \u4e2d\u6587 \uD83D\uDE00", "100% pure ~tilde!"
                };
                String s = samples[r.nextInt(samples.length)];
                Charset cs = r.nextBool() ? StandardCharsets.UTF_8 : StandardCharsets.ISO_8859_1;
                String e1 = URLEncoder.encode(s, cs);
                String e2 = URLEncoder.encode(s, cs.name());
                String d1 = URLDecoder.decode(e1, cs);
                String d2 = URLDecoder.decode(e2, cs.name());
                rec(sb, "enc", () -> cs.name() + ":" + e1 + "|eq=" + e1.equals(e2));
                rec(sb, "dec", () -> d1 + "|eq=" + d1.equals(d2) + "|rt=" + d1.equals(s));
                rec(sb, "bad1", () -> URLDecoder.decode("%", StandardCharsets.UTF_8));
                rec(sb, "bad2", () -> URLDecoder.decode("%2", StandardCharsets.UTF_8));
                rec(sb, "bad3", () -> URLDecoder.decode("%GG", StandardCharsets.UTF_8));
                rec(sb, "bad4", () -> URLDecoder.decode("%-1", StandardCharsets.UTF_8));
                rec(sb, "badCs1", () -> URLEncoder.encode("a", "NO_SUCH_CS"));
                rec(sb, "badCs2", () -> URLDecoder.decode("a", "NO_SUCH_CS"));
            }
            case 25 -> { // Formatter: BigInteger & BigDecimal formatting
                java.math.BigInteger bi = java.math.BigInteger.valueOf(r.range(-100000, 100000)).shiftLeft(40);
                java.math.BigDecimal bd = java.math.BigDecimal.valueOf(r.range(-100000, 100000), r.range(-2, 5));
                rec(sb, "bi", () -> String.format(Locale.ROOT, "%d|%+,d|%(d|%#x|%#o", bi, bi, bi, bi, bi));
                rec(sb, "bd", () -> String.format(Locale.ROOT, "%f|%.2f|%e|%.3g", bd, bd, bd, bd));
            }
            case 26 -> { // Formatter: width/precision/zero-padding combinations on ints and floats
                int w = r.range(1, 12);
                int p = r.range(0, 5);
                int iv = r.pick(new Integer[]{0, 5, -5, 12345, -12345});
                double dv = r.pick(new Double[]{0.0, -0.0, 3.1415926, -3.1415926, 99.995});
                rec(sb, "i", () -> String.format(Locale.ROOT, "%" + w + "d|%0" + w + "d|%-" + w + "d|%+" + w + "d", iv, iv, iv, iv));
                rec(sb, "f", () -> String.format(Locale.ROOT, "%" + w + "." + p + "f|%0" + w + "." + p + "f|%-" + w + "." + p + "f", dv, dv, dv));
            }
            case 27 -> { // Formatter: %g rounding and exponent threshold edge cases
                double[] ds = {0.0, 0.0001, 0.000099999, 0.00001, 1.0, 999999.0, 1000000.0, 9.99999, -0.00005};
                double d = ds[r.nextInt(ds.length)];
                rec(sb, "g", () -> String.format(Locale.ROOT, "%.1g|%.2g|%.4g|%.6g|%G", d, d, d, d, d));
            }
            case 28 -> { // Formatter: hex float %a precision & subnormals
                double[] ds = {0.0, -0.0, 1.0, 0.5, 0.1, Double.MIN_VALUE, Double.MIN_NORMAL, Double.MAX_VALUE};
                double d = ds[r.nextInt(ds.length)];
                rec(sb, "a", () -> String.format(Locale.ROOT, "%a|%.0a|%.1a|%.4a|%A", d, d, d, d, d));
            }
            case 29 -> { // MessageFormat: nested braces, quoted braces, multi-arg, null args
                MessageFormat mf = new MessageFormat("'{0}'={0} ''{1}'' {2} {0}", Locale.ROOT);
                rec(sb, "f1", () -> mf.format(new Object[]{"X", null, 42}));
                rec(sb, "f2", () -> mf.format(new Object[]{"only0"}));
                MessageFormat mf2 = new MessageFormat("{0,number,percent} {1,number,integer}", Locale.ENGLISH);
                rec(sb, "num", () -> mf2.format(new Object[]{0.25, 12345.67}));
            }
            case 30 -> { // MessageFormat: ChoiceFormat boundaries
                MessageFormat mf = new MessageFormat("{0,choice,-\u221e#neg|0#zero|0<pos|10#ten|10<big}", Locale.ROOT);
                double[] vs = {-100.0, -0.001, 0.0, 0.001, 9.99, 10.0, 10.01, Double.POSITIVE_INFINITY};
                double v = vs[r.nextInt(vs.length)];
                rec(sb, "ch", () -> v + "->" + mf.format(new Object[]{v}));
            }
            case 31 -> { // Scanner: custom regex delimiter & lookahead/empty tokens
                String s = r.pick(new String[]{"", "   ", "a:b::c:", "1; 2;  3;", "word1---word2---"});
                String del = r.pick(new String[]{"\\s+", ":", ";\\s*", "-+"});
                try (Scanner sc = new Scanner(s).useLocale(Locale.ROOT).useDelimiter(del)) {
                    List<String> out = new ArrayList<>();
                    while (sc.hasNext()) out.add(sc.next());
                    rec(sb, "out", () -> out);
                }
            }
            case 32 -> { // Scanner: radix boundaries for byte/short/int/long/BigInteger
                int rad = r.pick(new Integer[]{2, 8, 10, 16, 36});
                int val = r.range(-100, 100);
                String s = Integer.toString(val, rad);
                try (Scanner sc = new Scanner(s + " " + s + " " + s).useLocale(Locale.ROOT).useRadix(rad)) {
                    rec(sb, "rad", () -> rad + ":" + sc.hasNextInt() + ":" + sc.nextInt()
                            + "|" + sc.nextLong() + "|" + sc.nextBigInteger());
                }
            }
            case 33 -> { // Scanner: floating-point NaN/Infinity/hex/scientific
                String s = "NaN Infinity -Infinity 1.5e-3 -0.0 +42.5";
                try (Scanner sc = new Scanner(s).useLocale(Locale.ROOT)) {
                    List<String> ds = new ArrayList<>();
                    while (sc.hasNextDouble()) {
                        double d = sc.nextDouble();
                        ds.add(d + "[" + Long.toHexString(Double.doubleToLongBits(d)) + "]");
                    }
                    rec(sb, "ds", () -> ds);
                }
            }
            case 34 -> { // Scanner: line endings (\n, \r, \r\n, trailing empty)
                String s = r.pick(new String[]{"a\nb\nc", "a\r\nb\r\n", "a\rb\r", "\n\n", ""});
                try (Scanner sc = new Scanner(s).useLocale(Locale.ROOT)) {
                    List<String> lines = new ArrayList<>();
                    while (sc.hasNextLine()) lines.add("<" + sc.nextLine() + ">");
                    rec(sb, "lines", () -> lines);
                }
            }
            case 35 -> { // Properties: unicode escapes & malformed escapes
                String good = "a=\\u0041\\u00E9\\u4E2D\nb=\\t\\r\\n\\f\\\\\nc=\\xnotSpecial";
                Properties p = new Properties();
                p.load(new StringReader(good));
                rec(sb, "a", () -> p.getProperty("a") + "|bLen=" + p.getProperty("b").length() + "|c=" + p.getProperty("c"));
                rec(sb, "badU", () -> {
                    new Properties().load(new StringReader("x=\\u12ZZ"));
                    return "ok";
                });
                rec(sb, "shortU", () -> {
                    new Properties().load(new StringReader("x=\\u12"));
                    return "ok";
                });
            }
            case 36 -> { // Properties: store escaping of key & value special chars
                Properties p = new Properties();
                p.setProperty(" k:e=y#1!2 ", " leading space\tand\nnewline\\slash ");
                StringWriter sw = new StringWriter();
                p.store(sw, "my\ncomment");
                Properties rt = new Properties();
                rt.load(new StringReader(sw.toString()));
                rec(sb, "rt", () -> rt.equals(p) + "|" + rt.getProperty(" k:e=y#1!2 "));
                String[] lines = normNL(sw.toString()).split("\n");
                rec(sb, "c0", () -> lines[0] + "|" + lines[1]);
            }
            case 37 -> { // Base64: all 256 byte values roundtrip across all 3 flavors
                byte[] all = new byte[256];
                for (int i = 0; i < 256; i++) all[i] = (byte) i;
                int off = r.range(0, 200);
                int len = r.range(0, 56);
                byte[] sub = Arrays.copyOfRange(all, off, off + len);
                String b = Base64.getEncoder().encodeToString(sub);
                String u = Base64.getUrlEncoder().encodeToString(sub);
                String m = Base64.getMimeEncoder().encodeToString(sub);
                rec(sb, "ok", () -> Arrays.equals(sub, Base64.getDecoder().decode(b))
                        + "," + Arrays.equals(sub, Base64.getUrlDecoder().decode(u))
                        + "," + Arrays.equals(sub, Base64.getMimeDecoder().decode(m))
                        + "|diffBU=" + !b.equals(u));
            }
            case 38 -> { // Base64: MIME decoder ignores non-base64 chars, Basic rejects them
                String raw = "SGVsbG8= \t\r\n!!";
                rec(sb, "mime", () -> new String(Base64.getMimeDecoder().decode("SGVs!!bG8=\r\n"), StandardCharsets.UTF_8));
                rec(sb, "basic", () -> Base64.getDecoder().decode(raw));
                rec(sb, "url", () -> Base64.getUrlDecoder().decode("SGVs+bG8="));
            }
            case 39 -> { // Base64: ByteBuffer position/limit handling on encode & decode
                byte[] src = r.nextBytes(r.range(1, 20));
                ByteBuffer in = ByteBuffer.wrap(src, 1, Math.max(0, src.length - 1));
                ByteBuffer enc = Base64.getEncoder().encode(in);
                int inPosAfterEnc = in.position();
                ByteBuffer dec = Base64.getDecoder().decode(enc);
                byte[] out = new byte[dec.remaining()];
                dec.get(out);
                rec(sb, "bb", () -> inPosAfterEnc + "|" + enc.position() + "," + enc.limit()
                        + "|eq=" + Arrays.equals(Arrays.copyOfRange(src, 1, src.length), out));
            }
            case 40 -> { // URI: percent encoding & decoding nuances (%2F in path, raw vs decoded)
                URI u = new URI("http", "u%401", "example.com", -1, "/a%2Fb/c d", "k=a%26b+c", "f%231");
                rec(sb, "raw", () -> u.getRawUserInfo() + "|" + u.getRawPath() + "|" + u.getRawQuery() + "|" + u.getRawFragment());
                rec(sb, "dec", () -> u.getUserInfo() + "|" + u.getPath() + "|" + u.getQuery() + "|" + u.getFragment());
                rec(sb, "str", () -> u.toString() + "|rt=" + URI.create(u.toString()).equals(u));
            }
            case 41 -> { // URI: normalize edge cases (leading .., multiple slashes, empty, opaque)
                String[] cases = {
                    "http://a/b/c/./../../g", "http://a/../../../g", "a/b/../c", "../a/./b/..",
                    "a/b/c/..", "/a/./b/../", "mailto:a/../b", ""
                };
                String c = cases[r.nextInt(cases.length)];
                URI u = URI.create(c);
                rec(sb, "norm", () -> c + " -> " + u.normalize());
            }
            case 42 -> { // URI: relativize edge cases (different scheme/host, opaque, non-prefix)
                URI a = URI.create(r.pick(new String[]{"http://a/x/y/", "http://a/x/y", "mailto:x", "/a/b/"}));
                URI b = URI.create(r.pick(new String[]{"http://a/x/y/z", "http://a/x/w", "https://a/x/y/z", "/a/b/c/d", "mailto:y"}));
                rec(sb, "rel", () -> a + " ~> " + b + " => " + a.relativize(b));
            }
            case 43 -> { // URI: equals & hashCode case sensitivity (scheme, host, hex escapes vs path)
                URI a = URI.create("HTTP://Example.COM/a%2fb");
                URI b = URI.create("http://example.com/a%2Fb");
                URI c = URI.create("http://example.com/A%2Fb");
                rec(sb, "ab", () -> a.equals(b) + "," + (a.hashCode() == b.hashCode()) + "," + Integer.signum(a.compareTo(b)));
                rec(sb, "bc", () -> b.equals(c) + "," + Integer.signum(b.compareTo(c)));
            }
            case 44 -> { // URLEncoder & URLDecoder: plus signs, lowercase/uppercase hex, multi-byte UTF-8
                String enc = "a+b%20c%2b%2B%c3%a9%C3%A9%F0%9F%98%80";
                String dec = URLDecoder.decode(enc, StandardCharsets.UTF_8);
                String re = URLEncoder.encode(dec, StandardCharsets.UTF_8);
                rec(sb, "dec", () -> dec);
                rec(sb, "re", () -> re);
                rec(sb, "rt", () -> URLDecoder.decode(re, StandardCharsets.UTF_8).equals(dec));
            }
            case 45 -> { // StringJoiner: chained merges & self-empty preservation
                StringJoiner a = new StringJoiner(",", "[", "]").setEmptyValue("NONE");
                StringJoiner b = new StringJoiner(";", "(", ")").setEmptyValue("ZILCH");
                rec(sb, "m0", () -> a.merge(b).toString());
                b.add("1");
                rec(sb, "m1", () -> a.merge(b).toString());
                b.add("2");
                rec(sb, "m2", () -> a.merge(b).toString() + "|len=" + a.length());
            }
            case 46 -> { // Formatter: Locale.ROOT vs Locale.ENGLISH formatting consistency
                double v = r.range(-100000, 100000) / 100.0;
                String s1 = String.format(Locale.ROOT, "%,.2f %e", v, v);
                String s2 = String.format(Locale.ENGLISH, "%,.2f %e", v, v);
                rec(sb, "cmp", () -> s1 + "|eq=" + s1.equals(s2));
            }
            default -> { // case 47: Null handling across Texts classes
                rec(sb, "f1", () -> String.format(Locale.ROOT, (String) null, 1));
                rec(sb, "mf1", () -> new MessageFormat(null, Locale.ROOT));
                rec(sb, "sc1", () -> new Scanner((String) null));
                rec(sb, "b1", () -> Base64.getEncoder().encode((byte[]) null));
                rec(sb, "b2", () -> Base64.getDecoder().decode((String) null));
                rec(sb, "u1", () -> URI.create(null));
                rec(sb, "ue", () -> URLEncoder.encode(null, StandardCharsets.UTF_8));
                rec(sb, "ud", () -> URLDecoder.decode(null, StandardCharsets.UTF_8));
            }
        }
        } catch (Throwable t) {
            sb.append("EXC:").append(t.getClass().getSimpleName()).append('\n');
        }
        return sb.toString();
    }
}
