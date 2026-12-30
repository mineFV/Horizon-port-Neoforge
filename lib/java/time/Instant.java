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

/** The model of java.time.Instant: instantaneous point on the UTC time-line. */
public final class Instant implements Temporal, TemporalAdjuster, Comparable<Instant>, Serializable {
    private static final long MIN_SECOND = -31557014167219200L;
    private static final long MAX_SECOND = 31556889864403199L;

    public static final Instant EPOCH = new Instant(0L, 0);
    public static final Instant MIN = new Instant(MIN_SECOND, 0);
    public static final Instant MAX = new Instant(MAX_SECOND, 999_999_999);

    private final long seconds;
    private final int nanos;

    private Instant(long epochSecond, int nanos) {
        this.seconds = epochSecond;
        this.nanos = nanos;
    }

    private static Instant create(long seconds, int nanoOfSecond) {
        if ((seconds | nanoOfSecond) == 0L) return EPOCH;
        if (seconds < MIN_SECOND || seconds > MAX_SECOND) {
            throw new DateTimeException("Instant exceeds minimum or maximum instant");
        }
        return new Instant(seconds, nanoOfSecond);
    }

    public static Instant now() {
        return Clock.systemUTC().instant();
    }

    public static Instant now(Clock clock) {
        Objects.requireNonNull(clock, "clock");
        return clock.instant();
    }

    public static Instant ofEpochSecond(long epochSecond) {
        return create(epochSecond, 0);
    }

    public static Instant ofEpochSecond(long epochSecond, long nanoAdjustment) {
        long secs = Math.addExact(epochSecond, Math.floorDiv(nanoAdjustment, 1_000_000_000L));
        int nos = (int) Math.floorMod(nanoAdjustment, 1_000_000_000L);
        return create(secs, nos);
    }

    public static Instant ofEpochMilli(long epochMilli) {
        long secs = Math.floorDiv(epochMilli, 1000L);
        int mos = (int) Math.floorMod(epochMilli, 1000L);
        return create(secs, mos * 1_000_000);
    }

    public static Instant from(TemporalAccessor temporal) {
        if (temporal instanceof Instant i) return i;
        Objects.requireNonNull(temporal, "temporal");
        try {
            return ofEpochSecond(temporal.getLong(ChronoField.INSTANT_SECONDS), temporal.get(ChronoField.NANO_OF_SECOND));
        } catch (DateTimeException ex) {
            throw new DateTimeException("Unable to obtain Instant from TemporalAccessor: " + temporal, ex);
        }
    }

    public static Instant parse(CharSequence text) {
        return DateTimeFormatter.ISO_INSTANT.parse(text, Instant::from);
    }

    public long getEpochSecond() { return seconds; }

    public int getNano() { return nanos; }

    @Override
    public boolean isSupported(TemporalField field) {
        if (field instanceof ChronoField cf) {
            return cf == ChronoField.INSTANT_SECONDS || cf == ChronoField.NANO_OF_SECOND
                    || cf == ChronoField.MICRO_OF_SECOND || cf == ChronoField.MILLI_OF_SECOND;
        }
        return field != null && field.isSupportedBy(this);
    }

    @Override
    public boolean isSupported(TemporalUnit unit) {
        if (unit instanceof ChronoUnit cu) return cu.isTimeBased() || cu == ChronoUnit.DAYS;
        return unit != null && unit.isSupportedBy(this);
    }

    @Override
    public ValueRange range(TemporalField field) {
        return Temporal.super.range(field);
    }

    @Override
    public int get(TemporalField field) {
        if (field instanceof ChronoField cf) {
            return switch (cf) {
                case NANO_OF_SECOND -> nanos;
                case MICRO_OF_SECOND -> nanos / 1000;
                case MILLI_OF_SECOND -> nanos / 1_000_000;
                default -> throw new UnsupportedTemporalTypeException("Unsupported field: ".concat(field.toString()));
            };
        }
        return range(field).checkValidIntValue(field.getFrom(this), field);
    }

