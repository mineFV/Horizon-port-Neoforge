package java.lang;

/**
 * The model of java.lang.String: its UTF-16 units in a char array, its hash as the API specifies it. The exceptions
 * it throws carry the messages of the JDK the tests run on. Case conversions are the root locale's (the model's
 * Locale has no other rules), with the JDK's final sigma; the no-argument ones (the default locale) aren't
 * modelled, nor regular expressions, decoding; formatting is Formats'.
 */
public final class String implements java.io.Serializable, Comparable<String>, CharSequence {
    public static final java.util.Comparator<String> CASE_INSENSITIVE_ORDER = new CaseInsensitiveComparator();

    private static final class CaseInsensitiveComparator implements java.util.Comparator<String>, java.io.Serializable {
        @Override
        public int compare(String s1, String s2) {
            return s1.compareToIgnoreCase(s2);
        }
    }

    private final char[] value;
    private int hash;
    private boolean hashIsZero;

    public String() {
        this.value = new char[0];
    }

    public String(String original) {
        this.value = original.value;
        this.hash = original.hash;
        this.hashIsZero = original.hashIsZero;
    }

    public String(char[] value) {
        this(value, 0, value.length);
    }

    public String(char[] value, int offset, int count) {
        int length = value.length;
        if ((offset | count) < 0 || offset > length - count) {
            throw new StringIndexOutOfBoundsException("Range [".concat(Integer.toString(offset)).concat(", ").concat(Integer.toString(offset))
                    .concat(" + ").concat(Integer.toString(count)).concat(") out of bounds for length ").concat(Integer.toString(length)));
        }
        char[] copy = new char[count];
        for (int i = 0; i < count; i++) copy[i] = value[offset + i];
        this.value = copy;
    }

    public String(byte[] bytes, int offset, int length, java.nio.charset.Charset charset) {
        java.util.Objects.requireNonNull(charset);
        this.value = charset.jDecode(bytes, offset, length);
    }

    public String(byte[] bytes, java.nio.charset.Charset charset) {
        this(bytes, 0, bytes.length, charset);
    }

    public String(byte[] bytes, int offset, int length, String charsetName) throws java.io.UnsupportedEncodingException {
        this(bytes, offset, length, lookupCharset(charsetName));
    }

    public String(byte[] bytes, String charsetName) throws java.io.UnsupportedEncodingException {
        this(bytes, 0, bytes.length, charsetName);
    }

    private static java.nio.charset.Charset lookupCharset(String charsetName) throws java.io.UnsupportedEncodingException {
        if (charsetName == null) throw new NullPointerException();
        try {
            return java.nio.charset.Charset.forName(charsetName);
        } catch (java.nio.charset.IllegalCharsetNameException | java.nio.charset.UnsupportedCharsetException e) {
            throw new java.io.UnsupportedEncodingException(charsetName);
        }
    }

    public String(byte[] bytes, int offset, int length) {
        this(bytes, offset, length, java.nio.charset.StandardCharsets.UTF_8);
    }

    public String(byte[] bytes) {
        this(bytes, 0, bytes.length, java.nio.charset.StandardCharsets.UTF_8);
    }

    public String(StringBuilder builder) {
        this.value = builder.toString().value;
    }

    public String(StringBuffer buffer) {
        this.value = buffer.toString().value;
    }

    public String(int[] codePoints, int offset, int count) {
        java.util.Objects.checkFromIndexSize(offset, count, codePoints.length);
        int charLen = 0;
        for (int i = 0; i < count; i++) {
            int cp = codePoints[offset + i];
            if (!Character.isValidCodePoint(cp)) {
                throw new IllegalArgumentException("Not a valid Unicode code point: 0x" + Integer.toHexString(cp));
            }
            charLen += Character.charCount(cp);
        }
        char[] out = new char[charLen];
        int p = 0;
        for (int i = 0; i < count; i++) {
            int cp = codePoints[offset + i];
            if (Character.isBmpCodePoint(cp)) {
                out[p++] = (char) cp;
            } else {
                out[p++] = Character.highSurrogate(cp);
                out[p++] = Character.lowSurrogate(cp);
            }
        }
        this.value = out;
    }

