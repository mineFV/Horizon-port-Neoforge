package java.lang;

/** The model of java.lang.Character: boxes (valueOf's cache from 0 to 127 included). Its Unicode tables aren't modelled. */
public final class Character implements java.io.Serializable, Comparable<Character> {
    @SuppressWarnings("unchecked")
    public static final Class<Character> TYPE = (Class<Character>) Class.jPrimitive('C');

    public static final char MIN_VALUE = '\u0000';
    public static final char MAX_VALUE = '￿';
    private final char value;

    public Character(char value) {
        this.value = value;
    }

    private static final Character[] CACHE = new Character[128];

    static {
        for (int i = 0; i < CACHE.length; i++) CACHE[i] = new Character((char) i);
    }

    public static Character valueOf(char c) {
        if (c <= 127) return CACHE[c];
        return new Character(c);
    }

    public char charValue() {
        return value;
    }

    public static int hashCode(char value) {
        return value;
    }

    public int hashCode() {
        return value;
    }

    public boolean equals(Object obj) {
        return obj instanceof Character c && value == c.value;
    }

    public static int compare(char x, char y) {
        return x - y;
    }

    public int compareTo(Character other) {
        return compare(value, other.value);
    }

    public static String toString(char c) {
        return String.valueOf(c);
    }

    public String toString() {
        return String.valueOf(value);
    }

    public static boolean isHighSurrogate(char ch) {
        return ch >= '\uD800' && ch <= '\uDBFF';
    }

    public static boolean isLowSurrogate(char ch) {
        return ch >= '\uDC00' && ch <= '\uDFFF';
    }

    public static int toCodePoint(char high, char low) {
        return ((high << 10) + low) + (0x010000 - (0xD800 << 10) - 0xDC00);
    }

    public static boolean isSurrogate(char ch) {
        return ch >= '\uD800' && ch <= '\uDFFF';
    }

    public static boolean isSurrogatePair(char high, char low) {
        return isHighSurrogate(high) && isLowSurrogate(low);
    }

    public static int codePointAt(CharSequence seq, int index) {
        char c1 = seq.charAt(index);
        if (isHighSurrogate(c1) && index + 1 < seq.length()) {
            char c2 = seq.charAt(index + 1);
            if (isLowSurrogate(c2)) return toCodePoint(c1, c2);
        }
        return c1;
    }

    public static int codePointAt(char[] a, int index) {
        return codePointAt(a, index, a.length);
    }

    public static int codePointAt(char[] a, int index, int limit) {
        if (index < 0 || index >= limit || limit > a.length) {
            throw new ArrayIndexOutOfBoundsException();
        }
        char c1 = a[index];
        if (isHighSurrogate(c1) && index + 1 < limit) {
            char c2 = a[index + 1];
            if (isLowSurrogate(c2)) return toCodePoint(c1, c2);
        }
        return c1;
    }

    public static int codePointBefore(CharSequence seq, int index) {
        int i = index - 1;
        char c2 = seq.charAt(i);
        if (isLowSurrogate(c2) && i > 0) {
            char c1 = seq.charAt(i - 1);
            if (isHighSurrogate(c1)) return toCodePoint(c1, c2);
        }
        return c2;
    }

    public static int codePointBefore(char[] a, int index) {
        return codePointBefore(a, index, 0);
    }

    public static int codePointBefore(char[] a, int index, int start) {
        if (index <= start || start < 0 || index > a.length) {
            throw new ArrayIndexOutOfBoundsException();
        }
        int i = index - 1;
        char c2 = a[i];
        if (isLowSurrogate(c2) && i > start) {
            char c1 = a[i - 1];
            if (isHighSurrogate(c1)) return toCodePoint(c1, c2);
        }
        return c2;
    }

    public static int toChars(int codePoint, char[] dst, int dstIndex) {
        if (isBmpCodePoint(codePoint)) {
            dst[dstIndex] = (char) codePoint;
            return 1;
        }
        if (isValidCodePoint(codePoint)) {
            dst[dstIndex + 1] = lowSurrogate(codePoint);
            dst[dstIndex] = highSurrogate(codePoint);
            return 2;
        }
        throw new IllegalArgumentException("Not a valid Unicode code point: 0x".concat(upperHex(codePoint)));
    }

