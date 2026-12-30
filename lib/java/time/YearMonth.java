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

/** The model of java.time.YearMonth. */
public final class YearMonth implements Temporal, TemporalAdjuster, Comparable<YearMonth>, Serializable {
    private final int year;
    private final int month;

    private YearMonth(int year, int month) {
        this.year = year;
        this.month = month;
    }

    public static YearMonth now() { return now(Clock.systemDefaultZone()); }

    public static YearMonth now(ZoneId zone) { return now(Clock.system(zone)); }

    public static YearMonth now(Clock clock) {
        LocalDate d = LocalDate.now(clock);
        return of(d.getYear(), d.getMonth());
    }

    public static YearMonth of(int year, Month month) {
        Objects.requireNonNull(month, "month");
        return of(year, month.getValue());
    }

    public static YearMonth of(int year, int month) {
        ChronoField.YEAR.checkValidValue(year);
        ChronoField.MONTH_OF_YEAR.checkValidValue(month);
        return new YearMonth(year, month);
    }

    public static YearMonth from(TemporalAccessor temporal) {
        if (temporal instanceof YearMonth ym) return ym;
        Objects.requireNonNull(temporal, "temporal");
        return of(temporal.get(ChronoField.YEAR), temporal.get(ChronoField.MONTH_OF_YEAR));
    }

    private static final DateTimeFormatter PARSER = new DateTimeFormatterBuilder()
            .appendValue(ChronoField.YEAR, 4, 10, SignStyle.EXCEEDS_PAD)
            .appendLiteral('-')
            .appendValue(ChronoField.MONTH_OF_YEAR, 2)
            .toFormatter();

    public static YearMonth parse(CharSequence text) {
        return PARSER.parse(text, YearMonth::from);
    }

    public static YearMonth parse(CharSequence text, DateTimeFormatter formatter) {
        Objects.requireNonNull(formatter, "formatter");
        return formatter.parse(text, YearMonth::from);
    }

    public int getYear() { return year; }

    public int getMonthValue() { return month; }

    public Month getMonth() { return Month.of(month); }

    public boolean isLeapYear() { return Year.isLeap(year); }

    public boolean isValidDay(int dayOfMonth) {
        return dayOfMonth >= 1 && dayOfMonth <= lengthOfMonth();
    }

    public int lengthOfMonth() { return getMonth().length(isLeapYear()); }

    public int lengthOfYear() { return isLeapYear() ? 366 : 365; }

    private long getProlepticMonth() { return year * 12L + month - 1L; }

    @Override
    public boolean isSupported(TemporalField field) {
        if (field instanceof ChronoField cf) {
            return cf == ChronoField.YEAR || cf == ChronoField.MONTH_OF_YEAR
                    || cf == ChronoField.PROLEPTIC_MONTH || cf == ChronoField.YEAR_OF_ERA || cf == ChronoField.ERA;
        }
        return field != null && field.isSupportedBy(this);
    }

    @Override
    public boolean isSupported(TemporalUnit unit) {
        if (unit instanceof ChronoUnit cu) {
            return cu == ChronoUnit.MONTHS || cu == ChronoUnit.YEARS || cu == ChronoUnit.DECADES
                    || cu == ChronoUnit.CENTURIES || cu == ChronoUnit.MILLENNIA || cu == ChronoUnit.ERAS;
        }
        return unit != null && unit.isSupportedBy(this);
    }

    @Override
    public ValueRange range(TemporalField field) {
        if (field == ChronoField.YEAR_OF_ERA) {
            return year <= 0 ? ValueRange.of(1, Year.MAX_VALUE + 1L) : ValueRange.of(1, Year.MAX_VALUE);
        }
        return Temporal.super.range(field);
    }

    @Override
    public long getLong(TemporalField field) {
        if (field instanceof ChronoField cf) {
            return switch (cf) {
                case MONTH_OF_YEAR -> month;
                case PROLEPTIC_MONTH -> getProlepticMonth();
                case YEAR_OF_ERA -> year < 1 ? 1 - year : year;
                case YEAR -> year;
                case ERA -> year < 1 ? 0 : 1;
                default -> throw new UnsupportedTemporalTypeException("Unsupported field: ".concat(field.toString()));
            };
        }
        return field.getFrom(this);
    }

    @Override
    public YearMonth with(TemporalAdjuster adjuster) { return (YearMonth) adjuster.adjustInto(this); }

