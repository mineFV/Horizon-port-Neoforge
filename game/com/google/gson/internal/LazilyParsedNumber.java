package com.google.gson.internal;

/**
 * The stand-in for Gson's LazilyParsedNumber (Apache 2.0): a number kept as its text, as JSON is read, parsed when it is
 * asked. As an int: Integer.parseInt's, else Long.parseLong's low bits, else its whole part's low bits, as BigDecimal
 * gives them. Observed (JsonProbe).
 */
public final class LazilyParsedNumber extends Number {
    private final String value;

    public LazilyParsedNumber(String value) {
        this.value = value;
    }

    @Override
    public int intValue() {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return (int) longValue();
        }
    }

    @Override
    public long longValue() {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return horizonWhole(value);
        }
    }

    @Override
    public float floatValue() {
        return Float.parseFloat(value);
    }

    @Override
    public double doubleValue() {
        return Double.parseDouble(value);
    }

    @Override
    public String toString() {
        return value;
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        return this == obj || obj instanceof LazilyParsedNumber other && value.equals(other.value);
    }

    /**
     * The low 64 bits of a decimal text's whole part, negated below zero: what BigDecimal.longValue gives. The text must
     * be a decimal with ASCII digits, its exponent within an int: any other (BigDecimal's messages) refuses.
     */
    private static long horizonWhole(String text) {
        int end = text.length(), i = 0;
        boolean minus = end > 0 && text.charAt(0) == '-';
        if (end > 0 && (minus || text.charAt(0) == '+')) i = 1;
        int from = i, digits = 0, point = -1;
        for (; i < end; i++) {
            char c = text.charAt(i);
            if (c >= '0' && c <= '9') digits++;
            else if (c == '.' && point < 0) point = i;
            else break;
        }
        int until = i;
        long exponent = 0;
        boolean read = digits > 0;
        if (read && i < end && (text.charAt(i) == 'e' || text.charAt(i) == 'E')) {
            boolean down = false;
            i++;
            if (i < end && (text.charAt(i) == '-' || text.charAt(i) == '+')) down = text.charAt(i++) == '-';
            int first = i;
            for (; i < end && text.charAt(i) >= '0' && text.charAt(i) <= '9' && exponent <= Integer.MAX_VALUE; i++) exponent = exponent * 10 + (text.charAt(i) - '0');
            read = i > first && exponent <= Integer.MAX_VALUE;
            if (down) exponent = -exponent;
        }
        if (!read || i < end) {
            throw new UnsupportedOperationException("a number whose text BigDecimal wouldn't read isn't modelled (horizon-port-neoforge): " + text);
        }
        // How many of its digits are the whole part's, then as many zeros as it has more places: ten times 64 is no bit left.
        long places = (point < 0 ? digits : point - from) + exponent;
        long whole = 0;
        for (int k = from; k < until && places > 0; k++) {
            if (k == point) continue;
            whole = whole * 10 + (text.charAt(k) - '0');
            places--;
        }
        for (int k = 0; k < 64 && places > 0; k++, places--) whole *= 10;
        return minus ? -whole : whole;
    }
}