    public static int codePointCount(CharSequence seq, int beginIndex, int endIndex) {
        int len = seq.length();
        if (beginIndex < 0 || endIndex > len || beginIndex > endIndex) {
            throw new IndexOutOfBoundsException();
        }
        int count = endIndex - beginIndex;
        for (int i = beginIndex; i < endIndex; ) {
            if (isHighSurrogate(seq.charAt(i++)) && i < endIndex && isLowSurrogate(seq.charAt(i))) {
                count--;
                i++;
            }
        }
        return count;
    }

    public static int codePointCount(char[] a, int offset, int count) {
        if (count > a.length - offset || offset < 0 || count < 0) {
            throw new IndexOutOfBoundsException();
        }
        int end = offset + count;
        int n = count;
        for (int i = offset; i < end; ) {
            if (isHighSurrogate(a[i++]) && i < end && isLowSurrogate(a[i])) {
                n--;
                i++;
            }
        }
        return n;
    }

    public static int offsetByCodePoints(CharSequence seq, int index, int codePointOffset) {
        int len = seq.length();
        if (index < 0 || index > len) throw new IndexOutOfBoundsException();
        int pos = index;
        if (codePointOffset >= 0) {
            for (int step = 0; step < codePointOffset; step++) {
                if (pos >= len) throw new IndexOutOfBoundsException();
                if (isHighSurrogate(seq.charAt(pos++)) && pos < len && isLowSurrogate(seq.charAt(pos))) {
                    pos++;
                }
            }
        } else {
            for (int step = codePointOffset; step < 0; step++) {
                if (pos <= 0) throw new IndexOutOfBoundsException();
                if (isLowSurrogate(seq.charAt(--pos)) && pos > 0 && isHighSurrogate(seq.charAt(pos - 1))) {
                    pos--;
                }
            }
        }
        return pos;
    }

    public static int offsetByCodePoints(char[] a, int start, int count, int index, int codePointOffset) {
        if (count > a.length - start || start < 0 || count < 0 || index < start || index > start + count) {
            throw new IndexOutOfBoundsException();
        }
        int end = start + count;
        int pos = index;
        if (codePointOffset >= 0) {
            for (int step = 0; step < codePointOffset; step++) {
                if (pos >= end) throw new IndexOutOfBoundsException();
                if (isHighSurrogate(a[pos++]) && pos < end && isLowSurrogate(a[pos])) {
                    pos++;
                }
            }
        } else {
            for (int step = codePointOffset; step < 0; step++) {
                if (pos <= start) throw new IndexOutOfBoundsException();
                if (isLowSurrogate(a[--pos]) && pos > start && isHighSurrogate(a[pos - 1])) {
                    pos--;
                }
            }
        }
        return pos;
    }

    public static boolean isDefined(char ch) {
        return getType(ch) != UNASSIGNED;
    }

    public static boolean isDefined(int codePoint) {
        return getType(codePoint) != UNASSIGNED;
    }

    public static boolean isSpace(char ch) {
        return ch <= ' ' && (ch == ' ' || ch == '\t' || ch == '\n' || ch == '\f' || ch == '\r');
    }

    public static char reverseBytes(char ch) {
        return (char) (((ch & 0xff00) >>> 8) | (ch << 8));
    }

    // ---- Unicode: the tables of the JDK that builds the tool (tools/UnicodeTables.java) ----

    public static final int MIN_RADIX = 2;
    public static final int MAX_RADIX = 36;
    public static final char MIN_HIGH_SURROGATE = '\uD800';
    public static final char MAX_HIGH_SURROGATE = '\uDBFF';
    public static final char MIN_LOW_SURROGATE = '\uDC00';
    public static final char MAX_LOW_SURROGATE = '\uDFFF';
    public static final char MIN_SURROGATE = MIN_HIGH_SURROGATE;
    public static final char MAX_SURROGATE = MAX_LOW_SURROGATE;
    public static final int MIN_SUPPLEMENTARY_CODE_POINT = 0x010000;
    public static final int MIN_CODE_POINT = 0x000000;
    public static final int MAX_CODE_POINT = 0X10FFFF;
    public static final int SIZE = 16;
    public static final int BYTES = 2;

