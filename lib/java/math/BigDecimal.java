package java.math;

/**
 * The model of java.math.BigDecimal: a number read from its text and written plainly or as toString does, by its specification. Its
 * arithmetic isn't modelled.
 */
public class BigDecimal extends Number implements Comparable<BigDecimal> {
    /** The digits without their sign, no zero before them but for zero itself; how many are after the point. */
    private final String digits;
    private final int scale;
    private final boolean negative;

    public BigDecimal(String val) {
        int at = 0, end = val.length();
        boolean minus = false;
        if (end == 0) throw new NumberFormatException();
        if (val.charAt(0) == '-' || val.charAt(0) == '+') {
            minus = val.charAt(0) == '-';
            at = 1;
        }
        StringBuilder read = new StringBuilder();
        long after = 0, exponent = 0;
        boolean point = false;
        int found = 0;
        for (; at < end; at++) {
            char c = val.charAt(at);
            if (c == '.') {
                if (point) throw new NumberFormatException("Character array contains more than one decimal point.");
                point = true;
                continue;
            }
            if (c == 'e' || c == 'E') break;
            int d = Character.digit(c, 10);
            if (d < 0) throw new NumberFormatException("Character " + c + " is neither a decimal digit number, decimal point, nor \"e\" notation exponential mark.");
            found++;
            if (point) after++;
            if (d != 0 || !read.isEmpty()) read.append((char) ('0' + d));
        }
        if (at < end) {
            exponent = exponent(val, at + 1);
        }
        if (found == 0) throw new NumberFormatException("No digits found.");
        long s = after - exponent;
        if (s > Integer.MAX_VALUE || s < Integer.MIN_VALUE) throw new NumberFormatException("Exponent overflow.");
        this.digits = read.isEmpty() ? "0" : read.toString();
        this.scale = (int) s;
        this.negative = minus && !read.isEmpty();
    }

    private static long exponent(String val, int at) {
        int end = val.length();
        boolean minus = false;
        if (at < end && (val.charAt(at) == '-' || val.charAt(at) == '+')) {
            minus = val.charAt(at) == '-';
            at++;
        }
        if (at >= end) throw new NumberFormatException();
        while (end - at > 10 && Character.digit(val.charAt(at), 10) == 0) at++;
        if (end - at > 10) throw new NumberFormatException("Too many nonzero exponent digits.");
        long e = 0;
        for (; at < end; at++) {
            int d = Character.digit(val.charAt(at), 10);
            if (d < 0) throw new NumberFormatException("Not a digit.");
            e = e * 10 + d;
        }
        return minus ? -e : e;
    }

    public int scale() {
        return scale;
    }

    public int precision() {
        return digits.length();
    }

    public int signum() {
        return digits.equals("0") ? 0 : negative ? -1 : 1;
    }

    /** Without an exponent: zeros before it or after it as its scale says. */
    public String toPlainString() {
        StringBuilder b = new StringBuilder(negative ? "-" : "");
        if (scale == 0) return b.append(digits).toString();
        if (scale < 0) {
            if (digits.equals("0")) return "0";
            b.append(digits);
            for (int i = scale; i < 0; i++) b.append('0');
            return b.toString();
        }
        int before = digits.length() - scale;
        if (before > 0) return b.append(digits, 0, before).append('.').append(digits, before, digits.length()).toString();
        b.append("0.");
        for (int i = before; i < 0; i++) b.append('0');
        return b.append(digits).toString();
    }

    /** With an exponent where its specification says so: a scale below zero, or more than six zeros after the point. */
    @Override
    public String toString() {
        long adjusted = -(long) scale + (digits.length() - 1);
        if (scale >= 0 && adjusted >= -6) return toPlainString();
        StringBuilder b = new StringBuilder(negative ? "-" : "").append(digits.charAt(0));
        if (digits.length() > 1) b.append('.').append(digits, 1, digits.length());
        if (adjusted != 0) b.append('E').append(adjusted > 0 ? "+" : "").append(adjusted);
        return b.toString();
    }

    @Override
    public boolean equals(Object x) {
        return x instanceof BigDecimal o && o.scale == scale && o.negative == negative && o.digits.equals(digits);
    }

    private static UnsupportedOperationException refused() {
        return new UnsupportedOperationException("java.math.BigDecimal's arithmetic isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public int hashCode() {
        throw refused();
    }

    @Override
    public int compareTo(BigDecimal val) {
        throw refused();
    }

    @Override
    public int intValue() {
        throw refused();
    }

    @Override
    public long longValue() {
        throw refused();
    }

    @Override
    public float floatValue() {
        return Float.parseFloat(toString());
    }

    @Override
    public double doubleValue() {
        return Double.parseDouble(toString());
    }
}