    @Override
    public YearMonth with(TemporalField field, long newValue) {
        if (field instanceof ChronoField cf) {
            cf.checkValidValue(newValue);
            return switch (cf) {
                case MONTH_OF_YEAR -> withMonth((int) newValue);
                case PROLEPTIC_MONTH -> plusMonths(newValue - getProlepticMonth());
                case YEAR_OF_ERA -> withYear((int) (year < 1 ? 1 - newValue : newValue));
                case YEAR -> withYear((int) newValue);
                case ERA -> getLong(ChronoField.ERA) == newValue ? this : withYear(1 - year);
                default -> throw new UnsupportedTemporalTypeException("Unsupported field: ".concat(field.toString()));
            };
        }
        return field.adjustInto(this, newValue);
    }

    public YearMonth withYear(int year) {
        ChronoField.YEAR.checkValidValue(year);
        return new YearMonth(year, month);
    }

    public YearMonth withMonth(int month) {
        ChronoField.MONTH_OF_YEAR.checkValidValue(month);
        return new YearMonth(year, month);
    }

    @Override
    public YearMonth plus(TemporalAmount amountToAdd) { return (YearMonth) amountToAdd.addTo(this); }

    @Override
    public YearMonth plus(long amountToAdd, TemporalUnit unit) {
        if (unit instanceof ChronoUnit cu) {
            return switch (cu) {
                case MONTHS -> plusMonths(amountToAdd);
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

    public YearMonth plusYears(long yearsToAdd) {
        if (yearsToAdd == 0L) return this;
        return new YearMonth(ChronoField.YEAR.checkValidIntValue(year + yearsToAdd), month);
    }

    public YearMonth plusMonths(long monthsToAdd) {
        if (monthsToAdd == 0L) return this;
        long calc = getProlepticMonth() + monthsToAdd;
        int newYear = ChronoField.YEAR.checkValidIntValue(Math.floorDiv(calc, 12L));
        int newMonth = (int) Math.floorMod(calc, 12L) + 1;
        return new YearMonth(newYear, newMonth);
    }

    @Override
    public YearMonth minus(TemporalAmount amountToSubtract) { return (YearMonth) amountToSubtract.subtractFrom(this); }

    @Override
    public YearMonth minus(long amountToSubtract, TemporalUnit unit) {
        return amountToSubtract == Long.MIN_VALUE ? plus(Long.MAX_VALUE, unit).plus(1L, unit) : plus(-amountToSubtract, unit);
    }

    public YearMonth minusYears(long y) { return y == Long.MIN_VALUE ? plusYears(Long.MAX_VALUE).plusYears(1) : plusYears(-y); }

    public YearMonth minusMonths(long m) { return m == Long.MIN_VALUE ? plusMonths(Long.MAX_VALUE).plusMonths(1) : plusMonths(-m); }

    @Override
    @SuppressWarnings("unchecked")
    public <R> R query(TemporalQuery<R> query) {
        if (query == TemporalQueries.chronology()) return (R) IsoChronology.INSTANCE;
        if (query == TemporalQueries.precision()) return (R) ChronoUnit.MONTHS;
        return Temporal.super.query(query);
    }

    @Override
    public Temporal adjustInto(Temporal temporal) {
        return temporal.with(ChronoField.PROLEPTIC_MONTH, getProlepticMonth());
    }

    @Override
    public long until(Temporal endExclusive, TemporalUnit unit) {
        YearMonth end = from(endExclusive);
        if (unit instanceof ChronoUnit cu) {
            long months = end.getProlepticMonth() - getProlepticMonth();
            return switch (cu) {
                case MONTHS -> months;
                case YEARS -> months / 12L;
                case DECADES -> months / 120L;
                case CENTURIES -> months / 1200L;
                case MILLENNIA -> months / 12000L;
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

    public LocalDate atDay(int dayOfMonth) { return LocalDate.of(year, month, dayOfMonth); }

    public LocalDate atEndOfMonth() { return LocalDate.of(year, month, lengthOfMonth()); }

    @Override
    public int compareTo(YearMonth other) {
        int cmp = year - other.year;
        return cmp != 0 ? cmp : month - other.month;
    }

    public boolean isAfter(YearMonth other) { return compareTo(other) > 0; }

    public boolean isBefore(YearMonth other) { return compareTo(other) < 0; }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof YearMonth o && year == o.year && month == o.month;
    }

    @Override
    public int hashCode() { return year ^ (month << 27); }

    @Override
    public String toString() {
        int absYear = Math.abs(year);
        StringBuilder b = new StringBuilder(9);
        if (absYear < 1000) {
            if (year < 0) b.append('-');
            String s = Integer.toString(absYear + 10000).substring(1);
            b.append(s);
        } else {
            b.append(year);
        }
        return b.append(month < 10 ? "-0" : "-").append(month).toString();
    }
}