    public static final byte UNASSIGNED = 0;
    public static final byte UPPERCASE_LETTER = 1;
    public static final byte LOWERCASE_LETTER = 2;
    public static final byte TITLECASE_LETTER = 3;
    public static final byte MODIFIER_LETTER = 4;
    public static final byte OTHER_LETTER = 5;
    public static final byte NON_SPACING_MARK = 6;
    public static final byte ENCLOSING_MARK = 7;
    public static final byte COMBINING_SPACING_MARK = 8;
    public static final byte DECIMAL_DIGIT_NUMBER = 9;
    public static final byte LETTER_NUMBER = 10;
    public static final byte OTHER_NUMBER = 11;
    public static final byte SPACE_SEPARATOR = 12;
    public static final byte LINE_SEPARATOR = 13;
    public static final byte PARAGRAPH_SEPARATOR = 14;
    public static final byte CONTROL = 15;
    public static final byte FORMAT = 16;
    public static final byte PRIVATE_USE = 18;
    public static final byte SURROGATE = 19;
    public static final byte DASH_PUNCTUATION = 20;
    public static final byte START_PUNCTUATION = 21;
    public static final byte END_PUNCTUATION = 22;
    public static final byte CONNECTOR_PUNCTUATION = 23;
    public static final byte OTHER_PUNCTUATION = 24;
    public static final byte MATH_SYMBOL = 25;
    public static final byte CURRENCY_SYMBOL = 26;
    public static final byte MODIFIER_SYMBOL = 27;
    public static final byte OTHER_SYMBOL = 28;
    public static final byte INITIAL_QUOTE_PUNCTUATION = 29;
    public static final byte FINAL_QUOTE_PUNCTUATION = 30;

    public static int getType(int codePoint) {
        return jType(codePoint);
    }

    public static int getType(char ch) {
        return jType(ch);
    }

    public static int toLowerCase(int codePoint) {
        return jLower(codePoint);
    }

    public static char toLowerCase(char ch) {
        return (char) jLower(ch);
    }

    public static int toUpperCase(int codePoint) {
        return jUpper(codePoint);
    }

    public static char toUpperCase(char ch) {
        return (char) jUpper(ch);
    }

    public static boolean isLowerCase(int codePoint) {
        return jProperty(0, codePoint);
    }

    public static boolean isLowerCase(char ch) {
        return jProperty(0, ch);
    }

    public static boolean isUpperCase(int codePoint) {
        return jProperty(1, codePoint);
    }

    public static boolean isUpperCase(char ch) {
        return jProperty(1, ch);
    }

    public static boolean isAlphabetic(int codePoint) {
        return jProperty(2, codePoint);
    }

    public static boolean isTitleCase(int codePoint) {
        return getType(codePoint) == TITLECASE_LETTER;
    }

    public static boolean isTitleCase(char ch) {
        return getType(ch) == TITLECASE_LETTER;
    }

    public static boolean isLetter(int codePoint) {
        int t = getType(codePoint);
        return t >= UPPERCASE_LETTER && t <= OTHER_LETTER;
    }

    public static boolean isLetter(char ch) {
        return isLetter((int) ch);
    }

    public static boolean isDigit(int codePoint) {
        return getType(codePoint) == DECIMAL_DIGIT_NUMBER;
    }

    public static boolean isDigit(char ch) {
        return isDigit((int) ch);
    }

    public static boolean isLetterOrDigit(int codePoint) {
        return isLetter(codePoint) || isDigit(codePoint);
    }

    public static boolean isLetterOrDigit(char ch) {
        return isLetterOrDigit((int) ch);
    }

    public static boolean isSpaceChar(int codePoint) {
        int t = getType(codePoint);
        return t == SPACE_SEPARATOR || t == LINE_SEPARATOR || t == PARAGRAPH_SEPARATOR;
    }

    public static boolean isSpaceChar(char ch) {
        return isSpaceChar((int) ch);
    }

    /** A space separator but a non-breaking one, or one of the controls the specification lists. */
    public static boolean isWhitespace(int codePoint) {
        return (isSpaceChar(codePoint) && codePoint != 0x00A0 && codePoint != 0x2007 && codePoint != 0x202F) || (codePoint >= 0x9 && codePoint <= 0xD)
                || (codePoint >= 0x1C && codePoint <= 0x1F);
    }

    public static boolean isWhitespace(char ch) {
        return isWhitespace((int) ch);
    }

