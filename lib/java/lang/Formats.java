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
        StringBuilder out = new StringBuilder();
        String[] symbols = null;
        int next = 0, last = -1;
        for (int i = 0; i < format.length();) {
            char c = format.charAt(i);
            if (c != '%') {
                out.append(c);
                i++;
                continue;
            }
            int start = i++;
            // Its number and a dollar, or its flags and its width.
            int number = 0, digits = i;
            while (digits < format.length() && format.charAt(digits) >= '0' && format.charAt(digits) <= '9') digits++;
            boolean numbered = digits > i && digits < format.length() && format.charAt(digits) == '$' && format.charAt(i) != '0';
            if (numbered) {
                number = Integer.parseInt(format.substring(i, digits));
                i = digits + 1;
            }
            String flags = "";
            boolean same = false;
            while (i < format.length() && "-#+ 0,(<".indexOf(format.charAt(i)) >= 0) {
                if (format.charAt(i) == '<') same = true;
                else flags += format.charAt(i);
                i++;
            }
            int width = -1, precision = -1;
            digits = i;
            while (digits < format.length() && format.charAt(digits) >= '0' && format.charAt(digits) <= '9') digits++;
            if (digits > i) {
                width = Integer.parseInt(format.substring(i, digits));
                i = digits;
            }
            if (i < format.length() && format.charAt(i) == '.') {
                digits = ++i;
                while (digits < format.length() && format.charAt(digits) >= '0' && format.charAt(digits) <= '9') digits++;
                if (digits == i) throw new java.util.UnknownFormatConversionException(i < format.length() ? "." : "%");
                precision = Integer.parseInt(format.substring(i, digits));
                i = digits;
            }
            if (i >= format.length()) {
                // Java 21 and 25 name another part of one that ends too soon.
                if (i > start + 1) throw unknown(format.substring(start));
                throw new java.util.UnknownFormatConversionException("%");
            }
            char conversion = format.charAt(i++);
            String specifier = format.substring(start, i);
            if (conversion == 'n') {
                if (width >= 0 || precision >= 0 || !flags.isEmpty()) throw unknown(specifier);
                out.append('\n');
                continue;
            }
            if (conversion == '%') {
                if (precision >= 0 || !flags.isEmpty() && !flags.equals("-")) throw unknown(specifier);
                out.append(padded("%", width, flags, specifier));
                continue;
            }
            if ("bBsScCdxXofF".indexOf(conversion) < 0) {
                if ("hHeEgGaAtT".indexOf(conversion) >= 0) throw unknown(specifier);
                throw new java.util.UnknownFormatConversionException(String.valueOf(conversion));
            }
            if (conversion == 'F') throw new java.util.UnknownFormatConversionException("F");
            int which = same ? last : numbered ? number - 1 : next++;
            last = which;
            if (which < 0 || args != null && which >= args.length) throw new java.util.MissingFormatArgumentException(specifier);
            Object value = args == null ? null : args[which];
            boolean capital = conversion >= 'A' && conversion <= 'Z';
            String text;
            char how = capital ? (char) (conversion + 32) : conversion;
            switch (how) {
                case 'b':
                case 's':
                    if (!flags.isEmpty() && !flags.equals("-")) throw unknown(specifier);
                    if (value instanceof java.util.Calendar) throw unknown(specifier);
                    text = how == 's' ? String.valueOf(value) : value instanceof Boolean b ? b.toString() : String.valueOf(value != null);
                    if (precision >= 0 && precision < text.length()) text = text.substring(0, precision);
                    text = padded(text, width, flags, specifier);
                    break;
                case 'c':
                    if (precision >= 0 || !flags.isEmpty() && (!flags.equals("-") || width < 0)) throw unknown(specifier);
                    if (value == null) text = "null";
                    else if (value instanceof Number n && !(value instanceof Double || value instanceof Float || value instanceof Long) && !Character.isValidCodePoint(n.intValue())) throw unknown(specifier);
                    else if (value instanceof Character one) text = one.toString();
                    else if (value instanceof Byte || value instanceof Short || value instanceof Integer) text = new String(Character.toChars(((Number) value).intValue()));
                    else throw new java.util.IllegalFormatConversionException(conversion, value.getClass());
                    text = padded(text, width, flags, specifier);
                    break;
                default:
                    if (value != null && symbols == null && (how == 'd' || how == 'f')) symbols = given && locale == null ? new String[] {"0", ".", ",", "3"} : java.text.NumberFormat.jSymbols(given ? locale : null);
                    text = number(value, how, conversion, flags, width, precision, symbols, specifier);
            }
            out.append(capital ? text.toUpperCase(given && locale != null ? locale : Locale.ROOT) : text);
        }
        return out.toString();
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
