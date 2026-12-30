package java.text;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** The model of java.text.Format. */
public abstract class Format implements Serializable, Cloneable {
    public static class Field extends AttributedCharacterIterator.Attribute {
        protected Field(String name) {
            super(name);
        }
    }

    protected Format() {}

    public final String format(Object obj) {
        return format(obj, new StringBuffer(), new FieldPosition(0)).toString();
    }

    public abstract StringBuffer format(Object obj, StringBuffer toAppendTo, FieldPosition pos);

    public AttributedCharacterIterator formatToCharacterIterator(Object obj) {
        String text = format(obj);
        return new PlainAttributedIterator(text);
    }

    public abstract Object parseObject(String source, ParsePosition pos);

    public Object parseObject(String source) throws ParseException {
        ParsePosition pos = new ParsePosition(0);
        Object result = parseObject(source, pos);
        if (pos.getIndex() == 0) {
            throw new ParseException("Format.parseObject(String) failed", pos.getErrorIndex());
        }
        return result;
    }

    @Override
    public Object clone() {
        try {
            return super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
    }

    /** Minimal AttributedCharacterIterator over plain or field-annotated text. */
    static final class PlainAttributedIterator implements AttributedCharacterIterator {
        private final String text;
        private int index;

        PlainAttributedIterator(String text) {
            this.text = Objects.requireNonNull(text);
        }

        @Override public char first() { index = 0; return current(); }
        @Override public char last() { index = text.isEmpty() ? 0 : text.length() - 1; return current(); }
        @Override public char current() { return index >= 0 && index < text.length() ? text.charAt(index) : DONE; }
        @Override public char next() {
            if (index < text.length() - 1) { index++; return text.charAt(index); }
            index = text.length();
            return DONE;
        }
        @Override public char previous() {
            if (index > 0) { index--; return text.charAt(index); }
            return DONE;
        }
        @Override public char setIndex(int position) {
            if (position < 0 || position > text.length()) throw new IllegalArgumentException("Invalid index: " + position);
            index = position;
            return current();
        }
        @Override public int getBeginIndex() { return 0; }
        @Override public int getEndIndex() { return text.length(); }
        @Override public int getIndex() { return index; }
        @Override public int getRunStart() { return 0; }
        @Override public int getRunStart(Attribute attribute) { return 0; }
        @Override public int getRunStart(Set<? extends Attribute> attributes) { return 0; }
        @Override public int getRunLimit() { return text.length(); }
        @Override public int getRunLimit(Attribute attribute) { return text.length(); }
        @Override public int getRunLimit(Set<? extends Attribute> attributes) { return text.length(); }
        @Override public Map<Attribute, Object> getAttributes() { return Collections.emptyMap(); }
        @Override public Object getAttribute(Attribute attribute) { return null; }
        @Override public Set<Attribute> getAllAttributeKeys() { return Collections.emptySet(); }
        @Override public Object clone() {
            PlainAttributedIterator copy = new PlainAttributedIterator(text);
            copy.index = this.index;
            return copy;
        }
    }
}
