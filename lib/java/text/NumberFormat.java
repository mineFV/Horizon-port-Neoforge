package java.text;

import java.util.Locale;

/**
 * The model of java.text.NumberFormat: a locale's integer and number instances (DecimalFormat, getInstance being the
 * number one), of a given locale or of the default one, which the JDK makes from the environment (Locale.Category
 * .FORMAT; on Linux, as lib/README.md says). Their texts of a long and of a double, and their getters. Not modelled:
 * parsing, the setters, the currency and percent instances, format(Object) and the field positions, a NumberFormat
 * of one's own. An instance whose locale the model has no data for, or whose default locale can't be told, is made,
 * and refuses when used.
 */
public abstract class NumberFormat extends Format {
    public static final int INTEGER_FIELD = 0;
    public static final int FRACTION_FIELD = 1;

    public static class Field extends Format.Field {
        public static final Field INTEGER = new Field("integer");
        public static final Field FRACTION = new Field("fraction");
        public static final Field EXPONENT = new Field("exponent");
        public static final Field DECIMAL_SEPARATOR = new Field("decimal separator");
        public static final Field SIGN = new Field("sign");
        public static final Field GROUPING_SEPARATOR = new Field("grouping separator");
        public static final Field EXPONENT_SYMBOL = new Field("exponent symbol");
        public static final Field PERCENT = new Field("percent");
        public static final Field PERMILLE = new Field("per mille");
        public static final Field CURRENCY = new Field("currency");
        public static final Field EXPONENT_SIGN = new Field("exponent sign");
        public static final Field PREFIX = new Field("prefix");
        public static final Field SUFFIX = new Field("suffix");

        protected Field(String name) {
            super(name);
        }
    }

    protected NumberFormat() {}

    @Override
    public StringBuffer format(Object number, StringBuffer toAppendTo, FieldPosition pos) {
        if (number instanceof Long || number instanceof Integer || number instanceof Short || number instanceof Byte) {
            return format(((Number) number).longValue(), toAppendTo, pos);
        }
        if (number instanceof Number n) {
            return format(n.doubleValue(), toAppendTo, pos);
        }
        throw new IllegalArgumentException("Cannot format given Object as a Number");
    }

    public StringBuffer format(double number, StringBuffer toAppendTo, FieldPosition pos) {
        int start = toAppendTo.length();
        String s = jText(number);
        toAppendTo.append(s);
        if (pos != null && (pos.matches(Field.INTEGER, INTEGER_FIELD))) {
            pos.setBeginIndex(start);
            int dot = s.indexOf('.');
            pos.setEndIndex(start + (dot >= 0 ? dot : s.length()));
        }
        return toAppendTo;
    }

    public StringBuffer format(long number, StringBuffer toAppendTo, FieldPosition pos) {
        int start = toAppendTo.length();
        String s = jText(number);
        toAppendTo.append(s);
        if (pos != null && (pos.matches(Field.INTEGER, INTEGER_FIELD))) {
            pos.setBeginIndex(start);
            pos.setEndIndex(start + s.length());
        }
        return toAppendTo;
    }

    public Number parse(String source) throws ParseException {
        ParsePosition pp = new ParsePosition(0);
        Number result = parse(source, pp);
        if (pp.getIndex() == 0) {
            throw new ParseException("Unparseable number: \"" + source + "\"", pp.getErrorIndex());
        }
        return result;
    }

