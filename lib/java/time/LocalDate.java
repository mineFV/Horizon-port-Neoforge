package java.time;

import java.time.chrono.ChronoLocalDate;
import java.time.chrono.IsoChronology;
import java.time.chrono.IsoEra;
import java.time.format.DateTimeFormatter;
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
import java.util.stream.LongStream;
import java.util.stream.Stream;

/** The model of java.time.LocalDate: complete ISO-8601 calendar date. */
public final class LocalDate implements Temporal, TemporalAdjuster, ChronoLocalDate, java.io.Serializable {
    private static final long serialVersionUID = 2942565459149668126L;
    private static final long FIRST_DAY = -365243219162L, LAST_DAY = 365241780471L;

    public static final LocalDate MIN = new LocalDate(-999999999, 1, 1);
    public static final LocalDate MAX = new LocalDate(999999999, 12, 31);
    public static final LocalDate EPOCH = new LocalDate(1970, 1, 1);

    private final int year;
    private final int month;
    private final int day;

    private LocalDate(int year, int month, int day) {
        this.year = year;
        this.month = month;
        this.day = day;
    }

    /** System local offset at an epoch second (localtime.rs). */
    static native int jOffset(long epochSecond);

    /** Not the JDK's: a moment's milliseconds, on the clocks of where the system is. */
    public static long jLocal(long millis) {
        return millis + jOffset(Math.floorDiv(millis, 1000L)) * 1000L;
    }

    public static LocalDate now() {
        long now = Math.floorDiv(System.currentTimeMillis(), 1000L);
        return ofEpochDay(Math.floorDiv(now + jOffset(now), 86400L));
    }

    public static LocalDate now(ZoneId zone) {
        return now(Clock.system(zone));
    }

    public static LocalDate now(Clock clock) {
        Objects.requireNonNull(clock, "clock");
        Instant inst = clock.instant();
        return ofInstant(inst, clock.getZone());
    }

    public static LocalDate of(int year, Month month, int dayOfMonth) {
        if (month == null) throw new NullPointerException("month");
        return of(year, month.getValue(), dayOfMonth);
    }

    public static LocalDate of(int year, int month, int dayOfMonth) {
        ChronoField.YEAR.checkValidValue(year);
        ChronoField.MONTH_OF_YEAR.checkValidValue(month);
        ChronoField.DAY_OF_MONTH.checkValidValue(dayOfMonth);
        if (dayOfMonth > length(year, month)) {
            if (dayOfMonth == 29) {
                throw new DateTimeException("Invalid date 'February 29' as '".concat(Integer.toString(year)).concat("' is not a leap year"));
            }
            throw new DateTimeException("Invalid date '".concat(Month.of(month).name()).concat(" ").concat(Integer.toString(dayOfMonth)).concat("'"));
        }
        return new LocalDate(year, month, dayOfMonth);
    }

    public static LocalDate ofYearDay(int year, int dayOfYear) {
        ChronoField.YEAR.checkValidValue(year);
        ChronoField.DAY_OF_YEAR.checkValidValue(dayOfYear);
        boolean leap = leap(year);
        if (dayOfYear == 366 && !leap) {
            throw new DateTimeException("Invalid date 'DayOfYear 366' as '".concat(Integer.toString(year)).concat("' is not a leap year"));
        }
        Month m = Month.of((dayOfYear - 1) / 31 + 1);
        int monthEnd = m.firstDayOfYear(leap) + m.length(leap) - 1;
        if (dayOfYear > monthEnd) m = m.plus(1);
        int dom = dayOfYear - m.firstDayOfYear(leap) + 1;
        return new LocalDate(year, m.getValue(), dom);
    }

    public static LocalDate ofInstant(Instant instant, ZoneId zone) {
        Objects.requireNonNull(instant, "instant");
        Objects.requireNonNull(zone, "zone");
        ZoneOffset offset = zone.getRules().getOffset(instant);
        long localSec = instant.getEpochSecond() + offset.getTotalSeconds();
        return ofEpochDay(Math.floorDiv(localSec, 86400L));
    }

