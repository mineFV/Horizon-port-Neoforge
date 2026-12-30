package java.time;

import java.io.Serializable;
import java.time.chrono.IsoChronology;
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
import java.util.Comparator;
import java.util.Objects;

/** The model of java.time.OffsetDateTime. */
public final class OffsetDateTime implements Temporal, TemporalAdjuster, Comparable<OffsetDateTime>, Serializable {
    public static final OffsetDateTime MIN = LocalDateTime.MIN.atOffset(ZoneOffset.MAX);
    public static final OffsetDateTime MAX = LocalDateTime.MAX.atOffset(ZoneOffset.MIN);

    private static final Comparator<OffsetDateTime> INSTANT_ORDER = (a, b) -> {
        int cmp = Long.compare(a.toEpochSecond(), b.toEpochSecond());
        return cmp != 0 ? cmp : Long.compare(a.getNano(), b.getNano());
    };

    private final LocalDateTime dateTime;
    private final ZoneOffset offset;

    private OffsetDateTime(LocalDateTime dateTime, ZoneOffset offset) {
        this.dateTime = Objects.requireNonNull(dateTime, "dateTime");
        this.offset = Objects.requireNonNull(offset, "offset");
    }

    public static Comparator<OffsetDateTime> timeLineOrder() { return INSTANT_ORDER; }

    public static OffsetDateTime now() { return now(Clock.systemDefaultZone()); }

    public static OffsetDateTime now(ZoneId zone) { return now(Clock.system(zone)); }

    public static OffsetDateTime now(Clock clock) {
        Objects.requireNonNull(clock, "clock");
        Instant inst = clock.instant();
        return ofInstant(inst, clock.getZone());
    }

    public static OffsetDateTime of(LocalDate date, LocalTime time, ZoneOffset offset) {
        return new OffsetDateTime(LocalDateTime.of(date, time), offset);
    }

    public static OffsetDateTime of(LocalDateTime dateTime, ZoneOffset offset) {
        return new OffsetDateTime(dateTime, offset);
    }

    public static OffsetDateTime of(int year, int month, int dayOfMonth, int hour, int minute, int second, int nanoOfSecond, ZoneOffset offset) {
        return new OffsetDateTime(LocalDateTime.of(year, month, dayOfMonth, hour, minute, second, nanoOfSecond), offset);
    }

    public static OffsetDateTime ofInstant(Instant instant, ZoneId zone) {
        Objects.requireNonNull(instant, "instant");
        Objects.requireNonNull(zone, "zone");
        ZoneOffset off = zone.getRules().getOffset(instant);
        return new OffsetDateTime(LocalDateTime.ofEpochSecond(instant.getEpochSecond(), instant.getNano(), off), off);
    }

    public static OffsetDateTime from(TemporalAccessor temporal) {
        if (temporal instanceof OffsetDateTime odt) return odt;
        ZoneOffset off = ZoneOffset.from(temporal);
        LocalDate d = temporal.query(TemporalQueries.localDate());
        LocalTime t = temporal.query(TemporalQueries.localTime());
        if (d != null && t != null) return of(d, t, off);
        return ofInstant(Instant.from(temporal), off);
    }

