package java.time;

import java.io.Serializable;
import java.util.Objects;

/** The model of java.time.Clock: system, fixed, offset, and tick clocks. */
public abstract class Clock {
    protected Clock() {}

    public static Clock systemUTC() {
        return new SystemClock(ZoneOffset.UTC);
    }

    public static Clock systemDefaultZone() {
        return new SystemClock(ZoneId.systemDefault());
    }

    public static Clock system(ZoneId zone) {
        Objects.requireNonNull(zone, "zone");
        return new SystemClock(zone);
    }

    public static Clock tickMillis(ZoneId zone) {
        return new TickClock(system(zone), 1_000_000L);
    }

    public static Clock tickSeconds(ZoneId zone) {
        return new TickClock(system(zone), 1_000_000_000L);
    }

    public static Clock tickMinutes(ZoneId zone) {
        return new TickClock(system(zone), 60_000_000_000L);
    }

    public static Clock tick(Clock baseClock, Duration tickDuration) {
        Objects.requireNonNull(baseClock, "baseClock");
        Objects.requireNonNull(tickDuration, "tickDuration");
        if (tickDuration.isNegative()) throw new IllegalArgumentException("Tick duration must not be negative");
        long tickNanos = tickDuration.toNanos();
        if (tickNanos % 1_000_000L != 0L && 1_000_000_000L % tickNanos != 0L) {
            throw new IllegalArgumentException("Invalid tick duration");
        }
        if (tickNanos <= 1L) return baseClock;
        return new TickClock(baseClock, tickNanos);
    }

    public static Clock fixed(Instant fixedInstant, ZoneId zone) {
        Objects.requireNonNull(fixedInstant, "fixedInstant");
        Objects.requireNonNull(zone, "zone");
        return new FixedClock(fixedInstant, zone);
    }

    public static Clock offset(Clock baseClock, Duration offsetDuration) {
        Objects.requireNonNull(baseClock, "baseClock");
        Objects.requireNonNull(offsetDuration, "offsetDuration");
        if (offsetDuration.isZero()) return baseClock;
        return new OffsetClock(baseClock, offsetDuration);
    }

    public abstract ZoneId getZone();

    public abstract Clock withZone(ZoneId zone);

    public long millis() {
        return instant().toEpochMilli();
    }

    public abstract Instant instant();

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    private static final class SystemClock extends Clock implements Serializable {
        private final ZoneId zone;

        SystemClock(ZoneId zone) { this.zone = zone; }

        @Override public ZoneId getZone() { return zone; }

        @Override public Clock withZone(ZoneId zone) {
            return zone.equals(this.zone) ? this : new SystemClock(zone);
        }

        @Override public long millis() { return System.currentTimeMillis(); }

        @Override public Instant instant() { return Instant.ofEpochMilli(millis()); }

        @Override public boolean equals(Object obj) {
            return obj instanceof SystemClock c && zone.equals(c.zone);
        }

        @Override public int hashCode() { return zone.hashCode() + 1; }

        @Override public String toString() { return "SystemClock[".concat(zone.toString()).concat("]"); }
    }

    private static final class FixedClock extends Clock implements Serializable {
        private final Instant instant;
        private final ZoneId zone;

        FixedClock(Instant instant, ZoneId zone) {
            this.instant = instant;
            this.zone = zone;
        }

        @Override public ZoneId getZone() { return zone; }

        @Override public Clock withZone(ZoneId zone) {
            return zone.equals(this.zone) ? this : new FixedClock(instant, zone);
        }

        @Override public long millis() { return instant.toEpochMilli(); }

        @Override public Instant instant() { return instant; }

        @Override public boolean equals(Object obj) {
            return obj instanceof FixedClock c && instant.equals(c.instant) && zone.equals(c.zone);
        }

        @Override public int hashCode() { return instant.hashCode() ^ zone.hashCode(); }

        @Override public String toString() { return "FixedClock[" + instant + "," + zone + "]"; }
    }

    private static final class OffsetClock extends Clock implements Serializable {
        private final Clock base;
        private final Duration offset;

        OffsetClock(Clock base, Duration offset) {
            this.base = base;
            this.offset = offset;
        }

        @Override public ZoneId getZone() { return base.getZone(); }

        @Override public Clock withZone(ZoneId zone) {
            return zone.equals(base.getZone()) ? this : new OffsetClock(base.withZone(zone), offset);
        }

        @Override public Instant instant() { return base.instant().plus(offset); }

        @Override public boolean equals(Object obj) {
            return obj instanceof OffsetClock c && base.equals(c.base) && offset.equals(c.offset);
        }

        @Override public int hashCode() { return base.hashCode() ^ offset.hashCode(); }

        @Override public String toString() { return "OffsetClock[" + base + "," + offset + "]"; }
    }

    private static final class TickClock extends Clock implements Serializable {
        private final Clock base;
        private final long tickNanos;

        TickClock(Clock base, long tickNanos) {
            this.base = base;
            this.tickNanos = tickNanos;
        }

        @Override public ZoneId getZone() { return base.getZone(); }

        @Override public Clock withZone(ZoneId zone) {
            return zone.equals(base.getZone()) ? this : new TickClock(base.withZone(zone), tickNanos);
        }

        @Override public Instant instant() {
            if (tickNanos % 1_000_000L == 0L) {
                long ms = base.millis();
                return Instant.ofEpochMilli(ms - Math.floorMod(ms, tickNanos / 1_000_000L));
            }
            Instant inst = base.instant();
            long adjust = Math.floorMod(inst.getNano(), tickNanos);
            return inst.minusNanos(adjust);
        }

        @Override public boolean equals(Object obj) {
            return obj instanceof TickClock c && base.equals(c.base) && tickNanos == c.tickNanos;
        }

        @Override public int hashCode() { return base.hashCode() ^ Long.hashCode(tickNanos); }

        @Override public String toString() { return "TickClock[" + base + "," + Duration.ofNanos(tickNanos) + "]"; }
    }
}