    /** A string over these units, which nothing else changes (the model's own, and the translator's). */
    String(char[] value, boolean shared) {
        this.value = value;
    }

    public int length() {
        return value.length;
    }

    public boolean isEmpty() {
        return value.length == 0;
    }

    public char charAt(int index) {
        if (index < 0 || index >= value.length) throw new StringIndexOutOfBoundsException(outOfBounds(index, value.length));
        return value[index];
    }

    /** The code point at index: a surrogate pair's, from its high surrogate. */
    public int codePointAt(int index) {
        char high = charAt(index);
        if (Character.isHighSurrogate(high) && index + 1 < value.length) {
            char low = value[index + 1];
            if (Character.isLowSurrogate(low)) return ((high - 0xD800) << 10) + (low - 0xDC00) + 0x10000;
        }
        return high;
    }

    static String outOfBounds(int index, int length) {
        return "Index ".concat(Integer.toString(index)).concat(" out of bounds for length ").concat(Integer.toString(length));
    }

    static String range(int begin, int end, int length) {
        return "Range [".concat(Integer.toString(begin)).concat(", ").concat(Integer.toString(end)).concat(") out of bounds for length ")
                .concat(Integer.toString(length));
    }

    public boolean equals(Object anObject) {
        if (this == anObject) return true;
        if (anObject instanceof String other) {
            char[] a = value, b = other.value;
            if (a.length != b.length) return false;
            for (int i = 0; i < a.length; i++) if (a[i] != b[i]) return false;
            return true;
        }
        return false;
    }

    public int hashCode() {
        int h = hash;
        if (h == 0 && !hashIsZero) {
            for (char c : value) h = 31 * h + c;
            if (h == 0) hashIsZero = true;
            else hash = h;
        }
        return h;
    }

    public int compareTo(String other) {
        char[] a = value, b = other.value;
        int n = Math.min(a.length, b.length);
        for (int i = 0; i < n; i++) {
            if (a[i] != b[i]) return a[i] - b[i];
        }
        return a.length - b.length;
    }

    public String concat(String str) {
        if (str.isEmpty()) return this;
        char[] out = new char[value.length + str.value.length];
        for (int i = 0; i < value.length; i++) out[i] = value[i];
        for (int i = 0; i < str.value.length; i++) out[value.length + i] = str.value[i];
        return new String(out, true);
    }

    public String substring(int beginIndex) {
        return substring(beginIndex, value.length);
    }

    public String substring(int beginIndex, int endIndex) {
        int length = value.length;
        if (beginIndex < 0 || beginIndex > endIndex || endIndex > length) throw new StringIndexOutOfBoundsException(range(beginIndex, endIndex, length));
        if (beginIndex == 0 && endIndex == length) return this;
        char[] out = new char[endIndex - beginIndex];
        for (int i = beginIndex; i < endIndex; i++) out[i - beginIndex] = value[i];
        return new String(out, true);
    }

    public int indexOf(int ch) {
        return indexOf(ch, 0);
    }

    public int indexOf(int ch, int fromIndex) {
        return indexOf(ch, fromIndex, value.length);
    }

    public int indexOf(int ch, int beginIndex, int endIndex) {
        java.util.Objects.checkFromToIndex(beginIndex, endIndex, value.length);
        if (ch >= 0 && ch < 0x10000) {
            for (int i = beginIndex; i < endIndex; i++) if (value[i] == ch) return i;
            return -1;
        }
        if (ch < 0 || ch > 0x10FFFF) return -1;
        char high = Character.highSurrogate(ch), low = Character.lowSurrogate(ch);
        for (int i = beginIndex; i < endIndex - 1; i++) if (value[i] == high && value[i + 1] == low) return i;
        return -1;
    }

    public int lastIndexOf(int ch) {
        return lastIndexOf(ch, value.length - 1);
    }