    public static boolean isISOControl(int codePoint) {
        return codePoint <= 0x9F && (codePoint >= 0x7F || (codePoint >>> 5 == 0));
    }

    public static boolean isISOControl(char ch) {
        return isISOControl((int) ch);
    }

    public static int digit(int codePoint, int radix) {
        if (radix < MIN_RADIX || radix > MAX_RADIX) return -1;
        int v = jDigit(codePoint);
        return v >= 0 && v < radix ? v : -1;
    }

    public static int digit(char ch, int radix) {
        return digit((int) ch, radix);
    }

    public static char forDigit(int digit, int radix) {
        if ((digit >= radix) || (digit < 0)) return '\0';
        if ((radix < MIN_RADIX) || (radix > MAX_RADIX)) return '\0';
        if (digit < 10) return (char) ('0' + digit);
        return (char) ('a' - 10 + digit);
    }

    public static boolean isValidCodePoint(int codePoint) {
        int plane = codePoint >>> 16;
        return plane < ((MAX_CODE_POINT + 1) >>> 16);
    }

    public static boolean isBmpCodePoint(int codePoint) {
        return codePoint >>> 16 == 0;
    }

    public static boolean isSupplementaryCodePoint(int codePoint) {
        return codePoint >= MIN_SUPPLEMENTARY_CODE_POINT && codePoint < MAX_CODE_POINT + 1;
    }

    public static int charCount(int codePoint) {
        return codePoint >= MIN_SUPPLEMENTARY_CODE_POINT ? 2 : 1;
    }

    public static char highSurrogate(int codePoint) {
        return (char) ((codePoint >>> 10) + (MIN_HIGH_SURROGATE - (MIN_SUPPLEMENTARY_CODE_POINT >>> 10)));
    }

    public static char lowSurrogate(int codePoint) {
        return (char) ((codePoint & 0x3ff) + MIN_LOW_SURROGATE);
    }

    public static char[] toChars(int codePoint) {
        if (isBmpCodePoint(codePoint)) return new char[] {(char) codePoint};
        if (isValidCodePoint(codePoint)) return new char[] {highSurrogate(codePoint), lowSurrogate(codePoint)};
        throw new IllegalArgumentException("Not a valid Unicode code point: 0x".concat(upperHex(codePoint)));
    }

    private static String upperHex(int value) {
        char[] digits = Integer.toHexString(value).toCharArray();
        for (int i = 0; i < digits.length; i++) if (digits[i] >= 'a') digits[i] = (char) (digits[i] - 32);
        return new String(digits);
    }

    public static String toString(int codePoint) {
        return new String(toChars(codePoint));
    }

    public static boolean isIdentifierIgnorable(char ch) {
        return isIdentifierIgnorable((int) ch);
    }

    public static boolean isIdentifierIgnorable(int codePoint) {
        if ((codePoint >= 0x0000 && codePoint <= 0x0008)
                || (codePoint >= 0x000E && codePoint <= 0x001B)
                || (codePoint >= 0x007F && codePoint <= 0x009F)) {
            return true;
        }
        return getType(codePoint) == FORMAT;
    }

    public static boolean isJavaIdentifierStart(char ch) {
        return isJavaIdentifierStart((int) ch);
    }

    public static boolean isJavaIdentifierStart(int codePoint) {
        int t = getType(codePoint);
        return isLetter(codePoint) || t == LETTER_NUMBER || t == CURRENCY_SYMBOL || t == CONNECTOR_PUNCTUATION;
    }

    public static boolean isJavaIdentifierPart(char ch) {
        return isJavaIdentifierPart((int) ch);
    }

    public static boolean isJavaIdentifierPart(int codePoint) {
        if (isJavaIdentifierStart(codePoint)) return true;
        int t = getType(codePoint);
        return t == DECIMAL_DIGIT_NUMBER || t == COMBINING_SPACING_MARK || t == NON_SPACING_MARK
                || isIdentifierIgnorable(codePoint);
    }

    public static boolean isUnicodeIdentifierStart(char ch) {
        return isUnicodeIdentifierStart((int) ch);
    }

    public static boolean isUnicodeIdentifierStart(int codePoint) {
        return isLetter(codePoint) || getType(codePoint) == LETTER_NUMBER;
    }