    public static LocalDate ofEpochDay(long epochDay) {
        ChronoField.EPOCH_DAY.checkValidValue(epochDay);
        long days = epochDay + 719468L;
        long cycle = Math.floorDiv(days, 146097L);
        int in = (int) (days - cycle * 146097L);
        int y = (in - in / 1460 + in / 36524 - in / 146096) / 365;
        int rest = in - (365 * y + y / 4 - y / 100);
        int march = (5 * rest + 2) / 153;
        int d = rest - (153 * march + 2) / 5 + 1;
        int m = march < 10 ? march + 3 : march - 9;
        return new LocalDate((int) (y + cycle * 400L) + (m <= 2 ? 1 : 0), m, d);
    }

    public static LocalDate from(TemporalAccessor temporal) {
        if (temporal instanceof LocalDate d) return d;
        Objects.requireNonNull(temporal, "temporal");
        LocalDate d = temporal.query(TemporalQueries.localDate());
        if (d == null) {
            throw new DateTimeException("Unable to obtain LocalDate from TemporalAccessor: " + temporal + " of type " + temporal.getClass().getName());
        }
        return d;
    }

    public static LocalDate parse(CharSequence text) {
        return parse(text, DateTimeFormatter.ISO_LOCAL_DATE);
    }

    public static LocalDate parse(CharSequence text, DateTimeFormatter formatter) {
        Objects.requireNonNull(formatter, "formatter");
        return formatter.parse(text, LocalDate::from);
    }

    private static boolean leap(long year) {
        return (year & 3L) == 0L && (year % 100L != 0L || year % 400L == 0L);
    }

    private static int length(int year, int month) {
        if (month == 2) return leap(year) ? 29 : 28;
        return month == 4 || month == 6 || month == 9 || month == 11 ? 30 : 31;
    }

    private static LocalDate clampDay(int year, int month, int day) {
        int max = length(year, month);
        return new LocalDate(year, month, Math.min(day, max));
    }

    private long getProlepticMonth() { return year * 12L + month - 1L; }

    @Override
    public IsoChronology getChronology() { return IsoChronology.INSTANCE; }

    @Override
    public IsoEra getEra() { return year >= 1 ? IsoEra.CE : IsoEra.BCE; }

    public int getYear() { return year; }

    public int getMonthValue() { return month; }

    public Month getMonth() { return Month.of(month); }

    public int getDayOfMonth() { return day; }

    public int getDayOfYear() {
        return getMonth().firstDayOfYear(isLeapYear()) + day - 1;
    }

    public DayOfWeek getDayOfWeek() {
        return DayOfWeek.of((int) Math.floorMod(toEpochDay() + 3L, 7L) + 1);
    }

    @Override
    public boolean isLeapYear() { return leap(year); }

    @Override
    public int lengthOfMonth() { return length(year, month); }

    @Override
    public int lengthOfYear() { return leap(year) ? 366 : 365; }

    @Override
    public boolean isSupported(TemporalField field) {
        return ChronoLocalDate.super.isSupported(field);
    }

    @Override
    public boolean isSupported(TemporalUnit unit) {
        return ChronoLocalDate.super.isSupported(unit);
    }

    @Override
    public ValueRange range(TemporalField field) {
        if (field instanceof ChronoField cf) {
            if (cf.isDateBased()) {
                return switch (cf) {
                    case DAY_OF_MONTH -> ValueRange.of(1, lengthOfMonth());
                    case DAY_OF_YEAR -> ValueRange.of(1, lengthOfYear());
                    case ALIGNED_WEEK_OF_MONTH -> ValueRange.of(1, month == 2 && !isLeapYear() ? 4 : 5);
                    case YEAR_OF_ERA -> year <= 0 ? ValueRange.of(1, Year.MAX_VALUE + 1L) : ValueRange.of(1, Year.MAX_VALUE);
                    default -> cf.range();
                };
            }
            throw new UnsupportedTemporalTypeException("Unsupported field: ".concat(field.toString()));
        }
        return field.rangeRefinedBy(this);
    }