    public int lastIndexOf(int ch, int fromIndex) {
        if (ch >= 0 && ch < 0x10000) {
            int start = Math.min(fromIndex, value.length - 1);
            for (int i = start; i >= 0; i--) if (value[i] == ch) return i;
            return -1;
        }
        if (ch < 0 || ch > 0x10FFFF) return -1;
        char high = Character.highSurrogate(ch), low = Character.lowSurrogate(ch);
        int start = Math.min(fromIndex, value.length - 2);
        for (int i = start; i >= 0; i--) if (value[i] == high && value[i + 1] == low) return i;
        return -1;
    }

    public int indexOf(String str) {
        return indexOf(str, 0);
    }

    public int indexOf(String str, int fromIndex) {
        char[] s = str.value;
        if (fromIndex < 0) fromIndex = 0;
        if (fromIndex > value.length) return s.length == 0 ? value.length : -1;
        for (int i = fromIndex; i <= value.length - s.length; i++) {
            if (regionMatches(i, s)) return i;
        }
        return -1;
    }

    public int indexOf(String str, int beginIndex, int endIndex) {
        java.util.Objects.requireNonNull(str);
        java.util.Objects.checkFromToIndex(beginIndex, endIndex, value.length);
        char[] s = str.value;
        int limit = endIndex - s.length;
        for (int i = beginIndex; i <= limit; i++) {
            if (regionMatches(i, s)) return i;
        }
        return -1;
    }

    private boolean regionMatches(int at, char[] s) {
        for (int k = 0; k < s.length; k++) if (value[at + k] != s[k]) return false;
        return true;
    }

    public boolean startsWith(String prefix, int toffset) {
        if (toffset < 0 || toffset > value.length - prefix.value.length) return false;
        return regionMatches(toffset, prefix.value);
    }

    public boolean startsWith(String prefix) {
        return startsWith(prefix, 0);
    }

    public boolean endsWith(String suffix) {
        return startsWith(suffix, value.length - suffix.value.length);
    }

    public boolean contains(CharSequence s) {
        return indexOf(s.toString()) >= 0;
    }

    public String replace(char oldChar, char newChar) {
        if (oldChar == newChar) return this;
        int i = indexOf(oldChar);
        if (i < 0) return this;
        char[] out = new char[value.length];
        for (int k = 0; k < value.length; k++) out[k] = value[k] == oldChar ? newChar : value[k];
        return new String(out, true);
    }

    public char[] toCharArray() {
        char[] out = new char[value.length];
        for (int i = 0; i < value.length; i++) out[i] = value[i];
        return out;
    }

    public String trim() {
        int begin = 0, end = value.length;
        while (begin < end && value[begin] <= ' ') begin++;
        while (end > begin && value[end - 1] <= ' ') end--;
        return begin > 0 || end < value.length ? substring(begin, end) : this;
    }

    public String repeat(int count) {
        if (count < 0) throw new IllegalArgumentException("count is negative: ".concat(Integer.toString(count)));
        if (count == 1) return this;
        char[] out = new char[value.length * count];
        for (int r = 0; r < count; r++) for (int i = 0; i < value.length; i++) out[r * value.length + i] = value[i];
        return new String(out, true);
    }

    public String toString() {
        return this;
    }

    public native String intern();

    public static String valueOf(Object obj) {
        return obj == null ? "null" : obj.toString();
    }

    public static String valueOf(char[] data) {
        return new String(data);
    }

    public static String valueOf(char[] data, int offset, int count) {
        return new String(data, offset, count);
    }

    public static String valueOf(boolean b) {
        return b ? "true" : "false";
    }

    public static String valueOf(char c) {
        return new String(new char[] {c}, true);
    }

    public static String valueOf(int i) {
        return Integer.toString(i);
    }

    public static String valueOf(long l) {
        return Long.toString(l);
    }

    public static String valueOf(float f) {
        return floatText(f);
    }

    public static String valueOf(double d) {
        return doubleText(d);
    }

    /** Float.toString and Double.toString: the shortest decimal that reads back as the value, as the JDK writes it. */
    static native String floatText(float f);

    static native String doubleText(double d);

    /** A String value in a string concatenation: itself, or "null". */
    static String jtext(String s) {
        return s == null ? "null" : s;
    }

