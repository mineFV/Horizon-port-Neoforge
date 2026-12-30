package java.time;

import java.io.Serializable;
import java.time.chrono.ChronoLocalDateTime;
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
import java.time.temporal.ValueRange;
import java.util.Objects;

/** The model of java.time.LocalDateTime. */
public final class LocalDateTime implements Temporal, TemporalAdjuster, ChronoLocalDateTime<LocalDate>, Serializable {
    public static final LocalDateTime MIN = LocalDateTime.of(LocalDate.MIN, LocalTime.MIN);
    public static final LocalDateTime MAX = LocalDateTime.of(LocalDate.MAX, LocalTime.MAX);

    private static final long NANOS_PER_DAY = 86_400_000_000_000L;

    private final LocalDate date;
    private final LocalTime time;

    private LocalDateTime(LocalDate date, LocalTime time) {
        this.date = date;
        this.time = time;
    }

    public static LocalDateTime now() { return now(Clock.systemDefaultZone()); }

    public static LocalDateTime now(ZoneId zone) { return now(Clock.system(zone)); }

    public static LocalDateTime now(Clock clock) {
        Objects.requireNonNull(clock, "clock");
        Instant inst = clock.instant();
        return ofInstant(inst, clock.getZone());
    }

    public static LocalDateTime of(int year, Month month, int dayOfMonth, int hour, int minute) {
        return new LocalDateTime(LocalDate.of(year, month, dayOfMonth), LocalTime.of(hour, minute));
    }

    public static LocalDateTime of(int year, Month month, int dayOfMonth, int hour, int minute, int second) {
        return new LocalDateTime(LocalDate.of(year, month, dayOfMonth), LocalTime.of(hour, minute, second));
    }

    public static LocalDateTime of(int year, Month month, int dayOfMonth, int hour, int minute, int second, int nanoOfSecond) {
        return new LocalDateTime(LocalDate.of(year, month, dayOfMonth), LocalTime.of(hour, minute, second, nanoOfSecond));
    }

    public static LocalDateTime of(int year, int month, int dayOfMonth, int hour, int minute) {
        return new LocalDateTime(LocalDate.of(year, month, dayOfMonth), LocalTime.of(hour, minute));
    }

    public static LocalDateTime of(int year, int month, int dayOfMonth, int hour, int minute, int second) {
        return new LocalDateTime(LocalDate.of(year, month, dayOfMonth), LocalTime.of(hour, minute, second));
    }

    public static LocalDateTime of(int year, int month, int dayOfMonth, int hour, int minute, int second, int nanoOfSecond) {
        return new LocalDateTime(LocalDate.of(year, month, dayOfMonth), LocalTime.of(hour, minute, second, nanoOfSecond));
    }

    public static LocalDateTime of(LocalDate date, LocalTime time) {
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(time, "time");
        return new LocalDateTime(date, time);
    }

    public static LocalDateTime ofInstant(Instant instant, ZoneId zone) {
        Objects.requireNonNull(instant, "instant");
        Objects.requireNonNull(zone, "zone");
        return ofEpochSecond(instant.getEpochSecond(), instant.getNano(), zone.getRules().getOffset(instant));
    }

    public static LocalDateTime ofEpochSecond(long epochSecond, int nanoOfSecond, ZoneOffset offset) {
        Objects.requireNonNull(offset, "offset");
        ChronoField.NANO_OF_SECOND.checkValidValue(nanoOfSecond);
        long localSec = epochSecond + offset.getTotalSeconds();
        long localDay = Math.floorDiv(localSec, 86400L);
        int secsOfDay = (int) Math.floorMod(localSec, 86400L);
        return new LocalDateTime(LocalDate.ofEpochDay(localDay), LocalTime.ofNanoOfDay(secsOfDay * 1_000_000_000L + nanoOfSecond));
    }

    public static LocalDateTime from(TemporalAccessor temporal) {
        if (temporal instanceof LocalDateTime dt) return dt;
        if (temporal instanceof ZonedDateTime zdt) return zdt.toLocalDateTime();
        if (temporal instanceof OffsetDateTime odt) return odt.toLocalDateTime();
        return new LocalDateTime(LocalDate.from(temporal), LocalTime.from(temporal));
    }

