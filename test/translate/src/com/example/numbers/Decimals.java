package com.example.numbers;

/** Texts read as numbers: doubles and floats (Double.parseDouble), booleans, shorts and bytes. */
public final class Decimals {
    private Decimals() {}

    private static final String[] TEXTS = {"0", "-0", "+0.0", "1", "-1", "+1", "1.", ".5", "-.5", "1.e5", ".5e-3", "1e5", "1E+5", "1e-5", "12.5f", "12.5F", "12.5d", "12.5D", "3f", "  7.25\t\n", "0.1", "0.30000000000000004",
        "1e308", "1.7976931348623157e308", "1.7976931348623158e308", "1.7976931348623159e308", "1e309", "-1e309", "4.9e-324", "2.4703282292062327e-324", "2.4703282292062328e-324", "1e-400", "2.2250738585072014e-308", "2.2250738585072011e-308",
        "3.4028235e38", "3.4028235677973366e38", "3.402823567797337e38", "1.4e-45", "7.0064923216240853e-46", "7.0064923216240854e-46", "1.17549435e-38", "16777217", "16777216.5", "9007199254740993", "9007199254740992.5", "0.000000000000000000000000000001",
        "1e99999999999", "-1e99999999999", "1e-99999999999", "0e99999999999", "123456789012345678901234567890", "0.1234567890123456789012345678901234567890", "00012.50", "NaN", "-NaN", "+NaN", "Infinity", "-Infinity", "+Infinity",
        "", "   ", "+", "-", ".", "e5", "1e", "1e+", "1e5.5", "1.2.3", "..", " 1.2.x ", "-1..", "1.x.", " 1x ", "\u00001x", "--1", "+-1", "1 2", "1f2", "12ff", "nan", "inf", "infinity", "Infinityf", "NaNd", "1_000", "abc", "\u0661", "1,5", "true", "TRUE", "True", "false", "tru", "128", "127", "-128", "-129", "32767", "32768", "-32768", "-32769", "2147483648", "\u00a01"};

    public static int count() {
        return TEXTS.length;
    }

    private static String tried(java.util.function.Supplier<Object> read) {
        try {
            return String.valueOf(read.get());
        } catch (NumberFormatException e) {
            return e.toString();
        }
    }

    /** One text read as each. */
    public static String read(int i) {
        String t = TEXTS[i];
        return tried(() -> Double.doubleToRawLongBits(Double.parseDouble(t)) + " " + Double.valueOf(t)) + " | " + tried(() -> Float.floatToRawIntBits(Float.parseFloat(t)) + " " + Float.valueOf(t)) + " | "
            + Boolean.parseBoolean(t) + " " + (Boolean.valueOf(t) == Boolean.TRUE) + " | " + tried(() -> Short.parseShort(t)) + " " + tried(() -> Short.valueOf(t)) + " | " + tried(() -> Byte.parseByte(t)) + " " + tried(() -> Byte.valueOf(t));
    }

    /** What isn't a text at all. */
    public static String none() {
        String none = null;
        String s = Boolean.parseBoolean(none) + " ";
        try {
            s += Double.parseDouble(none);
        } catch (NullPointerException e) {
            s += "null";
        }
        try {
            s += Float.parseFloat(none);
        } catch (NullPointerException e) {
            s += " null";
        }
        return s + " " + tried(() -> Short.parseShort(none)) + " " + tried(() -> Byte.parseByte("7f", 16)) + " " + tried(() -> Byte.parseByte("80", 16)) + " " + tried(() -> Short.parseShort("zz", 36));
    }

    /** Texts made at random (their digits, point and exponent), their values' bits mixed together; the last one's shown. */
    public static String made(int seed, int n) {
        long at = seed * 0x9E3779B97F4A7C15L + 1, mixed = 0;
        String last = "";
        for (int k = 0; k < n; k++) {
            at ^= at << 13;
            at ^= at >>> 7;
            at ^= at << 17;
            StringBuilder b = new StringBuilder();
            if ((at & 1) != 0) b.append('-');
            int digits = 1 + (int) (at >>> 8 & 31), point = (int) (at >>> 16 & 31);
            long more = at;
            for (int i = 0; i < digits; i++) {
                if (i == point) b.append('.');
                more = more * 6364136223846793005L + 1442695040888963407L;
                b.append((char) ('0' + (int) ((more >>> 33) % 10)));
            }
            int e = (int) (at >>> 24 & 1023) - 512;
            if ((at & 6) != 0) b.append('e').append((at & 6) == 2 ? e : e % 50);
            last = b.toString();
            mixed = mixed * 31 + Double.doubleToRawLongBits(Double.parseDouble(last));
            mixed = mixed * 31 + Float.floatToRawIntBits(Float.parseFloat(last));
        }
        return mixed + " " + last + " " + Double.parseDouble(last) + " " + Float.parseFloat(last);
    }
}