    /** What a string concatenation (invokedynamic makeConcatWithConstants) makes of its parts, already texts. */
    static String jconcat(String[] parts) {
        int n = 0;
        for (String p : parts) n += p.value.length;
        char[] out = new char[n];
        int at = 0;
        for (String p : parts) {
            for (char c : p.value) out[at++] = c;
        }
        return new String(out, true);
    }

    public byte[] getBytes(java.nio.charset.Charset charset) {
        if (charset == null) throw new NullPointerException();
        return charset.jEncode(value);
    }

    public byte[] getBytes(String charsetName) throws java.io.UnsupportedEncodingException {
        return lookupCharset(charsetName).jEncode(value);
    }

    /** In the default charset: UTF-8, as the JDK's has been since Java 18 (JEP 400). */
    public byte[] getBytes() {
        return java.nio.charset.StandardCharsets.UTF_8.jEncode(value);
    }

    // ---- case, code points, joining ----

    public int codePointBefore(int index) {
        int i = index - 1;
        if (i < 0 || i >= value.length) throw new StringIndexOutOfBoundsException("Index " .concat(Integer.toString(index)).concat(" out of bounds for length ").concat(Integer.toString(value.length)));
        char low = value[i];
        if (Character.isLowSurrogate(low) && i > 0 && Character.isHighSurrogate(value[i - 1])) return Character.toCodePoint(value[i - 1], low);
        return low;
    }

    public int codePointCount(int beginIndex, int endIndex) {
        if (beginIndex < 0 || beginIndex > endIndex || endIndex > value.length) {
            throw new IndexOutOfBoundsException("begin ".concat(Integer.toString(beginIndex)).concat(", end ").concat(Integer.toString(endIndex)).concat(", length ")
                    .concat(Integer.toString(value.length)));
        }
        int n = endIndex - beginIndex;
        for (int i = beginIndex; i < endIndex - 1; i++) {
            if (Character.isHighSurrogate(value[i]) && Character.isLowSurrogate(value[i + 1])) {
                n--;
                i++;
            }
        }
        return n;
    }

    /** As the root locale lowers it: the same String when nothing changes and it holds no surrogate (as the JDK's). */
    public static String format(String format, Object... args) {
        return Formats.format(null, false, format, args);
    }

    public static String format(java.util.Locale l, String format, Object... args) {
        return Formats.format(l, true, format, args);
    }

    public String formatted(Object... args) {
        return Formats.format(null, false, this, args);
    }

    public String toLowerCase(java.util.Locale locale) {
        if (locale == null) throw new NullPointerException();
        int len = value.length;
        int first = 0;
        for (; first < len; first++) {
            char c = value[first];
            if (Character.isSurrogate(c) || c != Character.toLowerCase(c) || Character.jLowerText(c) != null) break;
        }
        if (first == len) return this;
        StringBuilder b = new StringBuilder(len);
        for (int i = 0; i < first; i++) b.append(value[i]);
        for (int i = first; i < len; ) {
            int cp = WordBreaks.codePointAt(value, i);
            if (cp == 0x03A3) {
                b.append(finalCased(i) ? '\u03C2' : '\u03C3');
            } else {
                String text = Character.jLowerText(cp);
                if (text != null) b.append(text);
                else b.appendCodePoint(Character.toLowerCase(cp));
            }
            i += Character.charCount(cp);
        }
        return b.toString();
    }

    /** A capital sigma at index ends a word: a cased letter before it in its word, none after it (the JDK's test). */
    private boolean finalCased(int index) {
        int ch;
        for (int i = index; (i >= 0) && !WordBreaks.isBoundary(value, i); i -= Character.charCount(ch)) {
            ch = codePointBefore(i);
            if (Character.jCased(ch)) {
                int len = value.length;
                for (i = index + Character.charCount(WordBreaks.codePointAt(value, index)); (i < len) && !WordBreaks.isBoundary(value, i); i += Character.charCount(ch)) {
                    ch = WordBreaks.codePointAt(value, i);
                    if (Character.jCased(ch)) return false;
                }
                return true;
            }
        }
        return false;
    }

