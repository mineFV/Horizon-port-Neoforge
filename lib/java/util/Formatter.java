package java.util;

import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.Flushable;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.nio.charset.Charset;
import java.nio.charset.IllegalCharsetNameException;
import java.nio.charset.StandardCharsets;
import java.nio.charset.UnsupportedCharsetException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoField;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalQueries;

/** The model of java.util.Formatter. */
public final class Formatter implements Closeable, Flushable {
    public enum BigDecimalLayoutForm {
        SCIENTIFIC,
        DECIMAL_FLOAT
    }

    private static final int F_LEFT = 1 << 0;
    private static final int F_ALT = 1 << 1;
    private static final int F_PLUS = 1 << 2;
    private static final int F_SPACE = 1 << 3;
    private static final int F_ZERO = 1 << 4;
    private static final int F_GROUP = 1 << 5;
    private static final int F_PAREN = 1 << 6;
    private static final int F_PREV = 1 << 7;

    private static final String[] MONTHS_FULL = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };
    private static final String[] MONTHS_SHORT = {
            "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };
    private static final String[] DAYS_FULL = {
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    };
    private static final String[] DAYS_SHORT = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

    private Appendable out;
    private final Locale locale;
    private IOException lastError;

    public Formatter() {
        this(Locale.ROOT, new StringBuilder());
    }

    public Formatter(Appendable a) {
        this(Locale.ROOT, a == null ? new StringBuilder() : a);
    }

    public Formatter(Locale l) {
        this(l, new StringBuilder());
    }

    public Formatter(Appendable a, Locale l) {
        this(l, a == null ? new StringBuilder() : a);
    }

    public Formatter(String fileName) throws FileNotFoundException {
        this(Locale.ROOT, new BufferedWriter(new OutputStreamWriter(new FileOutputStream(fileName), StandardCharsets.UTF_8)));
    }

    public Formatter(String fileName, String csn) throws FileNotFoundException, UnsupportedEncodingException {
        this(fileName, csn, Locale.ROOT);
    }

    public Formatter(String fileName, String csn, Locale l) throws FileNotFoundException, UnsupportedEncodingException {
        this(l, new BufferedWriter(new OutputStreamWriter(new FileOutputStream(fileName), lookupCharset(csn))));
    }

    public Formatter(String fileName, Charset charset, Locale l) throws IOException {
        this(l, new BufferedWriter(new OutputStreamWriter(new FileOutputStream(fileName), Objects.requireNonNull(charset, "charset"))));
    }

    public Formatter(File file) throws FileNotFoundException {
        this(Locale.ROOT, new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)));
    }

    public Formatter(File file, String csn) throws FileNotFoundException, UnsupportedEncodingException {
        this(file, csn, Locale.ROOT);
    }

    public Formatter(File file, String csn, Locale l) throws FileNotFoundException, UnsupportedEncodingException {
        this(l, new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), lookupCharset(csn))));
    }

    public Formatter(File file, Charset charset, Locale l) throws IOException {
        this(l, new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), Objects.requireNonNull(charset, "charset"))));
    }

    public Formatter(PrintStream ps) {
        Objects.requireNonNull(ps);
        this.locale = Locale.ROOT;
        this.out = new PrintStreamAppendable(ps);
    }

    public Formatter(OutputStream os) {
        this(Locale.ROOT, new BufferedWriter(new OutputStreamWriter(Objects.requireNonNull(os), StandardCharsets.UTF_8)));
    }

    public Formatter(OutputStream os, String csn) throws UnsupportedEncodingException {
        this(os, csn, Locale.ROOT);
    }

    public Formatter(OutputStream os, String csn, Locale l) throws UnsupportedEncodingException {
        this(l, new BufferedWriter(new OutputStreamWriter(Objects.requireNonNull(os), lookupCharset(csn))));
    }

    public Formatter(OutputStream os, Charset charset, Locale l) {
        this(l, new BufferedWriter(new OutputStreamWriter(Objects.requireNonNull(os), Objects.requireNonNull(charset, "charset"))));
    }

    private Formatter(Locale l, Appendable a) {
        this.locale = l;
        this.out = a;
    }

    private static Charset lookupCharset(String csn) throws UnsupportedEncodingException {
        Objects.requireNonNull(csn);
        try {
            return Charset.forName(csn);
        } catch (IllegalCharsetNameException | UnsupportedCharsetException ex) {
            throw new UnsupportedEncodingException(csn);
        }
    }

    private void requireOpen() {
        if (out == null) throw new FormatterClosedException();
    }

    public Locale locale() {
        requireOpen();
        return locale;
    }

    public Appendable out() {
        requireOpen();
        return out;
    }

    @Override
    public String toString() {
        requireOpen();
        return out.toString();
    }

    @Override
    public void flush() {
        requireOpen();
        if (out instanceof Flushable f) {
            try {
                f.flush();
            } catch (IOException ex) {
                lastError = ex;
            }
        }
    }

    @Override
    public void close() {
        if (out == null) return;
        try {
            if (out instanceof Closeable c) c.close();
        } catch (IOException ex) {
            lastError = ex;
        } finally {
            out = null;
        }
    }

    public IOException ioException() {
        return lastError;
    }

    public Formatter format(String format, Object... args) {
        return format(locale, format, args);
    }

    public Formatter format(Locale l, String format, Object... args) {
        return formatInternal(l, true, format, args);
    }

    /** Not the JDK's: shared entry point for String.format preserving default-locale symbol lookup. */
    public static String jFormat(Locale l, boolean given, String format, Object[] args) {
        StringBuilder sb = new StringBuilder();
        new Formatter(l, sb).formatInternal(l, given, format, args);
        return sb.toString();
    }

    private Formatter formatInternal(Locale l, boolean given, String format, Object[] args) {
        requireOpen();
        Objects.requireNonNull(format);
        String[] syms = null;
        int autoIdx = 0;
        int prevIdx = -1;
        int n = format.length();
        for (int i = 0; i < n;) {
            int pct = format.indexOf('%', i);
            if (pct < 0) {
                emitRaw(format.substring(i));
                break;
            }
            if (pct > i) emitRaw(format.substring(i, pct));
            int start = pct;
            i = pct + 1;
            if (i >= n) throw new UnknownFormatConversionException("%");

            // Optional argument index: [digits]$
            int explicitIdx = -1;
            int dEnd = i;
            while (dEnd < n && format.charAt(dEnd) >= '0' && format.charAt(dEnd) <= '9') dEnd++;
            if (dEnd > i && dEnd < n && format.charAt(dEnd) == '$') {
                explicitIdx = parsePositiveInt(format.substring(i, dEnd));
                i = dEnd + 1;
            }

            // Flags
            int flags = 0;
            StringBuilder flagChars = new StringBuilder();
            while (i < n) {
                int bit = flagBit(format.charAt(i));
                if (bit == 0) break;
                if ((flags & bit) != 0) throw new DuplicateFormatFlagsException(String.valueOf(format.charAt(i)));
                flags |= bit;
                flagChars.append(format.charAt(i));
                i++;
            }

            // Width
            int width = -1;
            dEnd = i;
            while (dEnd < n && format.charAt(dEnd) >= '0' && format.charAt(dEnd) <= '9') dEnd++;
            if (dEnd > i) {
                width = parsePositiveInt(format.substring(i, dEnd));
                i = dEnd;
            }

            // Precision
            int prec = -1;
            if (i < n && format.charAt(i) == '.') {
                i++;
                dEnd = i;
                while (dEnd < n && format.charAt(dEnd) >= '0' && format.charAt(dEnd) <= '9') dEnd++;
                if (dEnd == i) throw new UnknownFormatConversionException(i < n ? "." : "%");
                prec = parsePositiveInt(format.substring(i, dEnd));
                i = dEnd;
            }

            if (i >= n) throw new UnknownFormatConversionException("%");
            char conv = format.charAt(i++);
            char dtSub = 0;
            if (conv == 't' || conv == 'T') {
                if (i >= n) throw new UnknownFormatConversionException(String.valueOf(conv));
                dtSub = format.charAt(i++);
            }
            String spec = format.substring(start, i);

            if (conv == 'n') {
                if (width >= 0) throw new IllegalFormatWidthException(width);
                if (prec >= 0) throw new IllegalFormatPrecisionException(prec);
                if (flags != 0) throw new IllegalFormatFlagsException(flagChars.toString());
                emitRaw("\n");
                continue;
            }
            if (conv == '%') {
                if (prec >= 0) throw new IllegalFormatPrecisionException(prec);
                if ((flags & ~F_LEFT) != 0) throw new IllegalFormatFlagsException(flagChars.toString());
                if ((flags & F_LEFT) != 0 && width < 0) throw new MissingFormatWidthException(spec);
                emitRaw(pad("%", width, (flags & F_LEFT) != 0));
                continue;
            }

            boolean upper = conv >= 'A' && conv <= 'Z';
            char lower = upper ? (char) (conv + 32) : conv;
            if ("bhscdxoefgat".indexOf(lower) < 0 || conv == 'D' || conv == 'O' || conv == 'F') {
                throw new UnknownFormatConversionException(String.valueOf(conv));
            }
            if ((flags & F_PLUS) != 0 && (flags & F_SPACE) != 0) throw new IllegalFormatFlagsException("+ ");
            if ((flags & (F_LEFT | F_ZERO)) != 0 && width < 0) throw new MissingFormatWidthException(spec);
            if ((flags & F_LEFT) != 0 && (flags & F_ZERO) != 0) throw new IllegalFormatFlagsException("-0");

            int argPos;
            if ((flags & F_PREV) != 0) {
                if (prevIdx < 0) throw new MissingFormatArgumentException(spec);
                argPos = prevIdx;
            } else if (explicitIdx > 0) {
                argPos = explicitIdx - 1;
            } else {
                argPos = autoIdx++;
            }
            prevIdx = argPos;
            if (args != null && argPos >= args.length) {
                throw new MissingFormatArgumentException(spec);
            }
            Object arg = args == null ? null : args[argPos];

            if (lower == 's' && arg instanceof Formattable formattable) {
                int fFlags = 0;
                if ((flags & F_LEFT) != 0) fFlags |= FormattableFlags.LEFT_JUSTIFY;
                if (upper) fFlags |= FormattableFlags.UPPERCASE;
                if ((flags & F_ALT) != 0) fFlags |= FormattableFlags.ALTERNATE;
                if ((flags & ~(F_LEFT | F_ALT | F_PREV)) != 0) {
                    throw new FormatFlagsConversionMismatchException(mismatchFlag(flags, ~(F_LEFT | F_ALT | F_PREV)), conv);
                }
                formattable.formatTo(this, fFlags, width, prec);
                continue;
            }

            if (syms == null && ("dfeg".indexOf(lower) >= 0)) {
                syms = given && l == null ? new String[]{"0", ".", ",", "3"}
                        : (!given ? java.text.NumberFormat.jSymbols(null)
                        : (l.getLanguage().isEmpty() || l.getLanguage().equals("en")
                        ? new String[]{"0", ".", ",", "3"}
                        : java.text.NumberFormat.jSymbols(l)));
            }

            String rendered = switch (lower) {
                case 'b' -> renderBoolean(arg, conv, flags, width, prec, spec);
                case 'h' -> renderHash(arg, conv, flags, width, prec, spec);
                case 's' -> renderString(arg, conv, flags, width, prec, spec);
                case 'c' -> renderChar(arg, conv, flags, width, prec, spec);
                case 'd', 'o', 'x' -> renderInteger(arg, lower, conv, flags, width, prec, syms, spec);
                case 'e', 'f', 'g', 'a' -> renderFloat(arg, lower, conv, flags, width, prec, syms, spec);
                case 't' -> renderDateTime(arg, conv, dtSub, flags, width, prec, l, spec);
                default -> throw new UnknownFormatConversionException(String.valueOf(conv));
            };
            if (upper && lower != 'c') {
                rendered = rendered.toUpperCase(l != null ? l : Locale.ROOT);
            }
            emitRaw(rendered);
        }
        return this;
    }

    private void emitRaw(String s) {
        try {
            out.append(s);
        } catch (IOException ex) {
            lastError = ex;
        }
    }

    private static int parsePositiveInt(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException ex) {
            return Integer.MAX_VALUE;
        }
    }

    private static int flagBit(char c) {
        return switch (c) {
            case '-' -> F_LEFT;
            case '#' -> F_ALT;
            case '+' -> F_PLUS;
            case ' ' -> F_SPACE;
            case '0' -> F_ZERO;
            case ',' -> F_GROUP;
            case '(' -> F_PAREN;
            case '<' -> F_PREV;
            default -> 0;
        };
    }

    private static String mismatchFlag(int flags, int disallowed) {
        int bad = flags & disallowed;
        if ((bad & F_ALT) != 0) return "#";
        if ((bad & F_PLUS) != 0) return "+";
        if ((bad & F_SPACE) != 0) return " ";
        if ((bad & F_ZERO) != 0) return "0";
        if ((bad & F_GROUP) != 0) return ",";
        if ((bad & F_PAREN) != 0) return "(";
        if ((bad & F_LEFT) != 0) return "-";
        return "";
    }

    private static void checkWidthRequired(int flags, int width, String spec) {
        if ((flags & (F_LEFT | F_ZERO)) != 0 && width < 0) {
            throw new MissingFormatWidthException(spec);
        }
    }

    private static String pad(String s, int width, boolean left) {
        if (width <= s.length()) return s;
        String sp = " ".repeat(width - s.length());
        return left ? s + sp : sp + s;
    }

    private static String renderBoolean(Object arg, char conv, int flags, int width, int prec, String spec) {
        if ((flags & ~(F_LEFT | F_PREV)) != 0) throw new FormatFlagsConversionMismatchException(mismatchFlag(flags, ~(F_LEFT | F_PREV)), conv);
        checkWidthRequired(flags, width, spec);
        String s = arg == null ? "false" : (arg instanceof Boolean b ? b.toString() : "true");
        if (prec >= 0 && prec < s.length()) s = s.substring(0, prec);
        return pad(s, width, (flags & F_LEFT) != 0);
    }

    private static String renderHash(Object arg, char conv, int flags, int width, int prec, String spec) {
        if ((flags & ~(F_LEFT | F_PREV)) != 0) throw new FormatFlagsConversionMismatchException(mismatchFlag(flags, ~(F_LEFT | F_PREV)), conv);
        checkWidthRequired(flags, width, spec);
        String s = arg == null ? "null" : Integer.toHexString(arg.hashCode());
        if (prec >= 0 && prec < s.length()) s = s.substring(0, prec);
        return pad(s, width, (flags & F_LEFT) != 0);
    }

    private static String renderString(Object arg, char conv, int flags, int width, int prec, String spec) {
        if ((flags & ~(F_LEFT | F_ALT | F_PREV)) != 0) throw new FormatFlagsConversionMismatchException(mismatchFlag(flags, ~(F_LEFT | F_ALT | F_PREV)), conv);
        if ((flags & F_ALT) != 0) throw new FormatFlagsConversionMismatchException("#", conv);
        checkWidthRequired(flags, width, spec);
        String s = arg == null ? "null" : arg.toString();
        if (prec >= 0 && prec < s.length()) s = s.substring(0, prec);
        return pad(s, width, (flags & F_LEFT) != 0);
    }

    private static String renderChar(Object arg, char conv, int flags, int width, int prec, String spec) {
        if (prec >= 0) throw new IllegalFormatPrecisionException(prec);
        if ((flags & ~(F_LEFT | F_PREV)) != 0) throw new FormatFlagsConversionMismatchException(mismatchFlag(flags, ~(F_LEFT | F_PREV)), conv);
        checkWidthRequired(flags, width, spec);
        String s;
        if (arg == null) {
            s = "null";
        } else if (arg instanceof Character ch) {
            s = ch.toString();
        } else if (arg instanceof Byte || arg instanceof Short || arg instanceof Integer) {
            int cp = ((Number) arg).intValue();
            if (!Character.isValidCodePoint(cp)) throw new IllegalFormatCodePointException(cp);
            s = new String(Character.toChars(cp));
        } else {
            throw new IllegalFormatConversionException(conv, arg.getClass());
        }
        if (conv == 'C') s = s.toUpperCase(Locale.ROOT);
        return pad(s, width, (flags & F_LEFT) != 0);
    }

    private static String renderInteger(Object arg, char lower, char conv, int flags, int width, int prec, String[] syms, String spec) {
        if (prec >= 0) throw new IllegalFormatPrecisionException(prec);
        checkWidthRequired(flags, width, spec);
        boolean left = (flags & F_LEFT) != 0;
        boolean zeros = (flags & F_ZERO) != 0;
        boolean plus = (flags & F_PLUS) != 0;
        boolean space = (flags & F_SPACE) != 0;
        boolean group = (flags & F_GROUP) != 0;
        boolean paren = (flags & F_PAREN) != 0;
        boolean alt = (flags & F_ALT) != 0;

        if (lower == 'd' && alt) throw new FormatFlagsConversionMismatchException("#", conv);
        if (lower != 'd' && group) throw new FormatFlagsConversionMismatchException(",", conv);
        if (arg == null) {
            String ns = (prec >= 0 && prec < 4) ? "null".substring(0, prec) : "null";
            return pad(ns, width, left);
        }

        boolean isBig = arg instanceof BigInteger;
        if (!isBig && !(arg instanceof Byte || arg instanceof Short || arg instanceof Integer || arg instanceof Long)) {
            throw new IllegalFormatConversionException(conv, arg.getClass());
        }
        if (!isBig && lower != 'd' && (plus || space || paren)) {
            throw new FormatFlagsConversionMismatchException(mismatchFlag(flags, F_PLUS | F_SPACE | F_PAREN), conv);
        }

        if (lower != 'd') {
            boolean neg = false;
            String digits;
            if (isBig) {
                BigInteger bi = (BigInteger) arg;
                neg = bi.signum() < 0;
                digits = bi.abs().toString(lower == 'x' ? 16 : 8);
            } else {
                long v = ((Number) arg).longValue();
                long bits = arg instanceof Byte ? (v & 0xFFL) : arg instanceof Short ? (v & 0xFFFFL) : arg instanceof Integer ? (v & 0xFFFFFFFFL) : v;
                digits = lower == 'x' ? Long.toHexString(bits) : Long.toOctalString(bits);
            }
            String sign = neg ? (paren ? "(" : "-") : (plus ? "+" : space ? " " : "");
            String prefix = alt ? (lower == 'x' ? "0x" : "0") : "";
            String suffix = (neg && paren) ? ")" : "";
            if (zeros) {
                int padLen = width - (sign.length() + prefix.length() + digits.length() + suffix.length());
                if (padLen > 0) digits = "0".repeat(padLen) + digits;
            }
            return pad(sign + prefix + digits + suffix, width, left);
        }

        boolean neg;
        String digits;
        if (isBig) {
            BigInteger bi = (BigInteger) arg;
            neg = bi.signum() < 0;
            digits = bi.abs().toString();
        } else {
            long v = ((Number) arg).longValue();
            neg = v < 0;
            digits = neg ? (v == Long.MIN_VALUE ? "9223372036854775808" : Long.toString(-v)) : Long.toString(v);
        }
        String before = neg ? (paren ? "(" : "-") : (plus ? "+" : space ? " " : "");
        String after = (neg && paren) ? ")" : "";
        String body = applyGrouping(digits, group, syms);
        if (zeros) {
            int padLen = width - (before.length() + body.length() + after.length());
            if (padLen > 0) body = syms[0].repeat(padLen) + body;
        }
        return pad(before + body + after, width, left);
    }

    private static String renderFloat(Object arg, char lower, char conv, int flags, int width, int prec, String[] syms, String spec) {
        checkWidthRequired(flags, width, spec);
        boolean left = (flags & F_LEFT) != 0;
        boolean zeros = (flags & F_ZERO) != 0;
        boolean plus = (flags & F_PLUS) != 0;
        boolean space = (flags & F_SPACE) != 0;
        boolean group = (flags & F_GROUP) != 0;
        boolean paren = (flags & F_PAREN) != 0;
        boolean alt = (flags & F_ALT) != 0;

        if (lower == 'a' && (group || paren)) {
            throw new FormatFlagsConversionMismatchException(mismatchFlag(flags, F_GROUP | F_PAREN), conv);
        }
        if (lower == 'g' && alt) {
            throw new FormatFlagsConversionMismatchException("#", conv);
        }
        if (lower == 'e' && group) {
            throw new FormatFlagsConversionMismatchException(",", conv);
        }
        if (arg == null) {
            String ns = (prec >= 0 && prec < 4) ? "null".substring(0, prec) : "null";
            return pad(ns, width, left);
        }
        if (!(arg instanceof Float || arg instanceof Double || arg instanceof BigDecimal)) {
            throw new IllegalFormatConversionException(conv, arg.getClass());
        }
        if (lower == 'a' && arg instanceof BigDecimal) {
            throw new IllegalFormatConversionException(conv, arg.getClass());
        }

        if (arg instanceof Float || arg instanceof Double) {
            double v = ((Number) arg).doubleValue();
            if (Double.isNaN(v)) return pad("NaN", width, left);
            boolean neg = Double.doubleToRawLongBits(v) < 0;
            String before = neg ? (paren ? "(" : "-") : (plus ? "+" : space ? " " : "");
            String after = (neg && paren) ? ")" : "";
            if (Double.isInfinite(v)) {
                return pad(before + "Infinity" + after, width, left);
            }
            if (lower == 'a') {
                String hex = formatHexFloat(Math.abs(v), prec);
                if (zeros && width > before.length() + hex.length()) {
                    // Insert zeros after "0x"
                    int z = width - before.length() - hex.length();
                    hex = "0x" + "0".repeat(z) + hex.substring(2);
                }
                return pad(before + hex, width, left);
            }
            BigDecimal bd = new BigDecimal(Double.toString(Math.abs(v)));
            return renderBigDecimalBody(bd, neg, lower, flags, width, prec, syms);
        }

        BigDecimal bd = (BigDecimal) arg;
        boolean neg = bd.signum() < 0;
        return renderBigDecimalBody(bd.abs(), neg, lower, flags, width, prec, syms);
    }

    private static String renderBigDecimalBody(BigDecimal absVal, boolean neg, char lower, int flags, int width, int prec, String[] syms) {
        boolean left = (flags & F_LEFT) != 0;
        boolean zeros = (flags & F_ZERO) != 0;
        boolean plus = (flags & F_PLUS) != 0;
        boolean space = (flags & F_SPACE) != 0;
        boolean group = (flags & F_GROUP) != 0;
        boolean paren = (flags & F_PAREN) != 0;
        boolean alt = (flags & F_ALT) != 0;
        String before = neg ? (paren ? "(" : "-") : (plus ? "+" : space ? " " : "");
        String after = (neg && paren) ? ")" : "";
        int p = prec < 0 ? 6 : prec;

        String body;
        if (lower == 'f') {
            BigDecimal rounded = absVal.setScale(p, RoundingMode.HALF_UP);
            String plain = rounded.toPlainString();
            body = formatDecimalParts(plain, alt && p == 0, group, syms);
        } else if (lower == 'e') {
            body = formatScientific(absVal, p, alt, syms);
        } else { // 'g'
            int sig = p == 0 ? 1 : p;
            BigDecimal rounded = absVal.round(new MathContext(sig, RoundingMode.HALF_UP));
            int exp = rounded.signum() == 0 ? 0 : (rounded.precision() - rounded.scale() - 1);
            if (rounded.signum() == 0) {
                int decPlaces = Math.max(0, sig - 1);
                BigDecimal z = BigDecimal.ZERO.setScale(decPlaces, RoundingMode.HALF_UP);
                body = formatDecimalParts(z.toPlainString(), alt && decPlaces == 0, group, syms);
            } else if (exp >= -4 && exp < sig) {
                int decPlaces = Math.max(0, sig - 1 - exp);
                BigDecimal fixed = rounded.setScale(decPlaces, RoundingMode.HALF_UP);
                body = formatDecimalParts(fixed.toPlainString(), alt && decPlaces == 0, group, syms);
            } else {
                body = formatScientific(rounded, sig - 1, alt, syms);
            }
        }
        if (zeros) {
            int padLen = width - (before.length() + body.length() + after.length());
            if (padLen > 0) body = syms[0].repeat(padLen) + body;
        }
        return pad(before + body + after, width, left);
    }

    private static String formatDecimalParts(String plain, boolean forceDot, boolean group, String[] syms) {
        int dot = plain.indexOf('.');
        String whole = dot < 0 ? plain : plain.substring(0, dot);
        String frac = dot < 0 ? "" : plain.substring(dot + 1);
        StringBuilder b = new StringBuilder();
        b.append(applyGrouping(whole, group, syms));
        if (!frac.isEmpty() || forceDot) {
            b.append(syms[1]);
            for (int i = 0; i < frac.length(); i++) b.append(localizeDigit(frac.charAt(i), syms[0]));
        }
        return b.toString();
    }

    private static String formatScientific(BigDecimal absVal, int fracDigits, boolean forceDot, String[] syms) {
        BigDecimal rounded = absVal.round(new MathContext(fracDigits + 1, RoundingMode.HALF_UP));
        int exp;
        String digits;
        if (rounded.signum() == 0) {
            exp = 0;
            digits = "0".repeat(fracDigits + 1);
        } else {
            exp = rounded.precision() - rounded.scale() - 1;
            digits = rounded.unscaledValue().abs().toString();
            if (digits.length() < fracDigits + 1) {
                digits = digits + "0".repeat(fracDigits + 1 - digits.length());
            } else if (digits.length() > fracDigits + 1) {
                digits = digits.substring(0, fracDigits + 1);
            }
        }
        StringBuilder b = new StringBuilder();
        b.append(localizeDigit(digits.charAt(0), syms[0]));
        if (fracDigits > 0 || forceDot) {
            b.append(syms[1]);
            for (int i = 1; i < digits.length(); i++) b.append(localizeDigit(digits.charAt(i), syms[0]));
        }
        b.append('e').append(exp < 0 ? '-' : '+');
        int absExp = Math.abs(exp);
        if (absExp < 10) b.append('0');
        b.append(absExp);
        return b.toString();
    }

    private static String formatHexFloat(double absVal, int prec) {
        String raw = Double.toHexString(absVal);
        if (prec < 0) return raw;
        if (absVal > 0.0 && absVal < Double.MIN_NORMAL) {
            // Normalize subnormal before applying explicit hex precision
            long bits = Double.doubleToRawLongBits(absVal);
            int shift = Long.numberOfLeadingZeros(bits) - 11; // 1..52
            long normMant = (bits << shift) & 0x000F_FFFF_FFFF_FFFFL;
            int normExp = -1022 - shift;
            String hexMant = Long.toHexString(normMant);
            hexMant = "0".repeat(13 - hexMant.length()) + hexMant;
            int end = hexMant.length();
            while (end > 1 && hexMant.charAt(end - 1) == '0') end--;
            raw = "0x1." + hexMant.substring(0, end) + "p" + normExp;
        }
        int pIdx = raw.indexOf('p');
        String prefix = raw.substring(0, 4); // "0x1." or "0x0."
        String frac = raw.substring(4, pIdx);
        String expPart = raw.substring(pIdx);
        int target = prec == 0 ? 1 : prec;
        if (frac.length() <= target) {
            return prefix + frac + "0".repeat(target - frac.length()) + expPart;
        }
        // Round hex fraction to target hex digits (half-even)
        char[] arr = frac.substring(0, target).toCharArray();
        int next = hexVal(frac.charAt(target));
        boolean restNonZero = false;
        for (int i = target + 1; i < frac.length(); i++) {
            if (frac.charAt(i) != '0') { restNonZero = true; break; }
        }
        boolean roundUp = next > 8 || (next == 8 && (restNonZero || (hexVal(arr[target - 1]) & 1) != 0));
        if (roundUp) {
            int i = target - 1;
            while (i >= 0 && arr[i] == 'f') arr[i--] = '0';
            if (i >= 0) {
                arr[i] = hexChar(hexVal(arr[i]) + 1);
            } else {
                // Carry into leading digit: 1.ffff... -> 2.000... = 1.000... * 2^(exp+1)
                int e = Integer.parseInt(expPart.substring(1));
                if (prefix.charAt(2) == '0') {
                    prefix = "0x1.";
                } else {
                    expPart = "p" + (e + 1);
                }
            }
        }
        return prefix + new String(arr) + expPart;
    }

    private static int hexVal(char c) {
        return c <= '9' ? c - '0' : (c - 'a' + 10);
    }

    private static char hexChar(int v) {
        return (char) (v < 10 ? '0' + v : 'a' + (v - 10));
    }

    private static String applyGrouping(String digits, boolean group, String[] syms) {
        int size = Integer.parseInt(syms[3]);
        StringBuilder b = new StringBuilder(digits.length() + 4);
        for (int i = 0; i < digits.length(); i++) {
            if (group && size > 0 && i > 0 && (digits.length() - i) % size == 0) b.append(syms[2]);
            b.append(localizeDigit(digits.charAt(i), syms[0]));
        }
        return b.toString();
    }

    private static char localizeDigit(char d, String zero) {
        return (char) (d - '0' + zero.charAt(0));
    }

    private static String renderDateTime(Object arg, char conv, char sub, int flags, int width, int prec, Locale l, String spec) {
        if (prec >= 0) throw new IllegalFormatPrecisionException(prec);
        if ((flags & ~(F_LEFT | F_PREV)) != 0) throw new FormatFlagsConversionMismatchException(mismatchFlag(flags, ~(F_LEFT | F_PREV)), conv);
        checkWidthRequired(flags, width, spec);
        if (arg == null) return pad("null", width, (flags & F_LEFT) != 0);

        TemporalAccessor ta;
        if (arg instanceof Long ms) {
            ta = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault());
        } else if (arg instanceof Date d) {
            ta = d.toInstant().atZone(ZoneId.systemDefault());
        } else if (arg instanceof TemporalAccessor t) {
            ta = t;
        } else {
            throw new IllegalFormatConversionException(conv, arg.getClass());
        }

        String text = formatDateTimeSub(ta, sub, l);
        return pad(text, width, (flags & F_LEFT) != 0);
    }

    private static String formatDateTimeSub(TemporalAccessor ta, char sub, Locale l) {
        return switch (sub) {
            case 'H' -> two(ta.get(ChronoField.HOUR_OF_DAY));
            case 'I' -> two(ta.get(ChronoField.CLOCK_HOUR_OF_AMPM));
            case 'k' -> Integer.toString(ta.get(ChronoField.HOUR_OF_DAY));
            case 'l' -> Integer.toString(ta.get(ChronoField.CLOCK_HOUR_OF_AMPM));
            case 'M' -> two(ta.get(ChronoField.MINUTE_OF_HOUR));
            case 'S' -> two(ta.get(ChronoField.SECOND_OF_MINUTE));
            case 'L' -> padN(ta.get(ChronoField.MILLI_OF_SECOND), 3);
            case 'N' -> padN(ta.get(ChronoField.NANO_OF_SECOND), 9);
            case 'p' -> ta.get(ChronoField.AMPM_OF_DAY) == 0 ? "am" : "pm";
            case 'z' -> {
                int offSec = ta.get(ChronoField.OFFSET_SECONDS);
                int abs = Math.abs(offSec) / 60;
                yield (offSec < 0 ? "-" : "+") + two(abs / 60) + two(abs % 60);
            }
            case 'Z' -> {
                ZoneId z = ta.query(TemporalQueries.zone());
                if (z == null) throw new IllegalFormatConversionException('Z', ta.getClass());
                yield z.getId();
            }
            case 's' -> Long.toString(ta.getLong(ChronoField.INSTANT_SECONDS));
            case 'Q' -> Long.toString(ta.getLong(ChronoField.INSTANT_SECONDS) * 1000L + ta.get(ChronoField.MILLI_OF_SECOND));
            case 'B' -> {
                int m = ta.get(ChronoField.MONTH_OF_YEAR) - 1;
                yield (l != null && l.getLanguage().isEmpty()) ? MONTHS_SHORT[m] : MONTHS_FULL[m];
            }
            case 'b', 'h' -> MONTHS_SHORT[ta.get(ChronoField.MONTH_OF_YEAR) - 1];
            case 'A' -> {
                int d = ta.get(ChronoField.DAY_OF_WEEK) - 1;
                yield (l != null && l.getLanguage().isEmpty()) ? DAYS_SHORT[d] : DAYS_FULL[d];
            }
            case 'a' -> DAYS_SHORT[ta.get(ChronoField.DAY_OF_WEEK) - 1];
            case 'C' -> two(ta.get(ChronoField.YEAR) / 100);
            case 'Y' -> padN(ta.get(ChronoField.YEAR), 4);
            case 'y' -> two(Math.abs(ta.get(ChronoField.YEAR)) % 100);
            case 'j' -> padN(ta.get(ChronoField.DAY_OF_YEAR), 3);
            case 'm' -> two(ta.get(ChronoField.MONTH_OF_YEAR));
            case 'd' -> two(ta.get(ChronoField.DAY_OF_MONTH));
            case 'e' -> Integer.toString(ta.get(ChronoField.DAY_OF_MONTH));
            case 'R' -> two(ta.get(ChronoField.HOUR_OF_DAY)) + ":" + two(ta.get(ChronoField.MINUTE_OF_HOUR));
            case 'T' -> two(ta.get(ChronoField.HOUR_OF_DAY)) + ":" + two(ta.get(ChronoField.MINUTE_OF_HOUR)) + ":" + two(ta.get(ChronoField.SECOND_OF_MINUTE));
            case 'r' -> two(ta.get(ChronoField.CLOCK_HOUR_OF_AMPM)) + ":" + two(ta.get(ChronoField.MINUTE_OF_HOUR))
                    + ":" + two(ta.get(ChronoField.SECOND_OF_MINUTE)) + " " + (ta.get(ChronoField.AMPM_OF_DAY) == 0 ? "AM" : "PM");
            case 'D' -> two(ta.get(ChronoField.MONTH_OF_YEAR)) + "/" + two(ta.get(ChronoField.DAY_OF_MONTH)) + "/" + two(Math.abs(ta.get(ChronoField.YEAR)) % 100);
            case 'F' -> padN(ta.get(ChronoField.YEAR), 4) + "-" + two(ta.get(ChronoField.MONTH_OF_YEAR)) + "-" + two(ta.get(ChronoField.DAY_OF_MONTH));
            case 'c' -> formatDateTimeSub(ta, 'a', l) + " " + formatDateTimeSub(ta, 'b', l) + " "
                    + formatDateTimeSub(ta, 'd', l) + " " + formatDateTimeSub(ta, 'T', l) + " "
                    + formatDateTimeSub(ta, 'Z', l) + " " + formatDateTimeSub(ta, 'Y', l);
            default -> throw new UnknownFormatConversionException("t" + sub);
        };
    }

    private static String two(int v) {
        return (v < 10 ? "0" : "") + v;
    }

    private static String padN(int v, int width) {
        String s = Integer.toString(v);
        return s.length() >= width ? s : "0".repeat(width - s.length()) + s;
    }

    private static final class PrintStreamAppendable implements Appendable, Flushable, Closeable {
        private final PrintStream ps;

        PrintStreamAppendable(PrintStream ps) { this.ps = ps; }

        @Override
        public Appendable append(CharSequence csq) {
            ps.print(csq == null ? "null" : csq.toString());
            return this;
        }

        @Override
        public Appendable append(CharSequence csq, int start, int end) {
            CharSequence s = csq == null ? "null" : csq;
            ps.print(s.subSequence(start, end).toString());
            return this;
        }

        @Override
        public Appendable append(char c) {
            ps.print(c);
            return this;
        }

        @Override public void flush() { ps.flush(); }
        @Override public void close() { ps.close(); }
    }
}
