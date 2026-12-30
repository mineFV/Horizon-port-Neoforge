package java.util;

import java.io.IOException;
import java.io.UncheckedIOException;

/** The model of java.util.HexFormat. */
public final class HexFormat {
    private static final char[] LOWER = "0123456789abcdef".toCharArray();
    private static final char[] UPPER = "0123456789ABCDEF".toCharArray();
    private static final HexFormat DEFAULT = new HexFormat("", "", "", false);

    private final String delimiter;
    private final String prefix;
    private final String suffix;
    private final boolean upperCase;

    private HexFormat(String delimiter, String prefix, String suffix, boolean upperCase) {
        this.delimiter = Objects.requireNonNull(delimiter, "delimiter");
        this.prefix = Objects.requireNonNull(prefix, "prefix");
        this.suffix = Objects.requireNonNull(suffix, "suffix");
        this.upperCase = upperCase;
    }

    public static HexFormat of() { return DEFAULT; }

    public static HexFormat ofDelimiter(String delimiter) {
        return new HexFormat(delimiter, "", "", false);
    }

    public HexFormat withDelimiter(String delimiter) {
        return new HexFormat(delimiter, prefix, suffix, upperCase);
    }

    public HexFormat withPrefix(String prefix) {
        return new HexFormat(delimiter, prefix, suffix, upperCase);
    }

    public HexFormat withSuffix(String suffix) {
        return new HexFormat(delimiter, prefix, suffix, upperCase);
    }

    public HexFormat withUpperCase() {
        return upperCase ? this : new HexFormat(delimiter, prefix, suffix, true);
    }

    public HexFormat withLowerCase() {
        return !upperCase ? this : new HexFormat(delimiter, prefix, suffix, false);
    }

    public String delimiter() { return delimiter; }
    public String prefix() { return prefix; }
    public String suffix() { return suffix; }
    public boolean isUpperCase() { return upperCase; }

    private char[] digits() { return upperCase ? UPPER : LOWER; }

    public String formatHex(byte[] bytes) {
        return formatHex(bytes, 0, bytes.length);
    }

    public String formatHex(byte[] bytes, int fromIndex, int toIndex) {
        Objects.requireNonNull(bytes, "bytes");
        Objects.checkFromToIndex(fromIndex, toIndex, bytes.length);
        if (fromIndex == toIndex) return "";
        StringBuilder sb = new StringBuilder((toIndex - fromIndex) * (prefix.length() + 2 + suffix.length() + delimiter.length()));
        formatHex(sb, bytes, fromIndex, toIndex);
        return sb.toString();
    }

    public <A extends Appendable> A formatHex(A out, byte[] bytes) {
        return formatHex(out, bytes, 0, bytes.length);
    }