    /** As the root locale raises it (ß is SS): the same String when nothing changes and it holds no surrogate. */
    public String toUpperCase(java.util.Locale locale) {
        if (locale == null) throw new NullPointerException();
        int len = value.length;
        int first = 0;
        for (; first < len; first++) {
            char c = value[first];
            if (Character.isSurrogate(c) || c != Character.toUpperCase(c) || Character.jUpperText(c) != null) break;
        }
        if (first == len) return this;
        StringBuilder b = new StringBuilder(len);
        for (int i = 0; i < first; i++) b.append(value[i]);
        for (int i = first; i < len; ) {
            int cp = WordBreaks.codePointAt(value, i);
            String text = Character.jUpperText(cp);
            if (text != null) b.append(text);
            else b.appendCodePoint(Character.toUpperCase(cp));
            i += Character.charCount(cp);
        }
        return b.toString();
    }

    public boolean equalsIgnoreCase(String anotherString) {
        return (this == anotherString) ? true : (anotherString != null) && (anotherString.value.length == value.length) && regionMatches(true, 0, anotherString, 0, value.length);
    }

    public boolean regionMatches(int toffset, String other, int ooffset, int len) {
        return regionMatches(false, toffset, other, ooffset, len);
    }

    /** Ignoring case, by code points: equal, or equal raised, or equal raised then lowered (as the JDK's since 16). */
    public boolean regionMatches(boolean ignoreCase, int toffset, String other, int ooffset, int len) {
        if ((ooffset < 0) || (toffset < 0) || (toffset > (long) value.length - len) || (ooffset > (long) other.value.length - len)) return false;
        if (!ignoreCase) {
            for (int k = 0; k < len; k++) if (value[toffset + k] != other.value[ooffset + k]) return false;
            return true;
        }
        int tstart = toffset, ostart = ooffset;
        int tlast = toffset + len;
        while (toffset < tlast) {
            char c1 = value[toffset++];
            char c2 = other.value[ooffset++];
            if (c1 == c2) continue;
            int cp1 = c1, cp2 = c2;
            if (Character.isHighSurrogate(c1) && Character.isHighSurrogate(c2) && toffset < tlast && Character.isLowSurrogate(value[toffset])
                    && Character.isLowSurrogate(other.value[ooffset])) {
                cp1 = Character.toCodePoint(c1, value[toffset++]);
                cp2 = Character.toCodePoint(c2, other.value[ooffset++]);
            } else if (Character.isLowSurrogate(c1) && Character.isLowSurrogate(c2) && toffset - 2 >= tstart && ooffset - 2 >= ostart
                    && Character.isHighSurrogate(value[toffset - 2]) && Character.isHighSurrogate(other.value[ooffset - 2])) {
                // The pairs differ in their low halves: compared as code points.
                cp1 = Character.toCodePoint(value[toffset - 2], c1);
                cp2 = Character.toCodePoint(other.value[ooffset - 2], c2);
            }
            if (cp1 == cp2) continue;
            int u1 = Character.toUpperCase(cp1);
            int u2 = Character.toUpperCase(cp2);
            if (u1 == u2) continue;
            if (Character.toLowerCase(u1) == Character.toLowerCase(u2)) continue;
            return false;
        }
        return true;
    }

    public int compareToIgnoreCase(String str) {
        int n1 = value.length, n2 = str.value.length;
        int lim = Math.min(n1, n2);
        for (int k = 0; k < lim; k++) {
            char c1 = value[k], c2 = str.value[k];
            if (c1 != c2) {
                int cp1 = c1, cp2 = c2;
                if (Character.isHighSurrogate(c1) && Character.isHighSurrogate(c2) && k + 1 < lim && Character.isLowSurrogate(value[k + 1]) && Character.isLowSurrogate(str.value[k + 1])) {
                    cp1 = Character.toCodePoint(c1, value[k + 1]);
                    cp2 = Character.toCodePoint(c2, str.value[k + 1]);
                    k++;
                } else if (Character.isLowSurrogate(c1) && Character.isLowSurrogate(c2) && k > 0 && Character.isHighSurrogate(value[k - 1]) && Character.isHighSurrogate(str.value[k - 1])) {
                    cp1 = Character.toCodePoint(value[k - 1], c1);
                    cp2 = Character.toCodePoint(str.value[k - 1], c2);
                }
                cp1 = Character.toUpperCase(cp1);
                cp2 = Character.toUpperCase(cp2);
                if (cp1 != cp2) {
                    cp1 = Character.toLowerCase(cp1);
                    cp2 = Character.toLowerCase(cp2);
                    if (cp1 != cp2) return cp1 - cp2;
                }
            }
        }
        return n1 - n2;
    }

