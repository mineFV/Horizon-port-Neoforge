package java.util.concurrent;

/** The model of java.util.concurrent.TimeUnit: conversions saturate at Long's bounds, as the JDK's. */
public enum TimeUnit {
    NANOSECONDS(1L),
    MICROSECONDS(1000L),
    MILLISECONDS(1000L * 1000L),
    SECONDS(1000L * 1000L * 1000L),
    MINUTES(1000L * 1000L * 1000L * 60L),
    HOURS(1000L * 1000L * 1000L * 60L * 60L),
    DAYS(1000L * 1000L * 1000L * 60L * 60L * 24L);

    private final long scale;

    TimeUnit(long scale) {
        this.scale = scale;
    }

    /** d of this unit in a unit of the given scale, saturated. */
    private long to(long d, long other) {
        if (scale == other) return d;
        if (scale < other) return d / (other / scale);
        long ratio = scale / other;
        long max = Long.MAX_VALUE / ratio;
        if (d > max) return Long.MAX_VALUE;
        if (d < -max) return Long.MIN_VALUE;
        return d * ratio;
    }

    public long convert(long sourceDuration, TimeUnit sourceUnit) {
        return sourceUnit.to(sourceDuration, scale);
    }

    public long convert(java.time.Duration duration) {
        long secs = duration.getSeconds();
        int nano = duration.getNano();
        if (secs < 0L && nano > 0) {
            secs++;
            nano -= 1_000_000_000;
        }
        if (this == SECONDS) return secs;
        if (scale > SECONDS.scale) return SECONDS.to(secs, scale);
        long ratio = SECONDS.scale / scale;
        long max = Long.MAX_VALUE / ratio;
        if (secs > max) return Long.MAX_VALUE;
        if (secs < -max) return Long.MIN_VALUE;
        long scaled = secs * ratio;
        long extra = nano / scale;
        long sum = scaled + extra;
        if (((scaled ^ sum) & (extra ^ sum)) < 0L) {
            return secs >= 0L ? Long.MAX_VALUE : Long.MIN_VALUE;
        }
        return sum;
    }

    public long toNanos(long duration) {
        return to(duration, NANOSECONDS.scale);
    }

    public long toMicros(long duration) {
        return to(duration, MICROSECONDS.scale);
    }

    public long toMillis(long duration) {
        return to(duration, MILLISECONDS.scale);
    }

    public long toSeconds(long duration) {
        return to(duration, SECONDS.scale);
    }

    public long toMinutes(long duration) {
        return to(duration, MINUTES.scale);
    }

    public long toHours(long duration) {
        return to(duration, HOURS.scale);
    }

    public long toDays(long duration) {
        return to(duration, DAYS.scale);
    }

    public void sleep(long timeout) throws InterruptedException {
        if (timeout > 0) Thread.sleep(toMillis(timeout));
    }

    public void timedWait(Object obj, long timeout) throws InterruptedException {
        if (timeout > 0) {
            long ms = toMillis(timeout);
            int ns = (int) (toNanos(timeout) - ms * 1_000_000L);
            if (ms == 0 && ns > 0) ms = 1;
            obj.wait(ms);
        }
    }

    public void timedJoin(Thread thread, long timeout) throws InterruptedException {
        if (timeout > 0) {
            long ms = toMillis(timeout);
            int ns = (int) (toNanos(timeout) - ms * 1_000_000L);
            if (ms == 0 && ns > 0) ms = 1;
            thread.join(ms);
        }
    }

    public java.time.temporal.ChronoUnit toChronoUnit() {
        return switch (this) {
            case NANOSECONDS -> java.time.temporal.ChronoUnit.NANOS;
            case MICROSECONDS -> java.time.temporal.ChronoUnit.MICROS;
            case MILLISECONDS -> java.time.temporal.ChronoUnit.MILLIS;
            case SECONDS -> java.time.temporal.ChronoUnit.SECONDS;
            case MINUTES -> java.time.temporal.ChronoUnit.MINUTES;
            case HOURS -> java.time.temporal.ChronoUnit.HOURS;
            case DAYS -> java.time.temporal.ChronoUnit.DAYS;
        };
    }

    public static TimeUnit of(java.time.temporal.ChronoUnit chronoUnit) {
        return switch (java.util.Objects.requireNonNull(chronoUnit, "chronoUnit")) {
            case NANOS -> NANOSECONDS;
            case MICROS -> MICROSECONDS;
            case MILLIS -> MILLISECONDS;
            case SECONDS -> SECONDS;
            case MINUTES -> MINUTES;
            case HOURS -> HOURS;
            case DAYS -> DAYS;
            default -> throw new IllegalArgumentException("No TimeUnit equivalent for ".concat(chronoUnit.toString()));
        };
    }
}