    public <A extends Appendable> A formatHex(A out, byte[] bytes, int fromIndex, int toIndex) {
        Objects.requireNonNull(out, "out");
        Objects.requireNonNull(bytes, "bytes");
        Objects.checkFromToIndex(fromIndex, toIndex, bytes.length);
        char[] d = digits();
        try {
            for (int i = fromIndex; i < toIndex; i++) {
                if (i > fromIndex && !delimiter.isEmpty()) out.append(delimiter);
                if (!prefix.isEmpty()) out.append(prefix);
                int b = bytes[i] & 0xFF;
                out.append(d[b >>> 4]).append(d[b & 0x0F]);
                if (!suffix.isEmpty()) out.append(suffix);
            }
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        return out;
    }

    public byte[] parseHex(CharSequence string) {
        Objects.requireNonNull(string, "string");
        return parseHex(string, 0, string.length());
    }

    public byte[] parseHex(CharSequence string, int fromIndex, int toIndex) {
        Objects.requireNonNull(string, "string");
        Objects.checkFromToIndex(fromIndex, toIndex, string.length());
        int totalLen = toIndex - fromIndex;
        if (totalLen == 0) return new byte[0];
        int elemLen = prefix.length() + 2 + suffix.length();
        int step = elemLen + delimiter.length();
        if ((totalLen - elemLen) < 0 || (totalLen - elemLen) % step != 0) {
            throw new IllegalArgumentException("Input length does not match HexFormat parameters: " + totalLen);
        }
        int count = (totalLen - elemLen) / step + 1;
        byte[] result = new byte[count];
        int pos = fromIndex;
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                expectLiteral(string, pos, delimiter);
                pos += delimiter.length();
            }
            expectLiteral(string, pos, prefix);
            pos += prefix.length();
            int hi = fromHexDigit(string.charAt(pos++));
            int lo = fromHexDigit(string.charAt(pos++));
            result[i] = (byte) ((hi << 4) | lo);
            expectLiteral(string, pos, suffix);
            pos += suffix.length();
        }
        return result;
    }

    public byte[] parseHex(char[] chars, int fromIndex, int toIndex) {
        Objects.requireNonNull(chars, "chars");
        Objects.checkFromToIndex(fromIndex, toIndex, chars.length);
        return parseHex(new String(chars, fromIndex, toIndex - fromIndex));
    }

    private static void expectLiteral(CharSequence s, int pos, String expected) {
        for (int i = 0; i < expected.length(); i++) {
            if (s.charAt(pos + i) != expected.charAt(i)) {
                throw new IllegalArgumentException("Expected '" + expected + "' at index " + pos);
            }
        }
    }

    public char toLowHexDigit(int value) { return digits()[value & 0x0F]; }

    public char toHighHexDigit(int value) { return digits()[(value >>> 4) & 0x0F]; }

    public <A extends Appendable> A toHexDigits(A out, byte value) {
        Objects.requireNonNull(out, "out");
        char[] d = digits();
        try {
            out.append(d[(value >>> 4) & 0x0F]).append(d[value & 0x0F]);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        return out;
    }

    public String toHexDigits(byte value) {
        char[] d = digits();
        return new String(new char[]{d[(value >>> 4) & 0x0F], d[value & 0x0F]});
    }

    public String toHexDigits(char value) { return toHexDigits((short) value); }

    public String toHexDigits(short value) {
        char[] d = digits();
        return new String(new char[]{
                d[(value >>> 12) & 0x0F], d[(value >>> 8) & 0x0F],
                d[(value >>> 4) & 0x0F], d[value & 0x0F]
        });
    }

    public String toHexDigits(int value) {
        char[] d = digits();
        char[] out = new char[8];
        for (int i = 7; i >= 0; i--) {
            out[i] = d[value & 0x0F];
            value >>>= 4;
        }
        return new String(out);
    }

    public String toHexDigits(long value) {
        return toHexDigits(value, 16);
    }

    public String toHexDigits(long value, int digits) {
        if (digits < 0 || digits > 16) {
            throw new IllegalArgumentException("number of digits: " + digits);
        }
        if (digits == 0) return "";
        char[] d = digits();
        char[] out = new char[digits];
        for (int i = digits - 1; i >= 0; i--) {
            out[i] = d[(int) (value & 0x0FL)];
            value >>>= 4;
        }
        return new String(out);
    }

    public static boolean isHexDigit(int ch) {
        return (ch >= '0' && ch <= '9') || (ch >= 'a' && ch <= 'f') || (ch >= 'A' && ch <= 'F');
    }

    public static int fromHexDigit(int ch) {
        if (ch >= '0' && ch <= '9') return ch - '0';
        if (ch >= 'a' && ch <= 'f') return ch - 'a' + 10;
        if (ch >= 'A' && ch <= 'F') return ch - 'A' + 10;
        throw new NumberFormatException("not a hexadecimal digit: \"" + (char) ch + "\" = " + ch);
    }

    public static int fromHexDigits(CharSequence string) {
        Objects.requireNonNull(string, "string");
        return fromHexDigits(string, 0, string.length());
    }

    public static int fromHexDigits(CharSequence string, int fromIndex, int toIndex) {
        Objects.requireNonNull(string, "string");
        Objects.checkFromToIndex(fromIndex, toIndex, string.length());
        int len = toIndex - fromIndex;
        if (len > 8) throw new IllegalArgumentException("input length > 8: " + len);
        int val = 0;
        for (int i = fromIndex; i < toIndex; i++) {
            val = (val << 4) | fromHexDigit(string.charAt(i));
        }
        return val;
    }

    public static long fromHexDigitsToLong(CharSequence string) {
        Objects.requireNonNull(string, "string");
        return fromHexDigitsToLong(string, 0, string.length());
    }

    public static long fromHexDigitsToLong(CharSequence string, int fromIndex, int toIndex) {
        Objects.requireNonNull(string, "string");
        Objects.checkFromToIndex(fromIndex, toIndex, string.length());
        int len = toIndex - fromIndex;
        if (len > 16) throw new IllegalArgumentException("input length > 16: " + len);
        long val = 0L;
        for (int i = fromIndex; i < toIndex; i++) {
            val = (val << 4) | fromHexDigit(string.charAt(i));
        }
        return val;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof HexFormat other
                && upperCase == other.upperCase
                && delimiter.equals(other.delimiter)
                && prefix.equals(other.prefix)
                && suffix.equals(other.suffix);
    }

    @Override
    public int hashCode() {
        int h = Objects.hash(delimiter, prefix, suffix);
        return 31 * h + Boolean.hashCode(upperCase);
    }

    @Override
    public String toString() {
        return "uppercase: " + upperCase + ", delimiter: \"" + delimiter
                + "\", prefix: \"" + prefix + "\", suffix: \"" + suffix + "\"";
    }
}