    public boolean matches(String regex) {
        return java.util.regex.Pattern.matches(regex, this);
    }

    public String replaceFirst(String regex, String replacement) {
        return java.util.regex.Pattern.compile(regex).matcher(this).replaceFirst(replacement);
    }

    public String replaceAll(String regex, String replacement) {
        return java.util.regex.Pattern.compile(regex).matcher(this).replaceAll(replacement);
    }

    /** Every occurrence, from the left; an empty target puts the replacement around every unit. */
    public String replace(CharSequence target, CharSequence replacement) {
        String trgtStr = target.toString();
        String replStr = replacement.toString();
        int thisLen = value.length;
        int trgtLen = trgtStr.length();
        if (trgtLen > 0) {
            int j = indexOf(trgtStr);
            if (j < 0) return this;
            StringBuilder b = new StringBuilder();
            int i = 0;
            do {
                for (int k = i; k < j; k++) b.append(value[k]);
                b.append(replStr);
                i = j + trgtLen;
            } while (j < thisLen && (j = indexOf(trgtStr, i)) > 0);
            for (int k = i; k < thisLen; k++) b.append(value[k]);
            return b.toString();
        }
        StringBuilder b = new StringBuilder();
        b.append(replStr);
        for (int k = 0; k < thisLen; k++) {
            b.append(value[k]);
            b.append(replStr);
        }
        return b.toString();
    }

    public int lastIndexOf(String str) {
        return lastIndexOf(str, value.length);
    }

    public int lastIndexOf(String str, int fromIndex) {
        char[] s = str.value;
        int rightIndex = value.length - s.length;
        if (fromIndex > rightIndex) fromIndex = rightIndex;
        for (int i = fromIndex; i >= 0; i--) if (regionMatches(i, s)) return i;
        return -1;
    }

    public boolean isBlank() {
        for (int i = 0; i < value.length; ) {
            int cp = WordBreaks.codePointAt(value, i);
            if (!Character.isWhitespace(cp)) return false;
            i += Character.charCount(cp);
        }
        return true;
    }

    public String strip() {
        int left = 0, right = value.length;
        while (left < right && Character.isWhitespace(WordBreaks.codePointAt(value, left))) left += Character.charCount(WordBreaks.codePointAt(value, left));
        while (right > left && Character.isWhitespace(codePointBefore(right))) right -= Character.charCount(codePointBefore(right));
        return left == 0 && right == value.length ? this : substring(left, right);
    }

    public String stripLeading() {
        int left = 0, right = value.length;
        while (left < right && Character.isWhitespace(WordBreaks.codePointAt(value, left))) left += Character.charCount(WordBreaks.codePointAt(value, left));
        return left == 0 ? this : substring(left, right);
    }

    public String stripTrailing() {
        int right = value.length;
        while (right > 0 && Character.isWhitespace(codePointBefore(right))) right -= Character.charCount(codePointBefore(right));
        return right == value.length ? this : substring(0, right);
    }

    public int offsetByCodePoints(int index, int codePointOffset) {
        return Character.offsetByCodePoints(this, index, codePointOffset);
    }

    public void getChars(int srcBegin, int srcEnd, char[] dst, int dstBegin) {
        if (srcBegin < 0) throw new StringIndexOutOfBoundsException(srcBegin);
        if (srcEnd > value.length) throw new StringIndexOutOfBoundsException(srcEnd);
        if (srcBegin > srcEnd) throw new StringIndexOutOfBoundsException(srcEnd - srcBegin);
        System.arraycopy(value, srcBegin, dst, dstBegin, srcEnd - srcBegin);
    }