    public static boolean isUnicodeIdentifierPart(char ch) {
        return isUnicodeIdentifierPart((int) ch);
    }

    public static boolean isUnicodeIdentifierPart(int codePoint) {
        if (isUnicodeIdentifierStart(codePoint)) return true;
        int t = getType(codePoint);
        return t == CONNECTOR_PUNCTUATION || t == DECIMAL_DIGIT_NUMBER
                || t == COMBINING_SPACING_MARK || t == NON_SPACING_MARK
                || isIdentifierIgnorable(codePoint);
    }

    @Deprecated
    public static boolean isJavaLetter(char ch) {
        return isJavaIdentifierStart(ch);
    }

    @Deprecated
    public static boolean isJavaLetterOrDigit(char ch) {
        return isJavaIdentifierPart(ch);
    }

    public static int getNumericValue(char ch) {
        return getNumericValue((int) ch);
    }

    public static int getNumericValue(int codePoint) {
        int d = jDigit(codePoint);
        if (d >= 0) return d;
        return -1;
    }

    public static char toTitleCase(char ch) {
        return (char) toTitleCase((int) ch);
    }

    public static int toTitleCase(int codePoint) {
        return switch (codePoint) {
            case 0x01C4, 0x01C5, 0x01C6 -> 0x01C5;
            case 0x01C7, 0x01C8, 0x01C9 -> 0x01C8;
            case 0x01CA, 0x01CB, 0x01CC -> 0x01CB;
            case 0x01F1, 0x01F2, 0x01F3 -> 0x01F2;
            default -> toUpperCase(codePoint);
        };
    }

    public java.util.Optional<java.lang.constant.DynamicConstantDesc<Character>> describeConstable() {
        return java.util.Optional.of(java.lang.constant.DynamicConstantDesc.jBox(this));
    }

    public static boolean isIdeographic(int codePoint) {
        return (codePoint >= 0x4E00 && codePoint <= 0x9FFF)
                || (codePoint >= 0x3400 && codePoint <= 0x4DBF)
                || (codePoint >= 0xF900 && codePoint <= 0xFAFF)
                || (codePoint >= 0x20000 && codePoint <= 0x2FA1F)
                || (codePoint >= 0x30000 && codePoint <= 0x323AF)
                || codePoint == 0x3006 || codePoint == 0x3007 || (codePoint >= 0x3021 && codePoint <= 0x3029)
                || (codePoint >= 0x3038 && codePoint <= 0x303A);
    }

    public static boolean isMirrored(char ch) {
        return isMirrored((int) ch);
    }

    public static boolean isMirrored(int cp) {
        return switch (cp) {
            case '(', ')', '<', '>', '[', ']', '{', '}', '\u00AB', '\u00BB',
                 '\u2039', '\u203A', '\u2045', '\u2046', '\u2329', '\u232A',
                 '\u3008', '\u3009', '\u300A', '\u300B', '\u300C', '\u300D',
                 '\u300E', '\u300F', '\u3010', '\u3011', '\u3014', '\u3015',
                 '\uFF08', '\uFF09', '\uFF1C', '\uFF1E', '\uFF3B', '\uFF3D',
                 '\uFF5B', '\uFF5D' -> true;
            default -> false;
        };
    }

    public static byte getDirectionality(char ch) {
        return getDirectionality((int) ch);
    }

