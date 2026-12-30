package java.lang;

/** The model of java.lang.StringBuffer: synchronized mutable UTF-16 character sequence. */
public final class StringBuffer implements java.io.Serializable, Comparable<StringBuffer>, CharSequence, Appendable {
    private final StringBuilder delegate;

    public StringBuffer() {
        this.delegate = new StringBuilder();
    }

    public StringBuffer(int capacity) {
        this.delegate = new StringBuilder(capacity);
    }

    public StringBuffer(String str) {
        this.delegate = new StringBuilder(str);
    }

    public StringBuffer(CharSequence seq) {
        this.delegate = new StringBuilder(seq);
    }

    @Override
    public synchronized int length() { return delegate.length(); }

    public synchronized int capacity() { return delegate.capacity(); }

    public synchronized void ensureCapacity(int minimumCapacity) { delegate.ensureCapacity(minimumCapacity); }

    public synchronized void trimToSize() { delegate.trimToSize(); }

    public synchronized void setLength(int newLength) { delegate.setLength(newLength); }

    @Override
    public synchronized char charAt(int index) { return delegate.charAt(index); }

    public synchronized int codePointAt(int index) { return delegate.codePointAt(index); }

    public synchronized int codePointBefore(int index) { return delegate.codePointBefore(index); }

    public synchronized int codePointCount(int beginIndex, int endIndex) { return delegate.codePointCount(beginIndex, endIndex); }

    public synchronized int offsetByCodePoints(int index, int codePointOffset) { return delegate.offsetByCodePoints(index, codePointOffset); }

    public synchronized void getChars(int srcBegin, int srcEnd, char[] dst, int dstBegin) {
        delegate.getChars(srcBegin, srcEnd, dst, dstBegin);
    }

    public synchronized void setCharAt(int index, char ch) { delegate.setCharAt(index, ch); }

    public synchronized StringBuffer append(Object obj) { delegate.append(obj); return this; }

    public synchronized StringBuffer append(String str) { delegate.append(str); return this; }

    public synchronized StringBuffer append(StringBuffer sb) {
        delegate.append(sb == null ? "null" : sb.toString());
        return this;
    }

    @Override
    public synchronized StringBuffer append(CharSequence s) { delegate.append(s); return this; }

    @Override
    public synchronized StringBuffer append(CharSequence s, int start, int end) { delegate.append(s, start, end); return this; }

    public synchronized StringBuffer append(char[] str) { delegate.append(str); return this; }

    public synchronized StringBuffer append(char[] str, int offset, int len) { delegate.append(str, offset, len); return this; }

    public synchronized StringBuffer append(boolean b) { delegate.append(b); return this; }

    @Override
    public synchronized StringBuffer append(char c) { delegate.append(c); return this; }

    public synchronized StringBuffer append(int i) { delegate.append(i); return this; }

    public synchronized StringBuffer append(long lng) { delegate.append(lng); return this; }

    public synchronized StringBuffer append(float f) { delegate.append(f); return this; }

    public synchronized StringBuffer append(double d) { delegate.append(d); return this; }

    public synchronized StringBuffer appendCodePoint(int codePoint) { delegate.appendCodePoint(codePoint); return this; }

    public synchronized StringBuffer delete(int start, int end) { delegate.delete(start, end); return this; }

    public synchronized StringBuffer deleteCharAt(int index) { delegate.deleteCharAt(index); return this; }

    public synchronized StringBuffer replace(int start, int end, String str) { delegate.replace(start, end, str); return this; }

    public synchronized String substring(int start) { return delegate.substring(start); }

    @Override
    public synchronized CharSequence subSequence(int start, int end) { return delegate.subSequence(start, end); }

    public synchronized String substring(int start, int end) { return delegate.substring(start, end); }

    public synchronized StringBuffer insert(int index, char[] str, int offset, int len) { delegate.insert(index, str, offset, len); return this; }

    public synchronized StringBuffer insert(int offset, Object obj) { delegate.insert(offset, obj); return this; }

    public synchronized StringBuffer insert(int offset, String str) { delegate.insert(offset, str); return this; }

    public synchronized StringBuffer insert(int offset, char[] str) { delegate.insert(offset, str); return this; }

    public synchronized StringBuffer insert(int dstOffset, CharSequence s) { delegate.insert(dstOffset, s); return this; }

    public synchronized StringBuffer insert(int dstOffset, CharSequence s, int start, int end) { delegate.insert(dstOffset, s, start, end); return this; }

    public synchronized StringBuffer insert(int offset, boolean b) { delegate.insert(offset, b); return this; }

    public synchronized StringBuffer insert(int offset, char c) { delegate.insert(offset, c); return this; }

    public synchronized StringBuffer insert(int offset, int i) { delegate.insert(offset, i); return this; }

    public synchronized StringBuffer insert(int offset, long l) { delegate.insert(offset, l); return this; }

    public synchronized StringBuffer insert(int offset, float f) { delegate.insert(offset, f); return this; }

    public synchronized StringBuffer insert(int offset, double d) { delegate.insert(offset, d); return this; }

    public synchronized int indexOf(String str) { return delegate.indexOf(str); }

    public synchronized int indexOf(String str, int fromIndex) { return delegate.indexOf(str, fromIndex); }

    public synchronized int lastIndexOf(String str) { return delegate.lastIndexOf(str); }

    public synchronized int lastIndexOf(String str, int fromIndex) { return delegate.lastIndexOf(str, fromIndex); }

    public synchronized StringBuffer reverse() { delegate.reverse(); return this; }

    @Override
    public synchronized int compareTo(StringBuffer another) {
        if (this == another) return 0;
        return this.toString().compareTo(another.toString());
    }

    public synchronized StringBuffer repeat(int codePoint, int count) { delegate.repeat(codePoint, count); return this; }

    public synchronized StringBuffer repeat(CharSequence cs, int count) { delegate.repeat(cs, count); return this; }

    @Override
    public java.util.stream.IntStream chars() { return CharSequence.super.chars(); }

    @Override
    public java.util.stream.IntStream codePoints() { return CharSequence.super.codePoints(); }

    public synchronized boolean isEmpty() { return delegate.isEmpty(); }

    @Override
    public synchronized String toString() { return delegate.toString(); }
}
