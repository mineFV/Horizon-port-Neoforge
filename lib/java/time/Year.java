package java.time;

import java.io.Serializable;
import java.time.chrono.IsoChronology;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.SignStyle;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAmount;
import java.time.temporal.TemporalField;
import java.time.temporal.TemporalQueries;
import java.time.temporal.TemporalQuery;
import java.time.temporal.TemporalUnit;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.time.temporal.ValueRange;
import java.util.Objects;

/** The model of java.time.Year: ISO proleptic year in [-999_999_999, 999_999_999]. */
public final class Year implements Temporal, TemporalAdjuster, Comparable<Year>, Serializable {
    public static final int MIN_VALUE = -999_999_999;
    public static final int MAX_VALUE = 999_999_999;

    private final int year;

    private Year(int year) {
        this.year = year;
    }

    public static Year now() { return now(Clock.systemDefaultZone()); }

    public static Year now(ZoneId zone) { return now(Clock.system(zone)); }

    public static Year now(Clock clock) { return of(LocalDate.now(clock).getYear()); }

    public static Year of(int isoYear) {
        ChronoField.YEAR.checkValidValue(isoYear);
        return new Year(isoYear);
    }

    public static Year from(TemporalAccessor temporal) {
        if (temporal instanceof Year y) return y;
        Objects.requireNonNull(temporal, "temporal");
        return of(temporal.get(ChronoField.YEAR));
    }

    private static final DateTimeFormatter PARSER = new DateTimeFormatterBuilder()
            .appendValue(ChronoField.YEAR, 4, 10, SignStyle.EXCEEDS_PAD)
            .toFormatter();

    public static Year parse(CharSequence text) {
        return PARSER.parse(text, Year::from);
    }

    public static Year parse(CharSequence text, DateTimeFormatter formatter) {
        Objects.requireNonNull(formatter, "formatter");
        return formatter.parse(text, Year::from);
    }

    public static boolean isLeap(long year) {
        return (year & 3L) == 0L && (year % 100L != 0L || year % 400L == 0L);
    }

    public int getValue() { return year; }

    public boolean isLeap() { return isLeap(year); }

    public boolean isValidMonthDay(MonthDay monthDay) {
        return monthDay != null && monthDay.isValidYear(year);
    }

    public int length() { return isLeap(year) ? 366 : 365; }

    @Override
    public boolean isSupported(TemporalField field) {
        if (field instanceof ChronoField cf) {
            return cf == ChronoField.YEAR || cf == ChronoField.YEAR_OF_ERA || cf == ChronoField.ERA;
        }
        return field != null && field.isSupportedBy(this);
    }

    @Override
    public boolean isSupported(TemporalUnit unit) {
        if (unit instanceof ChronoUnit cu) {
            return cu == ChronoUnit.YEARS || cu == ChronoUnit.DECADES || cu == ChronoUnit.CENTURIES
                    || cu == ChronoUnit.MILLENNIA || cu == ChronoUnit.ERAS;
        }
        return unit != null && unit.isSupportedBy(this);
    }

    @Override
    public ValueRange range(TemporalField field) {
        if (field == ChronoField.YEAR_OF_ERA) {
            return year <= 0 ? ValueRange.of(1, MAX_VALUE + 1L) : ValueRange.of(1, MAX_VALUE);
        }
        return Temporal.super.range(field);
    }

    @Override
    public long getLong(TemporalField field) {
        if (field instanceof ChronoField cf) {
            return switch (cf) {
                case YEAR_OF_ERA -> year < 1 ? 1 - year : year;
                case YEAR -> year;
                case ERA -> year < 1 ? 0 : 1;
                default -> throw new UnsupportedTemporalTypeException("Unsupported field: ".concat(field.toString()));
            };
        }
        return field.getFrom(this);
    }

    @Override
    public Year with(TemporalAdjuster adjuster) { return (Year) adjuster.adjustInto(this); }