    public boolean contentEquals(CharSequence cs) {
        if (this == cs) return true;
        if (cs instanceof String s) return equals(s);
        int len = value.length;
        if (len != cs.length()) return false;
        for (int i = 0; i < len; i++) {
            if (value[i] != cs.charAt(i)) return false;
        }
        return true;
    }

    public java.util.stream.Stream<String> lines() {
        java.util.ArrayList<String> out = new java.util.ArrayList<>();
        int len = value.length;
        int start = 0;
        int i = 0;
        while (i < len) {
            char c = value[i];
            if (c == '\n' || c == '\r') {
                out.add(substring(start, i));
                if (c == '\r' && i + 1 < len && value[i + 1] == '\n') i += 2;
                else i++;
                start = i;
            } else {
                i++;
            }
        }
        if (start < len) out.add(substring(start, len));
        return out.stream();
    }

    public String indent(int n) {
        if (isEmpty()) return "";
        java.util.List<String> all = lines().toList();
        StringBuilder out = new StringBuilder();
        if (n > 0) {
            String pad = " ".repeat(n);
            for (String line : all) out.append(pad).append(line).append('\n');
        } else if (n < 0) {
            int maxDrop = -n;
            for (String line : all) {
                int cut = 0;
                int lim = Math.min(maxDrop, line.length());
                while (cut < lim && Character.isWhitespace(line.charAt(cut))) cut++;
                out.append(line, cut, line.length()).append('\n');
            }
        } else {
            for (String line : all) out.append(line).append('\n');
        }
        return out.toString();
    }

    public String stripIndent() {
        int len = value.length;
        if (len == 0) return "";
        char lastChar = value[len - 1];
        boolean trailingLineBreak = (lastChar == '\n' || lastChar == '\r');
        java.util.List<String> all = lines().toList();
        int minIndent = trailingLineBreak ? 0 : Integer.MAX_VALUE;
        for (int idx = 0; idx < all.size(); idx++) {
            String line = all.get(idx);
            if (!line.isBlank() || idx == all.size() - 1) {
                int lead = 0;
                while (lead < line.length() && Character.isWhitespace(line.charAt(lead))) lead++;
                if (lead < minIndent) minIndent = lead;
            }
        }
        if (minIndent == Integer.MAX_VALUE) minIndent = 0;
        StringBuilder out = new StringBuilder();
        for (int idx = 0; idx < all.size(); idx++) {
            String line = all.get(idx);
            String stripped = line.stripTrailing();
            if (stripped.length() > minIndent) out.append(stripped, minIndent, stripped.length());
            if (idx < all.size() - 1 || trailingLineBreak) out.append('\n');
        }
        return out.toString();
    }

    public String translateEscapes() {
        if (isEmpty()) return "";
        StringBuilder out = new StringBuilder(value.length);
        int i = 0, len = value.length;
        while (i < len) {
            char c = value[i++];
            if (c != '\\') {
                out.append(c);
                continue;
            }
            if (i >= len) throw new IllegalArgumentException("Invalid escape sequence: \\");
            char esc = value[i++];
            switch (esc) {
                case 'b' -> out.append('\b');
                case 'f' -> out.append('\f');
                case 'n' -> out.append('\n');
                case 'r' -> out.append('\r');
                case 's' -> out.append(' ');
                case 't' -> out.append('\t');
                case '\'', '"', '\\' -> out.append(esc);
                case '\n' -> {}
                case '\r' -> { if (i < len && value[i] == '\n') i++; }
                case '0', '1', '2', '3', '4', '5', '6', '7' -> {
                    int code = esc - '0';
                    if (i < len && value[i] >= '0' && value[i] <= '7') {
                        code = (code << 3) | (value[i++] - '0');
                        if (esc <= '3' && i < len && value[i] >= '0' && value[i] <= '7') {
                            code = (code << 3) | (value[i++] - '0');
                        }
                    }
                    out.append((char) code);
                }
                default -> throw new IllegalArgumentException("Invalid escape sequence: \\".concat(String.valueOf(esc)));
            }
        }
        return out.toString();
    }

    public <R> R transform(java.util.function.Function<? super String, ? extends R> f) {
        return f.apply(this);
    }

