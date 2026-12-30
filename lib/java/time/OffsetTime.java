package java.time;

import java.io.Serializable;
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

/** The model of java.time.OffsetTime. */
public final class OffsetTime implements Temporal, TemporalAdjuster, Comparable<OffsetTime>, Serializable {
    public static final OffsetTime MIN = LocalTime.MIN.atOffset(ZoneOffset.MAX);
    public static final OffsetTime MAX = LocalTime.MAX.atOffset(ZoneOffset.MIN);

    private final LocalTime time;
    private final ZoneOffset offset;

    private OffsetTime(LocalTime time, ZoneOffset offset) {
        this.time = Objects.requireNonNull(time, "time");
        this.offset = Objects.requireNonNull(offset, "offset");
    }

    public static OffsetTime now() { return now(Clock.systemDefaultZone()); }

    public static OffsetTime now(ZoneId zone) { return now(Clock.system(zone)); }

    public static OffsetTime now(Clock clock) {
        Objects.requireNonNull(clock, "clock");
        Instant inst = clock.instant();
        return ofInstant(inst, clock.getZone());
    }

    public static OffsetTime of(LocalTime time, ZoneOffset offset) {
        return new OffsetTime(time, offset);
    }

    public static OffsetTime of(int hour, int minute, int second, int nanoOfSecond, ZoneOffset offset) {
        return new OffsetTime(LocalTime.of(hour, minute, second, nanoOfSecond), offset);
    }

    public static OffsetTime ofInstant(Instant instant, ZoneId zone) {
        Objects.requireNonNull(instant, "instant");
        Objects.requireNonNull(zone, "zone");
        ZoneOffset off = zone.getRules().getOffset(instant);
        long localSec = instant.getEpochSecond() + off.getTotalSeconds();
        int sod = (int) Math.floorMod(localSec, 86400L);
        return new OffsetTime(LocalTime.ofNanoOfDay(sod * 1_000_000_000L + instant.getNano()), off);
    }

    public static OffsetTime from(TemporalAccessor temporal) {
        if (temporal instanceof OffsetTime ot) return ot;
        return new OffsetTime(LocalTime.from(temporal), ZoneOffset.from(temporal));
    }

    public static OffsetTime parse(CharSequence text) {
        return parse(text, DateTimeFormatter.ISO_OFFSET_TIME);
    }

    public static OffsetTime parse(CharSequence text, DateTimeFormatter formatter) {
        Objects.requireNonNull(formatter, "formatter");
        return formatter.parse(text, OffsetTime::from);
    }

    private OffsetTime replace(LocalTime t, ZoneOffset o) {
        return (t == time && o.equals(offset)) ? this : new OffsetTime(t, o);
    }

    public ZoneOffset getOffset() { return offset; }

    public OffsetTime withOffsetSameLocal(ZoneOffset offset) {
        return offset != null && offset.equals(this.offset) ? this : new OffsetTime(time, offset);
    }

    public OffsetTime withOffsetSameInstant(ZoneOffset offset) {
        if (offset.equals(this.offset)) return this;
        int diff = offset.getTotalSeconds() - this.offset.getTotalSeconds();
        return new OffsetTime(time.plusSeconds(diff), offset);
    }

    public LocalTime toLocalTime() { return time; }
    public int getHour() { return time.getHour(); }
    public int getMinute() { return time.getMinute(); }
    public int getSecond() { return time.getSecond(); }
    public int getNano() { return time.getNano(); }

    @Override
    public boolean isSupported(TemporalField field) {
        if (field instanceof ChronoField cf) return cf.isTimeBased() || cf == ChronoField.OFFSET_SECONDS;
        return field != null && field.isSupportedBy(this);
    }

    @Override
    public boolean isSupported(TemporalUnit unit) {
        if (unit instanceof ChronoUnit cu) return cu.isTimeBased();
        return unit != null && unit.isSupportedBy(this);
    }

    @Override
    public ValueRange range(TemporalField field) {
        if (field instanceof ChronoField cf) {
            return cf == ChronoField.OFFSET_SECONDS ? cf.range() : time.range(cf);
        }
        return field.rangeRefinedBy(this);
    }

    @Override
    public long getLong(TemporalField field) {
        if (field instanceof ChronoField cf) {
            return cf == ChronoField.OFFSET_SECONDS ? offset.getTotalSeconds() : time.getLong(cf);
        }
        return field.getFrom(this);
    }

    @Override
    public OffsetTime with(TemporalAdjuster adjuster) {
        if (adjuster instanceof LocalTime t) return replace(t, offset);
        if (adjuster instanceof ZoneOffset o) return replace(time, o);
        if (adjuster instanceof OffsetTime ot) return ot;
        return (OffsetTime) adjuster.adjustInto(this);
    }

    @Override
    public OffsetTime with(TemporalField field, long newValue) {
        if (field instanceof ChronoField cf) {
            if (cf == ChronoField.OFFSET_SECONDS) return replace(time, ZoneOffset.ofTotalSeconds(cf.checkValidIntValue(newValue)));
            return replace(time.with(cf, newValue), offset);
        }
        return field.adjustInto(this, newValue);
    }