    @Override
    public long getLong(TemporalField field) {
        if (field instanceof ChronoField cf) {
            return switch (cf) {
                case NANO_OF_SECOND -> nanos;
                case MICRO_OF_SECOND -> nanos / 1000;
                case MILLI_OF_SECOND -> nanos / 1_000_000;
                case INSTANT_SECONDS -> seconds;
                default -> throw new UnsupportedTemporalTypeException("Unsupported field: ".concat(field.toString()));
            };
        }
        return field.getFrom(this);
    }

    @Override
    public Instant with(TemporalAdjuster adjuster) {
        return (Instant) adjuster.adjustInto(this);
    }

    @Override
    public Instant with(TemporalField field, long newValue) {
        if (field instanceof ChronoField cf) {
            cf.checkValidValue(newValue);
            return switch (cf) {
                case MILLI_OF_SECOND -> create(seconds, (int) newValue * 1_000_000);
                case MICRO_OF_SECOND -> create(seconds, (int) newValue * 1000);
                case NANO_OF_SECOND -> create(seconds, (int) newValue);
                case INSTANT_SECONDS -> create(newValue, nanos);
                default -> throw new UnsupportedTemporalTypeException("Unsupported field: ".concat(field.toString()));
            };
        }
        return field.adjustInto(this, newValue);
    }

    public Instant truncatedTo(TemporalUnit unit) {
        if (unit == ChronoUnit.NANOS) return this;
        Duration dur = unit.getDuration();
        if (dur.getSeconds() > 86400L) throw new UnsupportedTemporalTypeException("Unit is too large to be used for truncation");
        long durNanos = dur.toNanos();
        if ((86400L * 1_000_000_000L) % durNanos != 0L) {
            throw new UnsupportedTemporalTypeException("Unit must divide into a standard day without remainder");
        }
        long nod = (seconds % 86400L) * 1_000_000_000L + nanos;
        long result = Math.floorDiv(nod, durNanos) * durNanos;
        return plusNanos(result - nod);
    }

    @Override
    public Instant plus(TemporalAmount amountToAdd) {
        return (Instant) amountToAdd.addTo(this);
    }

    @Override
    public Instant plus(long amountToAdd, TemporalUnit unit) {
        if (unit instanceof ChronoUnit cu) {
            return switch (cu) {
                case NANOS -> plusNanos(amountToAdd);
                case MICROS -> plus(amountToAdd / 1_000_000L, (amountToAdd % 1_000_000L) * 1000L);
                case MILLIS -> plusMillis(amountToAdd);
                case SECONDS -> plusSeconds(amountToAdd);
                case MINUTES -> plusSeconds(Math.multiplyExact(amountToAdd, 60L));
                case HOURS -> plusSeconds(Math.multiplyExact(amountToAdd, 3600L));
                case HALF_DAYS -> plusSeconds(Math.multiplyExact(amountToAdd, 43200L));
                case DAYS -> plusSeconds(Math.multiplyExact(amountToAdd, 86400L));
                default -> throw new UnsupportedTemporalTypeException("Unsupported unit: ".concat(unit.toString()));
            };
        }
        return unit.addTo(this, amountToAdd);
    }

    public Instant plusSeconds(long secondsToAdd) { return plus(secondsToAdd, 0L); }

    public Instant plusMillis(long millisToAdd) { return plus(millisToAdd / 1000L, (millisToAdd % 1000L) * 1_000_000L); }

    public Instant plusNanos(long nanosToAdd) { return plus(0L, nanosToAdd); }

    private Instant plus(long secondsToAdd, long nanosToAdd) {
        if ((secondsToAdd | nanosToAdd) == 0L) return this;
        long s = Math.addExact(seconds, secondsToAdd);
        s = Math.addExact(s, nanosToAdd / 1_000_000_000L);
        return ofEpochSecond(s, nanos + (nanosToAdd % 1_000_000_000L));
    }

    @Override
    public Instant minus(TemporalAmount amountToSubtract) {
        return (Instant) amountToSubtract.subtractFrom(this);
    }

    @Override
    public Instant minus(long amountToSubtract, TemporalUnit unit) {
        return amountToSubtract == Long.MIN_VALUE
                ? plus(Long.MAX_VALUE, unit).plus(1L, unit)
                : plus(-amountToSubtract, unit);
    }

