package java.time.temporal;

import java.io.Serializable;
import java.time.DateTimeException;

/** The model of java.time.temporal.ValueRange. */
public final class ValueRange implements Serializable {
    private final long minSmallest;
    private final long minLargest;
    private final long maxSmallest;
    private final long maxLargest;

    private ValueRange(long minSmallest, long minLargest, long maxSmallest, long maxLargest) {
        this.minSmallest = minSmallest;
        this.minLargest = minLargest;
        this.maxSmallest = maxSmallest;
        this.maxLargest = maxLargest;
    }

    public static ValueRange of(long min, long max) {
        if (min > max) throw new IllegalArgumentException("Minimum value must be less than maximum value");
        return new ValueRange(min, min, max, max);
    }

    public static ValueRange of(long min, long maxSmallest, long maxLargest) {
        return of(min, min, maxSmallest, maxLargest);
    }

    public static ValueRange of(long minSmallest, long minLargest, long maxSmallest, long maxLargest) {
        if (minSmallest > minLargest) throw new IllegalArgumentException("Smallest minimum value must be less than largest minimum value");
        if (maxSmallest > maxLargest) throw new IllegalArgumentException("Smallest maximum value must be less than largest maximum value");
        if (minLargest > maxLargest) throw new IllegalArgumentException("Minimum value must be less than maximum value");
        return new ValueRange(minSmallest, minLargest, maxSmallest, maxLargest);
    }

    public boolean isFixed() {
        return minSmallest == minLargest && maxSmallest == maxLargest;
    }

    public long getMinimum() { return minSmallest; }

    public long getLargestMinimum() { return minLargest; }

    public long getSmallestMaximum() { return maxSmallest; }

    public long getMaximum() { return maxLargest; }

    public boolean isIntValue() {
        return minSmallest >= Integer.MIN_VALUE && maxLargest <= Integer.MAX_VALUE;
    }

    public boolean isValidValue(long value) {
        return value >= minSmallest && value <= maxLargest;
    }

    public boolean isValidIntValue(long value) {
        return isIntValue() && isValidValue(value);
    }

    public long checkValidValue(long value, TemporalField field) {
        if (!isValidValue(value)) throw new DateTimeException(invalidMessage(field, value));
        return value;
    }

    public int checkValidIntValue(long value, TemporalField field) {
        if (!isValidIntValue(value)) throw new DateTimeException(invalidMessage(field, value));
        return (int) value;
    }

    private String invalidMessage(TemporalField field, long value) {
        if (field != null) {
            return "Invalid value for ".concat(field.toString()).concat(" (valid values ").concat(toString()).concat("): ").concat(Long.toString(value));
        }
        return "Invalid value (valid values ".concat(toString()).concat("): ").concat(Long.toString(value));
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof ValueRange o && minSmallest == o.minSmallest && minLargest == o.minLargest
                && maxSmallest == o.maxSmallest && maxLargest == o.maxLargest;
    }

    @Override
    public int hashCode() {
        long h = minSmallest + (minLargest << 16) + (minLargest >> 48)
                + (maxSmallest << 32) + (maxSmallest >> 32)
                + (maxLargest << 48) + (maxLargest >> 16);
        return (int) (h ^ (h >>> 32));
    }

    @Override
    public String toString() {
        StringBuilder b = new StringBuilder();
        b.append(minSmallest);
        if (minSmallest != minLargest) b.append('/').append(minLargest);
        b.append(" - ").append(maxSmallest);
        if (maxSmallest != maxLargest) b.append('/').append(maxLargest);
        return b.toString();
    }
}