    @Override
    public long getLong(TemporalField field) {
        if (field instanceof ChronoField cf) {
            return switch (cf) {
                case DAY_OF_WEEK -> getDayOfWeek().getValue();
                case ALIGNED_DAY_OF_WEEK_IN_MONTH -> ((day - 1) % 7) + 1;
                case ALIGNED_DAY_OF_WEEK_IN_YEAR -> ((getDayOfYear() - 1) % 7) + 1;
                case DAY_OF_MONTH -> day;
                case DAY_OF_YEAR -> getDayOfYear();
                case EPOCH_DAY -> toEpochDay();
                case ALIGNED_WEEK_OF_MONTH -> ((day - 1) / 7) + 1;
                case ALIGNED_WEEK_OF_YEAR -> ((getDayOfYear() - 1) / 7) + 1;
                case MONTH_OF_YEAR -> month;
                case PROLEPTIC_MONTH -> getProlepticMonth();
                case YEAR_OF_ERA -> year >= 1 ? year : 1 - year;
                case YEAR -> year;
                case ERA -> year >= 1 ? 1 : 0;
                default -> throw new UnsupportedTemporalTypeException("Unsupported field: ".concat(field.toString()));
            };
        }
        return field.getFrom(this);
    }

    @Override
    public LocalDate with(TemporalAdjuster adjuster) {
        if (adjuster instanceof LocalDate d) return d;
        return (LocalDate) adjuster.adjustInto(this);
    }

    @Override
    public LocalDate with(TemporalField field, long newValue) {
        if (field instanceof ChronoField cf) {
            cf.checkValidValue(newValue);
            return switch (cf) {
                case DAY_OF_WEEK -> plusDays(newValue - getDayOfWeek().getValue());
                case ALIGNED_DAY_OF_WEEK_IN_MONTH -> plusDays(newValue - getLong(ChronoField.ALIGNED_DAY_OF_WEEK_IN_MONTH));
                case ALIGNED_DAY_OF_WEEK_IN_YEAR -> plusDays(newValue - getLong(ChronoField.ALIGNED_DAY_OF_WEEK_IN_YEAR));
                case DAY_OF_MONTH -> withDayOfMonth((int) newValue);
                case DAY_OF_YEAR -> withDayOfYear((int) newValue);
                case EPOCH_DAY -> ofEpochDay(newValue);
                case ALIGNED_WEEK_OF_MONTH -> plusWeeks(newValue - getLong(ChronoField.ALIGNED_WEEK_OF_MONTH));
                case ALIGNED_WEEK_OF_YEAR -> plusWeeks(newValue - getLong(ChronoField.ALIGNED_WEEK_OF_YEAR));
                case MONTH_OF_YEAR -> withMonth((int) newValue);
                case PROLEPTIC_MONTH -> plusMonths(newValue - getProlepticMonth());
                case YEAR_OF_ERA -> withYear((int) (year >= 1 ? newValue : 1 - newValue));
                case YEAR -> withYear((int) newValue);
                case ERA -> getLong(ChronoField.ERA) == newValue ? this : withYear(1 - year);
                default -> throw new UnsupportedTemporalTypeException("Unsupported field: ".concat(field.toString()));
            };
        }
        return field.adjustInto(this, newValue);
    }

    public LocalDate withYear(int year) {
        if (this.year == year) return this;
        ChronoField.YEAR.checkValidValue(year);
        return clampDay(year, month, day);
    }

    public LocalDate withMonth(int month) {
        if (this.month == month) return this;
        ChronoField.MONTH_OF_YEAR.checkValidValue(month);
        return clampDay(year, month, day);
    }

    public LocalDate withDayOfMonth(int dayOfMonth) {
        if (this.day == dayOfMonth) return this;
        return of(year, month, dayOfMonth);
    }

    public LocalDate withDayOfYear(int dayOfYear) {
        if (getDayOfYear() == dayOfYear) return this;
        return ofYearDay(year, dayOfYear);
    }

    @Override
    public LocalDate plus(TemporalAmount amountToAdd) {
        if (amountToAdd instanceof Period p) return plusMonths(p.toTotalMonths()).plusDays(p.getDays());
        return (LocalDate) amountToAdd.addTo(this);
    }

