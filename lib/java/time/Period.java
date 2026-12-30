package java.time;

import java.io.Serializable;
import java.time.chrono.ChronoPeriod;
import java.time.chrono.IsoChronology;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAmount;
import java.time.temporal.TemporalUnit;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.util.List;
import java.util.Objects;

/** The model of java.time.Period: date-based amount of years, months, and days in the ISO calendar. */
public final class Period implements ChronoPeriod, Serializable {
    public static final Period ZERO = new Period(0, 0, 0);
    private static final List<TemporalUnit> UNITS = List.of(ChronoUnit.YEARS, ChronoUnit.MONTHS, ChronoUnit.DAYS);

    private final int years;
    private final int months;
    private final int days;

    private Period(int years, int months, int days) {
        this.years = years;
        this.months = months;
        this.days = days;
    }

    private static Period create(int y, int m, int d) {
        return (y | m | d) == 0 ? ZERO : new Period(y, m, d);
    }

    public static Period ofYears(int years) { return create(years, 0, 0); }

    public static Period ofMonths(int months) { return create(0, months, 0); }

    public static Period ofWeeks(int weeks) { return create(0, 0, Math.multiplyExact(weeks, 7)); }

    public static Period ofDays(int days) { return create(0, 0, days); }

    public static Period of(int years, int months, int days) { return create(years, months, days); }

    public static Period from(TemporalAmount amount) {
        if (amount instanceof Period p) return p;
        Objects.requireNonNull(amount, "amount");
        int y = 0, m = 0, d = 0;
        for (TemporalUnit unit : amount.getUnits()) {
            long v = amount.get(unit);
            if (unit == ChronoUnit.YEARS) y = Math.toIntExact(v);
            else if (unit == ChronoUnit.MONTHS) m = Math.toIntExact(v);
            else if (unit == ChronoUnit.DAYS) d = Math.toIntExact(v);
            else throw new DateTimeException("Unit must be Years, Months or Days, but was " + unit);
        }
        return create(y, m, d);
    }

    public static Period parse(CharSequence text) {
        Objects.requireNonNull(text, "text");
        String s = text.toString();
        int len = s.length();
        int pos = 0;
        int sign = 1;
        if (pos < len && (s.charAt(pos) == '-' || s.charAt(pos) == '+')) {
            if (s.charAt(pos) == '-') sign = -1;
            pos++;
        }
        if (pos >= len || (s.charAt(pos) != 'P' && s.charAt(pos) != 'p')) {
            throw new DateTimeParseException("Text cannot be parsed to a Period", text, 0);
        }
        pos++;
        int y = 0, m = 0, d = 0;
        int lastRank = -1; // 0=Y, 1=M, 2=W, 3=D
        boolean seen = false;
        while (pos < len) {
            int start = pos;
            if (s.charAt(pos) == '-' || s.charAt(pos) == '+') pos++;
            int digStart = pos;
            while (pos < len && s.charAt(pos) >= '0' && s.charAt(pos) <= '9') pos++;
            if (pos == digStart || pos >= len) throw new DateTimeParseException("Text cannot be parsed to a Period", text, 0);
            char unit = Character.toUpperCase(s.charAt(pos++));
            int val;
            try {
                val = Math.multiplyExact(Integer.parseInt(s.substring(start, pos - 1)), sign);
            } catch (NumberFormatException | ArithmeticException e) {
                throw new DateTimeParseException("Text cannot be parsed to a Period", text, start, e);
            }
            if (unit == 'Y' && lastRank < 0) { y = val; lastRank = 0; }
            else if (unit == 'M' && lastRank < 1) { m = val; lastRank = 1; }
            else if (unit == 'W' && lastRank < 2) { d = Math.addExact(d, Math.multiplyExact(val, 7)); lastRank = 2; }
            else if (unit == 'D' && lastRank < 3) { d = Math.addExact(d, val); lastRank = 3; }
            else throw new DateTimeParseException("Text cannot be parsed to a Period", text, 0);
            seen = true;
        }
        if (!seen) throw new DateTimeParseException("Text cannot be parsed to a Period", text, 0);
        return create(y, m, d);
    }

    public static Period between(LocalDate startDateInclusive, LocalDate endDateExclusive) {
        return startDateInclusive.until(endDateExclusive);
    }

    @Override
    public long get(TemporalUnit unit) {
        if (unit == ChronoUnit.YEARS) return years;
        if (unit == ChronoUnit.MONTHS) return months;
        if (unit == ChronoUnit.DAYS) return days;
        throw new UnsupportedTemporalTypeException("Unsupported unit: ".concat(String.valueOf(unit)));
    }