    public Instant minusSeconds(long s) { return s == Long.MIN_VALUE ? plusSeconds(Long.MAX_VALUE).plusSeconds(1) : plusSeconds(-s); }

    public Instant minusMillis(long m) { return m == Long.MIN_VALUE ? plusMillis(Long.MAX_VALUE).plusMillis(1) : plusMillis(-m); }

    public Instant minusNanos(long n) { return n == Long.MIN_VALUE ? plusNanos(Long.MAX_VALUE).plusNanos(1) : plusNanos(-n); }

    @Override
    @SuppressWarnings("unchecked")
    public <R> R query(TemporalQuery<R> query) {
        if (query == TemporalQueries.precision()) return (R) ChronoUnit.NANOS;
        if (query == TemporalQueries.chronology() || query == TemporalQueries.zoneId()
                || query == TemporalQueries.zone() || query == TemporalQueries.offset()
                || query == TemporalQueries.localDate() || query == TemporalQueries.localTime()) {
            return null;
        }
        return query.queryFrom(this);
    }

    @Override
    public Temporal adjustInto(Temporal temporal) {
        return temporal.with(ChronoField.INSTANT_SECONDS, seconds).with(ChronoField.NANO_OF_SECOND, nanos);
    }

    @Override
    public long until(Temporal endExclusive, TemporalUnit unit) {
        Instant end = from(endExclusive);
        if (unit instanceof ChronoUnit cu) {
            return switch (cu) {
                case NANOS -> nanosUntil(end);
                case MICROS -> nanosUntil(end) / 1000L;
                case MILLIS -> Math.subtractExact(end.toEpochMilli(), toEpochMilli());
                case SECONDS -> secondsUntil(end);
                case MINUTES -> secondsUntil(end) / 60L;
                case HOURS -> secondsUntil(end) / 3600L;
                case HALF_DAYS -> secondsUntil(end) / 43200L;
                case DAYS -> secondsUntil(end) / 86400L;
                default -> throw new UnsupportedTemporalTypeException("Unsupported unit: ".concat(unit.toString()));
            };
        }
        return unit.between(this, end);
    }

    private long nanosUntil(Instant end) {
        long secsDiff = Math.subtractExact(end.seconds, seconds);
        long totalNanos = Math.multiplyExact(secsDiff, 1_000_000_000L);
        return Math.addExact(totalNanos, end.nanos - nanos);
    }

    private long secondsUntil(Instant end) {
        long secsDiff = Math.subtractExact(end.seconds, seconds);
        long nanosDiff = end.nanos - nanos;
        if (secsDiff > 0L && nanosDiff < 0L) secsDiff--;
        else if (secsDiff < 0L && nanosDiff > 0L) secsDiff++;
        return secsDiff;
    }

    public OffsetDateTime atOffset(ZoneOffset offset) {
        return OffsetDateTime.ofInstant(this, offset);
    }

    public ZonedDateTime atZone(ZoneId zone) {
        return ZonedDateTime.ofInstant(this, zone);
    }

    public long toEpochMilli() {
        if (seconds < 0L && nanos > 0) {
            long millis = Math.multiplyExact(seconds + 1L, 1000L);
            return Math.addExact(millis, (nanos / 1_000_000) - 1000);
        }
        return Math.addExact(Math.multiplyExact(seconds, 1000L), nanos / 1_000_000);
    }

    @Override
    public int compareTo(Instant other) {
        int cmp = Long.compare(seconds, other.seconds);
        return cmp != 0 ? cmp : nanos - other.nanos;
    }

    public boolean isAfter(Instant other) { return compareTo(other) > 0; }

    public boolean isBefore(Instant other) { return compareTo(other) < 0; }

    @Override
    public boolean equals(Object other) {
        return other instanceof Instant i && seconds == i.seconds && nanos == i.nanos;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(seconds) + 51 * nanos;
    }

    @Override
    public String toString() {
        return DateTimeFormatter.ISO_INSTANT.format(this);
    }
}