    public static OffsetDateTime parse(CharSequence text) {
        return parse(text, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

    public static OffsetDateTime parse(CharSequence text, DateTimeFormatter formatter) {
        Objects.requireNonNull(formatter, "formatter");
        return formatter.parse(text, OffsetDateTime::from);
    }

    private OffsetDateTime replace(LocalDateTime dt, ZoneOffset off) {
        return (dt == dateTime && off.equals(offset)) ? this : new OffsetDateTime(dt, off);
    }

    public ZoneOffset getOffset() { return offset; }

    public OffsetDateTime withOffsetSameLocal(ZoneOffset offset) { return replace(dateTime, offset); }

    public OffsetDateTime withOffsetSameInstant(ZoneOffset offset) {
        if (offset.equals(this.offset)) return this;
        int diff = offset.getTotalSeconds() - this.offset.getTotalSeconds();
        return new OffsetDateTime(dateTime.plusSeconds(diff), offset);
    }

    public LocalDateTime toLocalDateTime() { return dateTime; }
    public LocalDate toLocalDate() { return dateTime.toLocalDate(); }
    public LocalTime toLocalTime() { return dateTime.toLocalTime(); }
    public OffsetTime toOffsetTime() { return OffsetTime.of(dateTime.toLocalTime(), offset); }
    public ZonedDateTime toZonedDateTime() { return ZonedDateTime.of(dateTime, offset); }
    public Instant toInstant() { return dateTime.toInstant(offset); }
    public long toEpochSecond() { return dateTime.toEpochSecond(offset); }

    public int getYear() { return dateTime.getYear(); }
    public int getMonthValue() { return dateTime.getMonthValue(); }
    public Month getMonth() { return dateTime.getMonth(); }
    public int getDayOfMonth() { return dateTime.getDayOfMonth(); }
    public int getDayOfYear() { return dateTime.getDayOfYear(); }
    public DayOfWeek getDayOfWeek() { return dateTime.getDayOfWeek(); }
    public int getHour() { return dateTime.getHour(); }
    public int getMinute() { return dateTime.getMinute(); }
    public int getSecond() { return dateTime.getSecond(); }
    public int getNano() { return dateTime.getNano(); }

    public ZonedDateTime atZoneSameInstant(ZoneId zone) { return ZonedDateTime.ofInstant(dateTime, offset, zone); }
    public ZonedDateTime atZoneSimilarLocal(ZoneId zone) { return ZonedDateTime.ofLocal(dateTime, zone, offset); }

    @Override
    public boolean isSupported(TemporalField field) {
        return field instanceof ChronoField || (field != null && field.isSupportedBy(this));
    }

    @Override
    public boolean isSupported(TemporalUnit unit) {
        if (unit instanceof ChronoUnit cu) return cu != ChronoUnit.FOREVER;
        return unit != null && unit.isSupportedBy(this);
    }

    @Override
    public ValueRange range(TemporalField field) {
        if (field instanceof ChronoField cf) {
            if (cf == ChronoField.INSTANT_SECONDS || cf == ChronoField.OFFSET_SECONDS) return cf.range();
            return dateTime.range(cf);
        }
        return field.rangeRefinedBy(this);
    }

    @Override
    public int get(TemporalField field) {
        if (field instanceof ChronoField cf) {
            if (cf == ChronoField.INSTANT_SECONDS) throw new java.time.temporal.UnsupportedTemporalTypeException("Invalid field 'InstantSeconds' for get() method, use getLong() instead");
            if (cf == ChronoField.OFFSET_SECONDS) return offset.getTotalSeconds();
            return dateTime.get(cf);
        }
        return Temporal.super.get(field);
    }

    @Override
    public long getLong(TemporalField field) {
        if (field instanceof ChronoField cf) {
            if (cf == ChronoField.INSTANT_SECONDS) return toEpochSecond();
            if (cf == ChronoField.OFFSET_SECONDS) return offset.getTotalSeconds();
            return dateTime.getLong(cf);
        }
        return field.getFrom(this);
    }

    @Override
    public OffsetDateTime with(TemporalAdjuster adjuster) {
        if (adjuster instanceof LocalDate || adjuster instanceof LocalTime || adjuster instanceof LocalDateTime) {
            return replace(dateTime.with(adjuster), offset);
        }
        if (adjuster instanceof Instant i) return ofInstant(i, offset);
        if (adjuster instanceof ZoneOffset o) return replace(dateTime, o);
        if (adjuster instanceof OffsetDateTime odt) return odt;
        return (OffsetDateTime) adjuster.adjustInto(this);
    }

    @Override
    public OffsetDateTime with(TemporalField field, long newValue) {
        if (field instanceof ChronoField cf) {
            return switch (cf) {
                case INSTANT_SECONDS -> ofInstant(Instant.ofEpochSecond(newValue, getNano()), offset);
                case OFFSET_SECONDS -> replace(dateTime, ZoneOffset.ofTotalSeconds(cf.checkValidIntValue(newValue)));
                default -> replace(dateTime.with(cf, newValue), offset);
            };
        }
        return field.adjustInto(this, newValue);
    }

    public OffsetDateTime withYear(int y) { return replace(dateTime.withYear(y), offset); }
    public OffsetDateTime withMonth(int m) { return replace(dateTime.withMonth(m), offset); }
    public OffsetDateTime withDayOfMonth(int d) { return replace(dateTime.withDayOfMonth(d), offset); }
    public OffsetDateTime withDayOfYear(int d) { return replace(dateTime.withDayOfYear(d), offset); }
    public OffsetDateTime withHour(int h) { return replace(dateTime.withHour(h), offset); }
    public OffsetDateTime withMinute(int m) { return replace(dateTime.withMinute(m), offset); }
    public OffsetDateTime withSecond(int s) { return replace(dateTime.withSecond(s), offset); }
    public OffsetDateTime withNano(int n) { return replace(dateTime.withNano(n), offset); }
    public OffsetDateTime truncatedTo(TemporalUnit u) { return replace(dateTime.truncatedTo(u), offset); }

    @Override public OffsetDateTime plus(TemporalAmount a) { return (OffsetDateTime) a.addTo(this); }
    @Override public OffsetDateTime plus(long a, TemporalUnit u) { return u instanceof ChronoUnit ? replace(dateTime.plus(a, u), offset) : u.addTo(this, a); }
    public OffsetDateTime plusYears(long y) { return replace(dateTime.plusYears(y), offset); }
    public OffsetDateTime plusMonths(long m) { return replace(dateTime.plusMonths(m), offset); }
    public OffsetDateTime plusWeeks(long w) { return replace(dateTime.plusWeeks(w), offset); }
    public OffsetDateTime plusDays(long d) { return replace(dateTime.plusDays(d), offset); }
    public OffsetDateTime plusHours(long h) { return replace(dateTime.plusHours(h), offset); }
    public OffsetDateTime plusMinutes(long m) { return replace(dateTime.plusMinutes(m), offset); }
    public OffsetDateTime plusSeconds(long s) { return replace(dateTime.plusSeconds(s), offset); }
    public OffsetDateTime plusNanos(long n) { return replace(dateTime.plusNanos(n), offset); }

    @Override public OffsetDateTime minus(TemporalAmount a) { return (OffsetDateTime) a.subtractFrom(this); }
    @Override public OffsetDateTime minus(long a, TemporalUnit u) { return a == Long.MIN_VALUE ? plus(Long.MAX_VALUE, u).plus(1L, u) : plus(-a, u); }
    public OffsetDateTime minusYears(long y) { return replace(dateTime.minusYears(y), offset); }
    public OffsetDateTime minusMonths(long m) { return replace(dateTime.minusMonths(m), offset); }
    public OffsetDateTime minusWeeks(long w) { return replace(dateTime.minusWeeks(w), offset); }
    public OffsetDateTime minusDays(long d) { return replace(dateTime.minusDays(d), offset); }
    public OffsetDateTime minusHours(long h) { return replace(dateTime.minusHours(h), offset); }
    public OffsetDateTime minusMinutes(long m) { return replace(dateTime.minusMinutes(m), offset); }
    public OffsetDateTime minusSeconds(long s) { return replace(dateTime.minusSeconds(s), offset); }
    public OffsetDateTime minusNanos(long n) { return replace(dateTime.minusNanos(n), offset); }

    @Override
    @SuppressWarnings("unchecked")
    public <R> R query(TemporalQuery<R> query) {
        if (query == TemporalQueries.offset() || query == TemporalQueries.zone()) return (R) offset;
        if (query == TemporalQueries.zoneId()) return null;
        if (query == TemporalQueries.localDate()) return (R) toLocalDate();
        if (query == TemporalQueries.localTime()) return (R) toLocalTime();
        if (query == TemporalQueries.chronology()) return (R) IsoChronology.INSTANCE;
        if (query == TemporalQueries.precision()) return (R) ChronoUnit.NANOS;
        return query.queryFrom(this);
    }

    @Override
    public Temporal adjustInto(Temporal temporal) {
        return temporal.with(ChronoField.EPOCH_DAY, toLocalDate().toEpochDay())
                .with(ChronoField.NANO_OF_DAY, toLocalTime().toNanoOfDay())
                .with(ChronoField.OFFSET_SECONDS, offset.getTotalSeconds());
    }

    @Override
    public long until(Temporal endExclusive, TemporalUnit unit) {
        OffsetDateTime end = from(endExclusive);
        if (unit instanceof ChronoUnit) {
            return dateTime.until(end.withOffsetSameInstant(offset).dateTime, unit);
        }
        return unit.between(this, end);
    }

    public String format(DateTimeFormatter formatter) {
        Objects.requireNonNull(formatter, "formatter");
        return formatter.format(this);
    }

    @Override
    public int compareTo(OffsetDateTime other) {
        int cmp = INSTANT_ORDER.compare(this, other);
        return cmp != 0 ? cmp : dateTime.compareTo(other.dateTime);
    }

    public boolean isAfter(OffsetDateTime other) { return INSTANT_ORDER.compare(this, other) > 0; }
    public boolean isBefore(OffsetDateTime other) { return INSTANT_ORDER.compare(this, other) < 0; }
    public boolean isEqual(OffsetDateTime other) { return INSTANT_ORDER.compare(this, other) == 0; }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof OffsetDateTime o && dateTime.equals(o.dateTime) && offset.equals(o.offset);
    }

    @Override
    public int hashCode() { return dateTime.hashCode() ^ offset.hashCode(); }

    @Override
    public String toString() { return dateTime.toString().concat(offset.toString()); }
}