    public OffsetTime withHour(int h) { return replace(time.withHour(h), offset); }
    public OffsetTime withMinute(int m) { return replace(time.withMinute(m), offset); }
    public OffsetTime withSecond(int s) { return replace(time.withSecond(s), offset); }
    public OffsetTime withNano(int n) { return replace(time.withNano(n), offset); }
    public OffsetTime truncatedTo(TemporalUnit unit) { return replace(time.truncatedTo(unit), offset); }

    @Override public OffsetTime plus(TemporalAmount a) { return (OffsetTime) a.addTo(this); }
    @Override public OffsetTime plus(long a, TemporalUnit u) { return u instanceof ChronoUnit ? replace(time.plus(a, u), offset) : u.addTo(this, a); }
    public OffsetTime plusHours(long h) { return replace(time.plusHours(h), offset); }
    public OffsetTime plusMinutes(long m) { return replace(time.plusMinutes(m), offset); }
    public OffsetTime plusSeconds(long s) { return replace(time.plusSeconds(s), offset); }
    public OffsetTime plusNanos(long n) { return replace(time.plusNanos(n), offset); }

    @Override public OffsetTime minus(TemporalAmount a) { return (OffsetTime) a.subtractFrom(this); }
    @Override public OffsetTime minus(long a, TemporalUnit u) { return a == Long.MIN_VALUE ? plus(Long.MAX_VALUE, u).plus(1L, u) : plus(-a, u); }
    public OffsetTime minusHours(long h) { return replace(time.minusHours(h), offset); }
    public OffsetTime minusMinutes(long m) { return replace(time.minusMinutes(m), offset); }
    public OffsetTime minusSeconds(long s) { return replace(time.minusSeconds(s), offset); }
    public OffsetTime minusNanos(long n) { return replace(time.minusNanos(n), offset); }

    @Override
    @SuppressWarnings("unchecked")
    public <R> R query(TemporalQuery<R> query) {
        if (query == TemporalQueries.offset() || query == TemporalQueries.zone()) return (R) offset;
        if (query == TemporalQueries.zoneId() || query == TemporalQueries.chronology() || query == TemporalQueries.localDate()) return null;
        if (query == TemporalQueries.localTime()) return (R) time;
        if (query == TemporalQueries.precision()) return (R) ChronoUnit.NANOS;
        return query.queryFrom(this);
    }

    @Override
    public Temporal adjustInto(Temporal temporal) {
        return temporal.with(ChronoField.NANO_OF_DAY, time.toNanoOfDay())
                .with(ChronoField.OFFSET_SECONDS, offset.getTotalSeconds());
    }

    private long toEpochNano() {
        return time.toNanoOfDay() - offset.getTotalSeconds() * 1_000_000_000L;
    }

    public long toEpochSecond(LocalDate date) {
        Objects.requireNonNull(date, "date");
        return date.toEpochDay() * 86400L + time.toSecondOfDay() - offset.getTotalSeconds();
    }

    @Override
    public long until(Temporal endExclusive, TemporalUnit unit) {
        OffsetTime end = from(endExclusive);
        if (unit instanceof ChronoUnit cu) {
            long nanos = end.toEpochNano() - toEpochNano();
            return switch (cu) {
                case NANOS -> nanos;
                case MICROS -> nanos / 1000L;
                case MILLIS -> nanos / 1_000_000L;
                case SECONDS -> nanos / 1_000_000_000L;
                case MINUTES -> nanos / 60_000_000_000L;
                case HOURS -> nanos / 3_600_000_000_000L;
                case HALF_DAYS -> nanos / (12L * 3_600_000_000_000L);
                default -> throw new UnsupportedTemporalTypeException("Unsupported unit: ".concat(cu.toString()));
            };
        }
        return unit.between(this, end);
    }

    public String format(DateTimeFormatter formatter) {
        Objects.requireNonNull(formatter, "formatter");
        return formatter.format(this);
    }

    public OffsetDateTime atDate(LocalDate date) { return OffsetDateTime.of(date, time, offset); }

    @Override
    public int compareTo(OffsetTime other) {
        if (offset.equals(other.offset)) return time.compareTo(other.time);
        int cmp = Long.compare(toEpochNano(), other.toEpochNano());
        return cmp != 0 ? cmp : time.compareTo(other.time);
    }

    public boolean isAfter(OffsetTime other) { return toEpochNano() > other.toEpochNano(); }
    public boolean isBefore(OffsetTime other) { return toEpochNano() < other.toEpochNano(); }
    public boolean isEqual(OffsetTime other) { return toEpochNano() == other.toEpochNano(); }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof OffsetTime o && time.equals(o.time) && offset.equals(o.offset);
    }

    @Override
    public int hashCode() { return time.hashCode() ^ offset.hashCode(); }

    @Override
    public String toString() { return time.toString().concat(offset.toString()); }
}
