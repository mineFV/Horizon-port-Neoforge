package java.time.temporal;

import java.time.DateTimeException;
import java.time.LocalDate;

/** The model of java.time.temporal.JulianFields. */
public final class JulianFields {
    private static final long JULIAN_DAY_OFFSET = 2440588L;

    public static final TemporalField JULIAN_DAY = new JdField("JulianDay", JULIAN_DAY_OFFSET);
    public static final TemporalField MODIFIED_JULIAN_DAY = new JdField("ModifiedJulianDay", 40587L);
    public static final TemporalField RATA_DIE = new JdField("RataDie", 719163L);

    private JulianFields() {}

    private static final class JdField implements TemporalField {
        private final String name;
        private final long offset;
        private final ValueRange range;

        JdField(String name, long offset) {
            this.name = name;
            this.offset = offset;
            this.range = ValueRange.of(-365243219162L + offset, 365241780471L + offset);
        }

        @Override public TemporalUnit getBaseUnit() { return ChronoUnit.DAYS; }
        @Override public TemporalUnit getRangeUnit() { return ChronoUnit.FOREVER; }
        @Override public ValueRange range() { return range; }
        @Override public boolean isDateBased() { return true; }
        @Override public boolean isTimeBased() { return false; }

        @Override
        public boolean isSupportedBy(TemporalAccessor temporal) {
            return temporal.isSupported(ChronoField.EPOCH_DAY);
        }

        @Override
        public ValueRange rangeRefinedBy(TemporalAccessor temporal) {
            if (!isSupportedBy(temporal)) throw new DateTimeException("Unsupported field: " + this);
            return range;
        }

        @Override
        public long getFrom(TemporalAccessor temporal) {
            return temporal.getLong(ChronoField.EPOCH_DAY) + offset;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <R extends Temporal> R adjustInto(R temporal, long newValue) {
            range.checkValidValue(newValue, this);
            return (R) temporal.with(ChronoField.EPOCH_DAY, Math.subtractExact(newValue, offset));
        }

        @Override public String toString() { return name; }
    }
}