    public static String join(CharSequence delimiter, CharSequence... elements) {
        java.util.Objects.requireNonNull(delimiter);
        java.util.Objects.requireNonNull(elements);
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < elements.length; i++) {
            if (i > 0) b.append(delimiter);
            b.append(String.valueOf(elements[i]));
        }
        return b.toString();
    }

    public static String join(CharSequence delimiter, Iterable<? extends CharSequence> elements) {
        java.util.Objects.requireNonNull(delimiter);
        java.util.Objects.requireNonNull(elements);
        StringBuilder b = new StringBuilder();
        boolean first = true;
        for (CharSequence cs : elements) {
            if (!first) b.append(delimiter);
            b.append(String.valueOf(cs));
            first = false;
        }
        return b.toString();
    }

    public static String copyValueOf(char[] data) {
        return new String(data);
    }

    public static String copyValueOf(char[] data, int offset, int count) {
        return new String(data, offset, count);
    }

    public CharSequence subSequence(int beginIndex, int endIndex) {
        return substring(beginIndex, endIndex);
    }

    // ---- split ----

    public String[] split(String regex) {
        return split(regex, 0);
    }

    public String[] splitWithDelimiters(String regex, int limit) {
        return java.util.regex.Pattern.compile(regex).splitWithDelimiters(this, limit);
    }

    public String[] split(String regex, int limit) {
        int separator = plainSeparator(regex);
        return separator < 0 ? java.util.regex.Pattern.compile(regex).split(this, limit) : cutAt((char) separator, limit);
    }

    /** The character a separator comes down to, by itself or after a backslash; -1 when it takes a pattern. Most separators are one, and a pattern costs more than the cutting. */
    private static int plainSeparator(String regex) {
        boolean quoted = regex.length() == 2 && regex.charAt(0) == '\\';
        if (!quoted && regex.length() != 1) return -1;
        char c = regex.charAt(regex.length() - 1);
        if (Character.isSurrogate(c)) return -1;
        // A backslash gives letters and digits a meaning, and takes theirs from the signs.
        boolean meant = quoted ? c >= '0' && c <= '9' || c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' : "\\^$.|?*+()[{".indexOf(c) >= 0;
        return meant ? -1 : c;
    }

    /** What stands between the separators, counted first so that the array is made once. Above 0, limit is the most parts, the last one uncut; at 0, the empty parts at the end are left out. */
    private String[] cutAt(char separator, int limit) {
        int parts = 1;
        for (int at = indexOf(separator); at >= 0 && (limit <= 0 || parts < limit); at = indexOf(separator, at + 1)) parts++;
        if (parts == 1) return new String[] {this};
        String[] cut = new String[parts];
        int from = 0;
        for (int k = 0; k < parts; k++) {
            int to = k == parts - 1 ? length() : indexOf(separator, from);
            cut[k] = substring(from, to);
            from = to + 1;
        }
        int kept = parts;
        while (limit == 0 && kept > 0 && cut[kept - 1].isEmpty()) kept--;
        return kept == parts ? cut : java.util.Arrays.copyOf(cut, kept);
    }

    public boolean contentEquals(StringBuffer sb) {
        return contentEquals((CharSequence) sb);
    }

    public String toLowerCase() {
        return toLowerCase(java.util.Locale.ROOT);
    }

    public String toUpperCase() {
        return toUpperCase(java.util.Locale.ROOT);
    }

    @Deprecated
    public void getBytes(int srcBegin, int srcEnd, byte[] dst, int dstBegin) {
        if (srcBegin < 0) throw new StringIndexOutOfBoundsException(srcBegin);
        if (srcEnd > value.length) throw new StringIndexOutOfBoundsException(srcEnd);
        if (srcBegin > srcEnd) throw new StringIndexOutOfBoundsException(srcEnd - srcBegin);
        for (int i = srcBegin; i < srcEnd; i++) {
            dst[dstBegin++] = (byte) value[i];
        }
    }

    @Override
    public java.util.stream.IntStream chars() {
        return CharSequence.super.chars();
    }

    @Override
    public java.util.stream.IntStream codePoints() {
        return CharSequence.super.codePoints();
    }
}