    public static LocalDateTime parse(CharSequence text) {
        return parse(text, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    public static LocalDateTime parse(CharSequence text, DateTimeFormatter formatter) {
        Objects.requireNonNull(formatter, "formatter");
        return formatter.parse(text, LocalDateTime::from);
    }

    @Override public LocalDate toLocalDate() { return date; }
    @Override public LocalTime toLocalTime() { return time; }

    public int getYear() { return date.getYear(); }
    public int getMonthValue() { return date.getMonthValue(); }
    public Month getMonth() { return date.getMonth(); }
    public int getDayOfMonth() { return date.getDayOfMonth(); }
    public int getDayOfYear() { return date.getDayOfYear(); }
    public DayOfWeek getDayOfWeek() { return date.getDayOfWeek(); }
    public int getHour() { return time.getHour(); }
    public int getMinute() { return time.getMinute(); }
    public int getSecond() { return time.getSecond(); }
    public int getNano() { return time.getNano(); }

    private LocalDateTime replace(LocalDate d, LocalTime t) {
        return (d == date && t == time) ? this : new LocalDateTime(d, t);
    }

    @Override
    public boolean isSupported(TemporalField field) {
        if (field instanceof ChronoField cf) return cf.isDateBased() || cf.isTimeBased();
        return field != null && field.isSupportedBy(this);
    }

    @Override
    public boolean isSupported(TemporalUnit unit) {
        if (unit instanceof ChronoUnit cu) return cu.isDateBased() || cu.isTimeBased();
        return unit != null && unit.isSupportedBy(this);
    }

    @Override
    public ValueRange range(TemporalField field) {
        if (field instanceof ChronoField cf) return cf.isTimeBased() ? time.range(cf) : date.range(cf);
        return field.rangeRefinedBy(this);
    }

    @Override
    public int get(TemporalField field) {
        if (field instanceof ChronoField cf) return cf.isTimeBased() ? time.get(cf) : date.get(cf);
        return ChronoLocalDateTime.super.get(field);
    }

    @Override
    public long getLong(TemporalField field) {
        if (field instanceof ChronoField cf) return cf.isTimeBased() ? time.getLong(cf) : date.getLong(cf);
        return field.getFrom(this);
    }

    @Override
    public LocalDateTime with(TemporalAdjuster adjuster) {
        if (adjuster instanceof LocalDate d) return replace(d, time);
        if (adjuster instanceof LocalTime t) return replace(date, t);
        if (adjuster instanceof LocalDateTime dt) return dt;
        return (LocalDateTime) adjuster.adjustInto(this);
    }

    @Override
    public LocalDateTime with(TemporalField field, long newValue) {
        if (field instanceof ChronoField cf) {
            return cf.isTimeBased() ? replace(date, time.with(cf, newValue)) : replace(date.with(cf, newValue), time);
        }
        return field.adjustInto(this, newValue);
    }

    public LocalDateTime withYear(int year) { return replace(date.withYear(year), time); }
    public LocalDateTime withMonth(int month) { return replace(date.withMonth(month), time); }
    public LocalDateTime withDayOfMonth(int day) { return replace(date.withDayOfMonth(day), time); }
    public LocalDateTime withDayOfYear(int doy) { return replace(date.withDayOfYear(doy), time); }
    public LocalDateTime withHour(int hour) { return replace(date, time.withHour(hour)); }
    public LocalDateTime withMinute(int min) { return replace(date, time.withMinute(min)); }
    public LocalDateTime withSecond(int sec) { return replace(date, time.withSecond(sec)); }
    public LocalDateTime withNano(int nano) { return replace(date, time.withNano(nano)); }

    public LocalDateTime truncatedTo(TemporalUnit unit) { return replace(date, time.truncatedTo(unit)); }

    @Override
    public LocalDateTime plus(TemporalAmount amountToAdd) {
        if (amountToAdd instanceof Period p) return replace(date.plus(p), time);
        return (LocalDateTime) amountToAdd.addTo(this);
    }

    @Override
    public LocalDateTime plus(long amountToAdd, TemporalUnit unit) {
        if (unit instanceof ChronoUnit cu) {
            return switch (cu) {
                case NANOS -> plusNanos(amountToAdd);
                case MICROS -> plusDays(amountToAdd / 86_400_000_000L).plusNanos((amountToAdd % 86_400_000_000L) * 1000L);
                case MILLIS -> plusDays(amountToAdd / 86_400_000L).plusNanos((amountToAdd % 86_400_000L) * 1_000_000L);
                case SECONDS -> plusSeconds(amountToAdd);
                case MINUTES -> plusMinutes(amountToAdd);
                case HOURS -> plusHours(amountToAdd);
                case HALF_DAYS -> plusDays(amountToAdd / 256L).plusHours((amountToAdd % 256L) * 12L);
                default -> replace(date.plus(amountToAdd, unit), time);
            };
        }
        return unit.addTo(this, amountToAdd);
    }

    public LocalDateTime plusYears(long y) { return replace(date.plusYears(y), time); }
    public LocalDateTime plusMonths(long m) { return replace(date.plusMonths(m), time); }
    public LocalDateTime plusWeeks(long w) { return replace(date.plusWeeks(w), time); }
    public LocalDateTime plusDays(long d) { return replace(date.plusDays(d), time); }
    public LocalDateTime plusHours(long h) { return plusOverflow(date, h, 0L, 0L, 0L, 1); }
    public LocalDateTime plusMinutes(long m) { return plusOverflow(date, 0L, m, 0L, 0L, 1); }
    public LocalDateTime plusSeconds(long s) { return plusOverflow(date, 0L, 0L, s, 0L, 1); }
    public LocalDateTime plusNanos(long n) { return plusOverflow(date, 0L, 0L, 0L, n, 1); }

    @Override
    public LocalDateTime minus(TemporalAmount amountToSubtract) {
        if (amountToSubtract instanceof Period p) return replace(date.minus(p), time);
        return (LocalDateTime) amountToSubtract.subtractFrom(this);
    }

    @Override
    public LocalDateTime minus(long amountToSubtract, TemporalUnit unit) {
        return amountToSubtract == Long.MIN_VALUE ? plus(Long.MAX_VALUE, unit).plus(1L, unit) : plus(-amountToSubtract, unit);
    }

    public LocalDateTime minusYears(long y) { return replace(date.minusYears(y), time); }
    public LocalDateTime minusMonths(long m) { return replace(date.minusMonths(m), time); }
    public LocalDateTime minusWeeks(long w) { return replace(date.minusWeeks(w), time); }
    public LocalDateTime minusDays(long d) { return replace(date.minusDays(d), time); }
    public LocalDateTime minusHours(long h) { return plusOverflow(date, h, 0L, 0L, 0L, -1); }
    public LocalDateTime minusMinutes(long m) { return plusOverflow(date, 0L, m, 0L, 0L, -1); }
    public LocalDateTime minusSeconds(long s) { return plusOverflow(date, 0L, 0L, s, 0L, -1); }
    public LocalDateTime minusNanos(long n) { return plusOverflow(date, 0L, 0L, 0L, n, -1); }

    private LocalDateTime plusOverflow(LocalDate baseDate, long hours, long minutes, long seconds, long nanos, int sign) {
        if ((hours | minutes | seconds | nanos) == 0L) return replace(baseDate, time);
        long totDays = nanos / NANOS_PER_DAY + seconds / 86400L + minutes / 1440L + hours / 24L;
        totDays *= sign;
        long totNanos = (nanos % NANOS_PER_DAY)
                + (seconds % 86400L) * 1_000_000_000L
                + (minutes % 1440L) * 60_000_000_000L
                + (hours % 24L) * 3_600_000_000_000L;
        long cur = time.toNanoOfDay();
        totNanos = totNanos * sign + cur;
        totDays += Math.floorDiv(totNanos, NANOS_PER_DAY);
        long newNod = Math.floorMod(totNanos, NANOS_PER_DAY);
        return replace(baseDate.plusDays(totDays), newNod == cur ? time : LocalTime.ofNanoOfDay(newNod));
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R> R query(TemporalQuery<R> query) {
        if (query == TemporalQueries.localDate()) return (R) date;
        return ChronoLocalDateTime.super.query(query);
    }

    @Override
    public long until(Temporal endExclusive, TemporalUnit unit) {
        LocalDateTime end = from(endExclusive);
        if (unit instanceof ChronoUnit cu) {
            if (cu.isTimeBased()) {
                long days = date.until(end.date, ChronoUnit.DAYS);
                long timePart = end.time.toNanoOfDay() - time.toNanoOfDay();
                if (days > 0L && timePart < 0L) { days--; timePart += NANOS_PER_DAY; }
                else if (days < 0L && timePart > 0L) { days++; timePart -= NANOS_PER_DAY; }
                return switch (cu) {
                    case NANOS -> Math.addExact(Math.multiplyExact(days, NANOS_PER_DAY), timePart);
                    case MICROS -> Math.addExact(Math.multiplyExact(days, 86_400_000_000L), timePart / 1000L);
                    case MILLIS -> Math.addExact(Math.multiplyExact(days, 86_400_000L), timePart / 1_000_000L);
                    case SECONDS -> Math.addExact(Math.multiplyExact(days, 86400L), timePart / 1_000_000_000L);
                    case MINUTES -> Math.addExact(Math.multiplyExact(days, 1440L), timePart / 60_000_000_000L);
                    case HOURS -> Math.addExact(Math.multiplyExact(days, 24L), timePart / 3_600_000_000_000L);
                    case HALF_DAYS -> Math.addExact(Math.multiplyExact(days, 2L), timePart / (12L * 3_600_000_000_000L));
                    default -> throw new AssertionError();
                };
            }
            LocalDate endDate = end.date;
            if (endDate.isAfter(date) && end.time.isBefore(time)) endDate = endDate.minusDays(1);
            else if (endDate.isBefore(date) && end.time.isAfter(time)) endDate = endDate.plusDays(1);
            return date.until(endDate, unit);
        }
        return unit.between(this, end);
    }

    public String format(DateTimeFormatter formatter) {
        Objects.requireNonNull(formatter, "formatter");
        return formatter.format(this);
    }

    public OffsetDateTime atOffset(ZoneOffset offset) { return OffsetDateTime.of(this, offset); }

    @Override
    public ZonedDateTime atZone(ZoneId zone) { return ZonedDateTime.of(this, zone); }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof LocalDateTime o && date.equals(o.date) && time.equals(o.time);
    }

    @Override
    public int hashCode() { return date.hashCode() ^ time.hashCode(); }

    @Override
    public String toString() { return date.toString().concat("T").concat(time.toString()); }
}