    public static byte getDirectionality(int cp) {
        if (!isValidCodePoint(cp)) return DIRECTIONALITY_UNDEFINED;
        int t = getType(cp);
        if (t == UNASSIGNED) return DIRECTIONALITY_UNDEFINED;
        if (cp == 0x000A || cp == 0x000D || cp == 0x001C || cp == 0x001D || cp == 0x001E || cp == 0x0085 || t == PARAGRAPH_SEPARATOR) {
            return DIRECTIONALITY_PARAGRAPH_SEPARATOR;
        }
        if (cp == 0x0009 || cp == 0x000B || cp == 0x001F) return DIRECTIONALITY_SEGMENT_SEPARATOR;
        if (cp == ' ' || cp == 0x000C || t == SPACE_SEPARATOR) return DIRECTIONALITY_WHITESPACE;
        if (t == CONTROL || t == FORMAT) return DIRECTIONALITY_BOUNDARY_NEUTRAL;
        if (t == NON_SPACING_MARK || t == ENCLOSING_MARK) return DIRECTIONALITY_NONSPACING_MARK;
        if (cp >= 0x0660 && cp <= 0x0669) return DIRECTIONALITY_ARABIC_NUMBER;
        if (cp >= '0' && cp <= '9' || t == DECIMAL_DIGIT_NUMBER) return DIRECTIONALITY_EUROPEAN_NUMBER;
        if (cp == '+' || cp == '-') return DIRECTIONALITY_EUROPEAN_NUMBER_SEPARATOR;
        if (cp == '#' || cp == '$' || cp == '%' || t == CURRENCY_SYMBOL) return DIRECTIONALITY_EUROPEAN_NUMBER_TERMINATOR;
        if (cp == ',' || cp == '.' || cp == ':' || cp == '/') return DIRECTIONALITY_COMMON_NUMBER_SEPARATOR;
        if ((cp >= 0x0590 && cp <= 0x05FF)) return DIRECTIONALITY_RIGHT_TO_LEFT;
        if ((cp >= 0x0600 && cp <= 0x06FF)) return DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC;
        if (isLetter(cp) || t == LETTER_NUMBER || t == COMBINING_SPACING_MARK) return DIRECTIONALITY_LEFT_TO_RIGHT;
        return DIRECTIONALITY_OTHER_NEUTRALS;
    }

    public static final byte DIRECTIONALITY_UNDEFINED = -1;
    public static final byte DIRECTIONALITY_LEFT_TO_RIGHT = 0;
    public static final byte DIRECTIONALITY_RIGHT_TO_LEFT = 1;
    public static final byte DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC = 2;
    public static final byte DIRECTIONALITY_EUROPEAN_NUMBER = 3;
    public static final byte DIRECTIONALITY_EUROPEAN_NUMBER_SEPARATOR = 4;
    public static final byte DIRECTIONALITY_EUROPEAN_NUMBER_TERMINATOR = 5;
    public static final byte DIRECTIONALITY_ARABIC_NUMBER = 6;
    public static final byte DIRECTIONALITY_COMMON_NUMBER_SEPARATOR = 7;
    public static final byte DIRECTIONALITY_NONSPACING_MARK = 8;
    public static final byte DIRECTIONALITY_BOUNDARY_NEUTRAL = 9;
    public static final byte DIRECTIONALITY_PARAGRAPH_SEPARATOR = 10;
    public static final byte DIRECTIONALITY_SEGMENT_SEPARATOR = 11;
    public static final byte DIRECTIONALITY_WHITESPACE = 12;
    public static final byte DIRECTIONALITY_OTHER_NEUTRALS = 13;
    public static final byte DIRECTIONALITY_LEFT_TO_RIGHT_EMBEDDING = 14;
    public static final byte DIRECTIONALITY_LEFT_TO_RIGHT_OVERRIDE = 15;
    public static final byte DIRECTIONALITY_RIGHT_TO_LEFT_EMBEDDING = 16;
    public static final byte DIRECTIONALITY_RIGHT_TO_LEFT_OVERRIDE = 17;
    public static final byte DIRECTIONALITY_POP_DIRECTIONAL_FORMAT = 18;
    public static final byte DIRECTIONALITY_LEFT_TO_RIGHT_ISOLATE = 19;
    public static final byte DIRECTIONALITY_RIGHT_TO_LEFT_ISOLATE = 20;
    public static final byte DIRECTIONALITY_FIRST_STRONG_ISOLATE = 21;
    public static final byte DIRECTIONALITY_POP_DIRECTIONAL_ISOLATE = 22;

    /** The code point's lower (upper) case as a text where it isn't its simple one, else null. Not the JDK's API. */
    static native String jLowerText(int codePoint);

    static native String jUpperText(int codePoint);

    /** String.toLowerCase's "cased" for a final sigma. Not the JDK's API. */
    static boolean jCased(int codePoint) {
        return jProperty(3, codePoint);
    }

    private static native int jType(int codePoint);

    private static native int jLower(int codePoint);

    private static native int jUpper(int codePoint);

    /** 0: lower case, 1: upper case, 2: alphabetic, 3: cased (for a final sigma). */
    private static native boolean jProperty(int which, int codePoint);

    /** Character.digit's value in radix 36, -1 for none. */
    private static native int jDigit(int codePoint);
}