    public Number parse(String source, ParsePosition parsePosition) {
        int pos = parsePosition.getIndex();
        int len = source.length();
        if (pos < 0 || pos >= len) {
            parsePosition.setErrorIndex(pos);
            return null;
        }
        int cur = pos;
        boolean neg = false;
        if (source.charAt(cur) == '-') { neg = true; cur++; }
        else if (source.charAt(cur) == '+') { cur++; }
        StringBuilder num = new StringBuilder();
        if (neg) num.append('-');
        boolean sawDigit = false;
        boolean sawDot = false;
        while (cur < len) {
            char c = source.charAt(cur);
            if (c >= '0' && c <= '9') {
                num.append(c);
                sawDigit = true;
                cur++;
            } else if (c == ',' && isGroupingUsed()) {
                cur++;
            } else if (c == '.' && !sawDot && !isParseIntegerOnly()) {
                num.append('.');
                sawDot = true;
                cur++;
            } else {
                break;
            }
        }
        if (!sawDigit) {
            parsePosition.setErrorIndex(pos);
            return null;
        }
        parsePosition.setIndex(cur);
        String text = num.toString();
        if (!sawDot) {
            try {
                return Long.valueOf(Long.parseLong(text));
            } catch (NumberFormatException ignored) {}
        }
        return Double.valueOf(Double.parseDouble(text));
    }

    @Override
    public final Object parseObject(String source, ParsePosition pos) {
        return parse(source, pos);
    }

    public final String format(double number) {
        return jText(number);
    }

    public final String format(long number) {
        return jText(number);
    }

    abstract String jText(double number);

    abstract String jText(long number);

    public static NumberFormat getInstance() {
        return getNumberInstance();
    }

    public static NumberFormat getInstance(Locale locale) {
        return getNumberInstance(locale);
    }

    public static NumberFormat getNumberInstance() {
        return new DecimalFormat(jDefaultKey(), false);
    }

    public static NumberFormat getNumberInstance(Locale locale) {
        return new DecimalFormat(key(locale), false);
    }

    public static NumberFormat getIntegerInstance() {
        return new DecimalFormat(jDefaultKey(), true);
    }

    public static NumberFormat getIntegerInstance(Locale locale) {
        return new DecimalFormat(key(locale), true);
    }

    public static NumberFormat getPercentInstance() {
        return getPercentInstance(Locale.ROOT);
    }

    public static NumberFormat getPercentInstance(Locale locale) {
        NumberFormat base = getIntegerInstance(locale);
        return new PercentNumberFormat(base);
    }

    private static final class PercentNumberFormat extends NumberFormat {
        private final NumberFormat base;

        PercentNumberFormat(NumberFormat base) { this.base = base; }

        @Override String jText(double number) { return base.jText(number * 100.0) + "%"; }
        @Override String jText(long number) { return base.jText(number * 100L) + "%"; }
        @Override public int getMaximumIntegerDigits() { return base.getMaximumIntegerDigits(); }
        @Override public int getMinimumIntegerDigits() { return base.getMinimumIntegerDigits(); }
        @Override public int getMaximumFractionDigits() { return 0; }
        @Override public int getMinimumFractionDigits() { return 0; }
        @Override public boolean isGroupingUsed() { return base.isGroupingUsed(); }
        @Override public boolean isParseIntegerOnly() { return false; }
    }

    /** A locale's key in the model's data: "language_script_country" (the model's Locale has no script). */
    static String key(Locale locale) {
        return locale.getLanguage() + "__" + locale.getCountry();
    }

    public abstract int getMaximumIntegerDigits();

    public abstract int getMinimumIntegerDigits();

    public abstract int getMaximumFractionDigits();

    public abstract int getMinimumFractionDigits();

    public abstract boolean isGroupingUsed();

    public abstract boolean isParseIntegerOnly();

    /** Not the JDK's: a locale's zero digit, decimal separator, grouping separator and grouping size (the default format locale's, for null), for String.format. */
    public static String[] jSymbols(Locale locale) {
        return new DecimalFormat(locale == null ? jDefaultKey() : key(locale), false).jSymbols();
    }

    /** The default format locale's key, or "!" and why it can't be told (Library, jnative_number_default_key). */
    static native String jDefaultKey();

    /** A key's record (numbers.rs): the integer instance's fields, U+0001, the number instance's; null where none. */
    static native String jData(String key);
}
