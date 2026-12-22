package java.lang;

/**
 * What Double.parseDouble and Float.parseFloat read, as Double.valueOf documents it: white space taken off as trim does,
 * an optional sign, then NaN, Infinity, or decimal digits with a point, an exponent and a type suffix. The value is the
 * nearest one, ties to even, which Rust's own parser gives (Double.jParse, Float.jParse). Its errors observed (a text
 * given as it came, white space too, as Java 25 gives it: Java 21 takes it off). Hexadecimal texts refuse.
 */
final class FloatingText {
    private FloatingText() {}

    /** The text as Rust reads it: its sign, digits, point and exponent, or NaN, inf, -inf. */
    static String read(String s) {
        String in = s.trim();
        int len = in.length();
        if (len == 0) throw new NumberFormatException("empty String");
        char first = in.charAt(0);
        int i = first == '-' || first == '+' ? 1 : 0;
        if (len - i == 3 && in.startsWith("NaN", i)) return "NaN";
        if (len - i == 8 && in.startsWith("Infinity", i)) return first == '-' ? "-inf" : "inf";
        if (len - i > 1 && in.charAt(i) == '0' && (in.charAt(i + 1) == 'x' || in.charAt(i + 1) == 'X')) {
            throw new UnsupportedOperationException("a hexadecimal floating-point text isn't modelled (horizon-port-neoforge): ".concat(in));
        }
        int digits = 0;
        boolean point = false;
        for (; i < len; i++) {
            char c = in.charAt(i);
            if (c == '.') {
                if (point) throw new NumberFormatException("multiple points");
                point = true;
            } else if (digit(c)) {
                digits++;
            } else {
                break;
            }
        }
        if (digits == 0) throw NumberFormatException.forInputString(s, 10);
        if (i < len && (in.charAt(i) == 'e' || in.charAt(i) == 'E')) {
            i++;
            if (i < len && (in.charAt(i) == '-' || in.charAt(i) == '+')) i++;
            if (i == len || !digit(in.charAt(i))) throw NumberFormatException.forInputString(s, 10);
            while (i < len && digit(in.charAt(i))) i++;
        }
        int end = i;
        if (i < len && (in.charAt(i) == 'f' || in.charAt(i) == 'F' || in.charAt(i) == 'd' || in.charAt(i) == 'D')) i++;
        if (i != len) throw NumberFormatException.forInputString(s, 10);
        return in.substring(0, end);
    }

    private static boolean digit(char c) {
        return c >= '0' && c <= '9';
    }
}