    @Override
    public List<TemporalUnit> getUnits() { return UNITS; }

    @Override
    public IsoChronology getChronology() { return IsoChronology.INSTANCE; }

    @Override
    public boolean isZero() { return (years | months | days) == 0; }

    @Override
    public boolean isNegative() { return years < 0 || months < 0 || days < 0; }

    public int getYears() { return years; }

    public int getMonths() { return months; }

    public int getDays() { return days; }

    public Period withYears(int years) { return years == this.years ? this : create(years, months, days); }

    public Period withMonths(int months) { return months == this.months ? this : create(years, months, days); }

    public Period withDays(int days) { return days == this.days ? this : create(years, months, days); }

    @Override
    public Period plus(TemporalAmount amountToAdd) {
        Period o = from(amountToAdd);
        return create(Math.addExact(years, o.years), Math.addExact(months, o.months), Math.addExact(days, o.days));
    }

    public Period plusYears(long yearsToAdd) {
        return yearsToAdd == 0L ? this : create(Math.toIntExact(Math.addExact(years, yearsToAdd)), months, days);
    }

    public Period plusMonths(long monthsToAdd) {
        return monthsToAdd == 0L ? this : create(years, Math.toIntExact(Math.addExact(months, monthsToAdd)), days);
    }

    public Period plusDays(long daysToAdd) {
        return daysToAdd == 0L ? this : create(years, months, Math.toIntExact(Math.addExact(days, daysToAdd)));
    }

    @Override
    public Period minus(TemporalAmount amountToSubtract) {
        Period o = from(amountToSubtract);
        return create(Math.subtractExact(years, o.years), Math.subtractExact(months, o.months), Math.subtractExact(days, o.days));
    }

    public Period minusYears(long y) { return y == Long.MIN_VALUE ? plusYears(Long.MAX_VALUE).plusYears(1) : plusYears(-y); }

    public Period minusMonths(long m) { return m == Long.MIN_VALUE ? plusMonths(Long.MAX_VALUE).plusMonths(1) : plusMonths(-m); }

    public Period minusDays(long d) { return d == Long.MIN_VALUE ? plusDays(Long.MAX_VALUE).plusDays(1) : plusDays(-d); }

    @Override
    public Period multipliedBy(int scalar) {
        if (this == ZERO || scalar == 1) return this;
        return create(Math.multiplyExact(years, scalar), Math.multiplyExact(months, scalar), Math.multiplyExact(days, scalar));
    }

    @Override
    public Period negated() { return multipliedBy(-1); }

    @Override
    public Period normalized() {
        long totalMonths = toTotalMonths();
        long splitYears = totalMonths / 12L;
        int splitMonths = (int) (totalMonths % 12L);
        return splitYears == years && splitMonths == months ? this : create(Math.toIntExact(splitYears), splitMonths, days);
    }

    public long toTotalMonths() {
        return years * 12L + months;
    }

    @Override
    public Temporal addTo(Temporal temporal) {
        Objects.requireNonNull(temporal, "temporal");
        if (months == 0) {
            if (years != 0) temporal = temporal.plus(years, ChronoUnit.YEARS);
        } else {
            long total = toTotalMonths();
            if (total != 0L) temporal = temporal.plus(total, ChronoUnit.MONTHS);
        }
        if (days != 0) temporal = temporal.plus(days, ChronoUnit.DAYS);
        return temporal;
    }

    @Override
    public Temporal subtractFrom(Temporal temporal) {
        Objects.requireNonNull(temporal, "temporal");
        if (months == 0) {
            if (years != 0) temporal = temporal.minus(years, ChronoUnit.YEARS);
        } else {
            long total = toTotalMonths();
            if (total != 0L) temporal = temporal.minus(total, ChronoUnit.MONTHS);
        }
        if (days != 0) temporal = temporal.minus(days, ChronoUnit.DAYS);
        return temporal;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Period p && years == p.years && months == p.months && days == p.days;
    }

    @Override
    public int hashCode() {
        return years + Integer.rotateLeft(months, 8) + Integer.rotateLeft(days, 16);
    }

    @Override
    public String toString() {
        if (isZero()) return "P0D";
        StringBuilder b = new StringBuilder("P");
        if (years != 0) b.append(years).append('Y');
        if (months != 0) b.append(months).append('M');
        if (days != 0) b.append(days).append('D');
        return b.toString();
    }
}