    @Override
    public Year with(TemporalField field, long newValue) {
        if (field instanceof ChronoField cf) {
            cf.checkValidValue(newValue);
            return switch (cf) {
                case YEAR_OF_ERA -> of((int) (year < 1 ? 1 - newValue : newValue));
                case YEAR -> of((int) newValue);
                case ERA -> getLong(ChronoField.ERA) == newValue ? this : of(1 - year);
                default -> throw new UnsupportedTemporalTypeException("Unsupported field: ".concat(field.toString()));
            };
        }
        return field.adjustInto(this, newValue);
    }

    @Override
    public Year plus(TemporalAmount amountToAdd) { return (Year) amountToAdd.addTo(this); }

    @Override
    public Year plus(long amountToAdd, TemporalUnit unit) {
        if (unit instanceof ChronoUnit cu) {
            return switch (cu) {
                case YEARS -> plusYears(amountToAdd);
                case DECADES -> plusYears(Math.multiplyExact(amountToAdd, 10L));
                case CENTURIES -> plusYears(Math.multiplyExact(amountToAdd, 100L));
                case MILLENNIA -> plusYears(Math.multiplyExact(amountToAdd, 1000L));
                case ERAS -> with(ChronoField.ERA, Math.addExact(getLong(ChronoField.ERA), amountToAdd));
                default -> throw new UnsupportedTemporalTypeException("Unsupported unit: ".concat(unit.toString()));
            };
        }
        return unit.addTo(this, amountToAdd);
    }

    public Year plusYears(long yearsToAdd) {
        if (yearsToAdd == 0L) return this;
        return of(ChronoField.YEAR.checkValidIntValue(year + yearsToAdd));
    }

    @Override
    public Year minus(TemporalAmount amountToSubtract) { return (Year) amountToSubtract.subtractFrom(this); }

    @Override
    public Year minus(long amountToSubtract, TemporalUnit unit) {
        return amountToSubtract == Long.MIN_VALUE ? plus(Long.MAX_VALUE, unit).plus(1L, unit) : plus(-amountToSubtract, unit);
    }

    public Year minusYears(long yearsToSubtract) {
        return yearsToSubtract == Long.MIN_VALUE ? plusYears(Long.MAX_VALUE).plusYears(1L) : plusYears(-yearsToSubtract);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R> R query(TemporalQuery<R> query) {
        if (query == TemporalQueries.chronology()) return (R) IsoChronology.INSTANCE;
        if (query == TemporalQueries.precision()) return (R) ChronoUnit.YEARS;
        return Temporal.super.query(query);
    }

    @Override
    public Temporal adjustInto(Temporal temporal) {
        return temporal.with(ChronoField.YEAR, year);
    }

    @Override
    public long until(Temporal endExclusive, TemporalUnit unit) {
        Year end = from(endExclusive);
        if (unit instanceof ChronoUnit cu) {
            long diff = (long) end.year - year;
            return switch (cu) {
                case YEARS -> diff;
                case DECADES -> diff / 10L;
                case CENTURIES -> diff / 100L;
                case MILLENNIA -> diff / 1000L;
                case ERAS -> end.getLong(ChronoField.ERA) - getLong(ChronoField.ERA);
                default -> throw new UnsupportedTemporalTypeException("Unsupported unit: ".concat(unit.toString()));
            };
        }
        return unit.between(this, end);
    }

    public String format(DateTimeFormatter formatter) {
        Objects.requireNonNull(formatter, "formatter");
        return formatter.format(this);
    }

    public LocalDate atDay(int dayOfYear) { return LocalDate.ofYearDay(year, dayOfYear); }

    public YearMonth atMonth(Month month) { return YearMonth.of(year, month); }

    public YearMonth atMonth(int month) { return YearMonth.of(year, month); }

    public LocalDate atMonthDay(MonthDay monthDay) { return monthDay.atYear(year); }

    @Override
    public int compareTo(Year other) { return year - other.year; }

    public boolean isAfter(Year other) { return year > other.year; }

    public boolean isBefore(Year other) { return year < other.year; }

    @Override
    public boolean equals(Object obj) { return obj instanceof Year y && year == y.year; }

    @Override
    public int hashCode() { return year; }

    @Override
    public String toString() { return Integer.toString(year); }
}