    @Override
    public LocalDate plus(long amountToAdd, TemporalUnit unit) {
        if (unit instanceof ChronoUnit cu) {
            return switch (cu) {
                case DAYS -> plusDays(amountToAdd);
                case WEEKS -> plusWeeks(amountToAdd);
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

    public LocalDate plusYears(long yearsToAdd) {
        if (yearsToAdd == 0L) return this;
        int newYear = ChronoField.YEAR.checkValidIntValue(year + yearsToAdd);
        return clampDay(newYear, month, day);
    }

    public LocalDate plusMonths(long monthsToAdd) {
        if (monthsToAdd == 0L) return this;
        long calc = getProlepticMonth() + monthsToAdd;
        int newYear = ChronoField.YEAR.checkValidIntValue(Math.floorDiv(calc, 12L));
        int newMonth = (int) Math.floorMod(calc, 12L) + 1;
        return clampDay(newYear, newMonth, day);
    }

    public LocalDate plusWeeks(long weeksToAdd) {
        return plusDays(Math.multiplyExact(weeksToAdd, 7L));
    }

    public LocalDate plusDays(long daysToAdd) {
        if (daysToAdd == 0L) return this;
        return ofEpochDay(Math.addExact(toEpochDay(), daysToAdd));
    }

    @Override
    public LocalDate minus(TemporalAmount amountToSubtract) {
        if (amountToSubtract instanceof Period p) return minusMonths(p.toTotalMonths()).minusDays(p.getDays());
        return (LocalDate) amountToSubtract.subtractFrom(this);
    }

    @Override
    public LocalDate minus(long amountToSubtract, TemporalUnit unit) {
        return amountToSubtract == Long.MIN_VALUE ? plus(Long.MAX_VALUE, unit).plus(1L, unit) : plus(-amountToSubtract, unit);
    }

    public LocalDate minusYears(long y) { return y == Long.MIN_VALUE ? plusYears(Long.MAX_VALUE).plusYears(1) : plusYears(-y); }

    public LocalDate minusMonths(long m) { return m == Long.MIN_VALUE ? plusMonths(Long.MAX_VALUE).plusMonths(1) : plusMonths(-m); }

    public LocalDate minusWeeks(long w) { return w == Long.MIN_VALUE ? plusWeeks(Long.MAX_VALUE).plusWeeks(1) : plusWeeks(-w); }

    public LocalDate minusDays(long d) { return d == Long.MIN_VALUE ? plusDays(Long.MAX_VALUE).plusDays(1) : plusDays(-d); }

    @Override
    @SuppressWarnings("unchecked")
    public <R> R query(TemporalQuery<R> query) {
        if (query == TemporalQueries.localDate()) return (R) this;
        return ChronoLocalDate.super.query(query);
    }

    @Override
    public long until(Temporal endExclusive, TemporalUnit unit) {
        LocalDate end = from(endExclusive);
        if (unit instanceof ChronoUnit cu) {
            return switch (cu) {
                case DAYS -> end.toEpochDay() - toEpochDay();
                case WEEKS -> (end.toEpochDay() - toEpochDay()) / 7L;
                case MONTHS -> monthsUntil(end);
                case YEARS -> monthsUntil(end) / 12L;
                case DECADES -> monthsUntil(end) / 120L;
                case CENTURIES -> monthsUntil(end) / 1200L;
                case MILLENNIA -> monthsUntil(end) / 12000L;
                case ERAS -> end.getLong(ChronoField.ERA) - getLong(ChronoField.ERA);
                default -> throw new UnsupportedTemporalTypeException("Unsupported unit: ".concat(unit.toString()));
            };
        }
        return unit.between(this, end);
    }

    private long monthsUntil(LocalDate end) {
        long p1 = getProlepticMonth() * 32L + day;
        long p2 = end.getProlepticMonth() * 32L + end.day;
        return (p2 - p1) / 32L;
    }

    @Override
    public Period until(ChronoLocalDate endDateExclusive) {
        LocalDate end = from(endDateExclusive);
        long totalMonths = end.getProlepticMonth() - getProlepticMonth();
        int days = end.day - day;
        if (totalMonths > 0L && days < 0) {
            totalMonths--;
            LocalDate calc = plusMonths(totalMonths);
            days = (int) (end.toEpochDay() - calc.toEpochDay());
        } else if (totalMonths < 0L && days > 0) {
            totalMonths++;
            days -= end.lengthOfMonth();
        }
        return Period.of(Math.toIntExact(totalMonths / 12L), (int) (totalMonths % 12L), days);
    }

    public Stream<LocalDate> datesUntil(LocalDate endExclusive) {
        long start = toEpochDay();
        long end = endExclusive.toEpochDay();
        if (end < start) throw new IllegalArgumentException(endExclusive + " < " + this);
        return LongStream.range(start, end).mapToObj(LocalDate::ofEpochDay);
    }

    public Stream<LocalDate> datesUntil(LocalDate endExclusive, Period step) {
        if (step.isZero()) throw new IllegalArgumentException("step is zero");
        long end = endExclusive.toEpochDay();
        long start = toEpochDay();
        long span = end - start;
        long months = step.toTotalMonths();
        int days = step.getDays();
        if ((months < 0L && days > 0) || (months > 0L && days < 0)) {
            throw new IllegalArgumentException("period months and days are of opposite sign");
        }
        if (span == 0L) return Stream.empty();
        int sign = months > 0L || days > 0 ? 1 : -1;
        if ((sign < 0) ^ (span < 0L)) throw new IllegalArgumentException(endExclusive + (sign < 0 ? " > " : " < ") + this);
        java.util.ArrayList<LocalDate> out = new java.util.ArrayList<>();
        long k = 0L;
        while (true) {
            LocalDate cur = plusMonths(months * k).plusDays((long) days * k);
            if (sign > 0 ? cur.toEpochDay() >= end : cur.toEpochDay() <= end) break;
            out.add(cur);
            k++;
        }
        return out.stream();
    }

    public String format(DateTimeFormatter formatter) {
        Objects.requireNonNull(formatter, "formatter");
        return formatter.format(this);
    }

    @Override
    public LocalDateTime atTime(LocalTime time) { return LocalDateTime.of(this, time); }

    public LocalDateTime atTime(int hour, int minute) { return atTime(LocalTime.of(hour, minute)); }

    public LocalDateTime atTime(int hour, int minute, int second) { return atTime(LocalTime.of(hour, minute, second)); }

    public LocalDateTime atTime(int hour, int minute, int second, int nanoOfSecond) {
        return atTime(LocalTime.of(hour, minute, second, nanoOfSecond));
    }

    public OffsetDateTime atTime(OffsetTime time) {
        return OffsetDateTime.of(LocalDateTime.of(this, time.toLocalTime()), time.getOffset());
    }

    public LocalDateTime atStartOfDay() { return LocalDateTime.of(this, LocalTime.MIDNIGHT); }

    public ZonedDateTime atStartOfDay(ZoneId zone) {
        Objects.requireNonNull(zone, "zone");
        LocalDateTime ldt = atStartOfDay();
        if (!(zone instanceof ZoneOffset)) {
            java.time.zone.ZoneOffsetTransition tr = zone.getRules().getTransition(ldt);
            if (tr != null && tr.isGap()) ldt = tr.getDateTimeAfter();
        }
        return ZonedDateTime.of(ldt, zone);
    }

    @Override
    public long toEpochDay() {
        long before = year - 1L;
        return 365L * before + Math.floorDiv(before, 4L) - Math.floorDiv(before, 100L) + Math.floorDiv(before, 400L) + getDayOfYear() - 719163L;
    }

    public long toEpochSecond(LocalTime time, ZoneOffset offset) {
        Objects.requireNonNull(time, "time");
        Objects.requireNonNull(offset, "offset");
        return toEpochDay() * 86400L + time.toSecondOfDay() - offset.getTotalSeconds();
    }

    private int compare(LocalDate other) {
        if (year != other.year) return year - other.year;
        return month != other.month ? month - other.month : day - other.day;
    }

    @Override
    public int compareTo(ChronoLocalDate other) {
        return other instanceof LocalDate d ? compare(d) : Long.compare(toEpochDay(), other.toEpochDay());
    }

    @Override
    public boolean isAfter(ChronoLocalDate other) { return compareTo(other) > 0; }

    @Override
    public boolean isBefore(ChronoLocalDate other) { return compareTo(other) < 0; }

    @Override
    public boolean isEqual(ChronoLocalDate other) { return compareTo(other) == 0; }

    @Override
    public boolean equals(Object other) {
        return other instanceof LocalDate date && compare(date) == 0;
    }

    @Override
    public int hashCode() {
        return (year & 0xFFFFF800) ^ ((year << 11) + (month << 6) + day);
    }

    @Override
    public String toString() {
        String digits = Integer.toString(Math.abs(year));
        while (digits.length() < 4) digits = "0".concat(digits);
        String sign = year < 0 ? "-" : year > 9999 ? "+" : "";
        return sign.concat(digits).concat(month < 10 ? "-0" : "-").concat(Integer.toString(month))
                .concat(day < 10 ? "-0" : "-").concat(Integer.toString(day));
    }
}
