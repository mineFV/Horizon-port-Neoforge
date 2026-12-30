package java.lang;

import java.util.Locale;

/**
 * The model of java.util.Formatter as String.format uses it, from its documentation: %b %s %c %d %x %o %f %% %n, their capital forms, arguments
 * by number, widths, precisions, and the flags - # + space 0 , (. A double's %f is its shortest decimal digits (Double.toString's) rounded half up.
 * Not modelled, and refused: %e %g %a %h, dates, big numbers, objects that format themselves, and flags that don't go together.
 */
final class Formats {
    private Formats() {}

    private static UnsupportedOperationException unknown(String specifier) {
        return new UnsupportedOperationException("String.format's " + specifier + " isn't modelled (horizon-port-neoforge)");
    }

    static String format(Locale locale, boolean given, String format, Object[] args) {
        return java.util.Formatter.jFormat(locale, given, format, args);
    }

    private static String padded(String text, int width, String flags, String specifier) {
        if (flags.contains("-") && width < 0) throw unknown(specifier);
        if (width <= text.length()) return text;
        String space = " ".repeat(width - text.length());
        return flags.contains("-") ? text + space : space + text;
    }

    private static String number(Object value, char how, char conversion, String flags, int width, int precision, String[] symbols, String specifier) {
        boolean left = flags.contains("-"), zeros = flags.contains("0"), plus = flags.contains("+"), blank = flags.contains(" "), grouped = flags.contains(","), brackets = flags.contains("("), other = flags.contains("#");
        if (left && zeros || plus && blank || (left || zeros) && width < 0 || how != 'f' && precision >= 0 || (how == 'x' || how == 'o') && grouped) throw unknown(specifier);
        if (value == null) return padded(how == 'f' && precision >= 0 && precision < 4 ? "null".substring(0, precision) : "null", width, left ? "-" : "", specifier);
        boolean negative;
        String body;
        boolean finite = true;
        if (how == 'f') {
            if (other) throw unknown(specifier);
            double v;
            if (value instanceof Double d) v = d;
            else if (value instanceof Float f) v = f;
            else if (value instanceof java.math.BigDecimal) throw unknown(specifier);
            else throw new java.util.IllegalFormatConversionException(conversion, value.getClass());
            negative = v < 0 || v == 0 && 1 / v < 0;
            finite = v - v == 0;
            if (Double.isNaN(v)) return padded("NaN", width, left ? "-" : "", specifier);
            body = !finite ? "Infinity" : rounded(Double.toString(Math.abs(v)), precision < 0 ? 6 : precision);
        } else {
            if (!(value instanceof Byte || value instanceof Short || value instanceof Integer || value instanceof Long)) {
                if (value instanceof java.math.BigInteger) throw unknown(specifier);
                throw new java.util.IllegalFormatConversionException(how, value.getClass());
            }
            long v = ((Number) value).longValue();
            if (how != 'd') {
                if (plus || blank || grouped || brackets) throw unknown(specifier);
                long bits = value instanceof Byte ? v & 0xFFL : value instanceof Short ? v & 0xFFFFL : value instanceof Integer ? v & 0xFFFFFFFFL : v;
                String digits = how == 'x' ? Long.toHexString(bits) : Long.toOctalString(bits), sign = other ? how == 'x' ? "0x" : "0" : "";
                if (zeros && width > sign.length() + digits.length()) digits = "0".repeat(width - sign.length() - digits.length()) + digits;
                return padded(sign + digits, width, left ? "-" : "", specifier);
            }
            if (other) throw unknown(specifier);
            negative = v < 0;
            body = Long.toString(v);
            if (negative) body = body.substring(1);
        }
        String before = negative ? brackets ? "(" : "-" : plus ? "+" : blank ? " " : "", after = negative && brackets ? ")" : "";
        if (finite) {
            int point = body.indexOf('.');
            String whole = point < 0 ? body : body.substring(0, point), part = point < 0 ? "" : body.substring(point + 1);
            int size = Integer.parseInt(symbols[3]);
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < whole.length(); i++) {
                if (grouped && size > 0 && i > 0 && (whole.length() - i) % size == 0) b.append(symbols[2]);
                b.append(local(whole.charAt(i), symbols[0]));
            }
            if (!part.isEmpty()) {
                b.append(symbols[1]);
                for (int i = 0; i < part.length(); i++) b.append(local(part.charAt(i), symbols[0]));
            }
            if (zeros) while (before.length() + b.length() + after.length() < width) b.insert(0, local('0', symbols[0]));
            body = b.toString();
        }
        return padded(before + body + after, width, left ? "-" : "", specifier);
    }

    private static char local(char digit, String zero) {
        return (char) (digit - '0' + zero.charAt(0));
    }

    /** A decimal text (Double.toString's: 12.5, 1.0E-5) with that many digits after its point, its last rounded half up. */
    private static String rounded(String text, int places) {
        int e = text.indexOf('E'), exponent = e < 0 ? 0 : Integer.parseInt(text.substring(e + 1));
        String mantissa = e < 0 ? text : text.substring(0, e);
        int point = mantissa.indexOf('.');
        String digits = mantissa.substring(0, point) + mantissa.substring(point + 1);
        // Where the point is in `digits`.
        point += exponent;
        if (point < 0) {
            digits = "0".repeat(-point) + digits;
            point = 0;
        }
        while (digits.length() < point) digits += "0";
        int keep = point + places;
        char[] kept = new char[keep + 1];
        kept[0] = '0';
        for (int i = 0; i < keep; i++) kept[i + 1] = i < digits.length() ? digits.charAt(i) : '0';
        if (keep < digits.length() && digits.charAt(keep) >= '5') {
            int i = keep;
            while (kept[i] == '9') kept[i--] = '0';
            kept[i]++;
        }
        String all = new String(kept);
        String whole = all.substring(0, point + 1);
        int first = 0;
        while (first < whole.length() - 1 && whole.charAt(first) == '0') first++;
        whole = whole.substring(first);
        return places == 0 ? whole : whole + "." + all.substring(point + 1);
    }
}
