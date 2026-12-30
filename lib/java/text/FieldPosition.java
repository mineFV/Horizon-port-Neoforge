package java.text;

import java.util.Objects;

/** The model of java.text.FieldPosition. */
public class FieldPosition {
    private final int field;
    private final Format.Field attribute;
    private int beginIndex;
    private int endIndex;

    public FieldPosition(int field) {
        this.field = field;
        this.attribute = null;
    }

    public FieldPosition(Format.Field attribute) {
        this(attribute, -1);
    }

    public FieldPosition(Format.Field attribute, int fieldID) {
        this.attribute = attribute;
        this.field = fieldID;
    }

    public Format.Field getFieldAttribute() {
        return attribute;
    }

    public int getField() {
        return field;
    }

    public int getBeginIndex() {
        return beginIndex;
    }

    public int getEndIndex() {
        return endIndex;
    }

    public void setBeginIndex(int bi) {
        this.beginIndex = bi;
    }

    public void setEndIndex(int ei) {
        this.endIndex = ei;
    }

    boolean matches(Format.Field attr, int id) {
        if (attribute != null) return attribute.equals(attr);
        return field == id;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof FieldPosition o
                && field == o.field
                && beginIndex == o.beginIndex
                && endIndex == o.endIndex
                && Objects.equals(attribute, o.attribute);
    }

    @Override
    public int hashCode() {
        return (field << 24) | (beginIndex << 16) | endIndex;
    }

    @Override
    public String toString() {
        return getClass().getName() + "[field=" + field + ",attribute=" + attribute
                + ",beginIndex=" + beginIndex + ",endIndex=" + endIndex + ']';
    }
}
