package java.time;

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

/** The model of java.time.LocalTime: complete ISO-8601 time of day to nanosecond precision. */
public final class LocalTime implements Temporal, TemporalAdjuster, Comparable<LocalTime>, java.io.Serializable {
    private static final long serialVersionUID = 6414437269572265201L;
    private static final long SECOND = 1_000_000_000L, MINUTE = 60L * SECOND, HOUR = 60L * MINUTE, DAY = 24L * HOUR;

    private static final LocalTime[] HOURS = new LocalTime[24];

    static {
        for (int h = 0; h < 24; h++) HOURS[h] = new LocalTime(h, 0, 0, 0);
    }

    public static final LocalTime MIDNIGHT = HOURS[0];
    public static final LocalTime NOON = HOURS[12];
    public static final LocalTime MIN = HOURS[0];
    public static final LocalTime MAX = new LocalTime(23, 59, 59, 999_999_999);

    private final int hour;
    private final int minute;
    private final int second;
    private final int nano;

    private LocalTime(int hour, int minute, int second, int nano) {
        this.hour = hour;
        this.minute = minute;
        this.second = second;
        this.nano = nano;
    }

    static void check(String field, long value, long least, long most, String range) {
        if (value >= least && value <= most) return;
        throw new DateTimeException("Invalid value for ".concat(field).concat(" (valid values ").concat(range).concat("): ").concat(Long.toString(value)));
    }

    public static LocalTime now() {
        long millis = System.currentTimeMillis();
        long local = millis + LocalDate.jOffset(Math.floorDiv(millis, 1000L)) * 1000L;
        return ofNanoOfDay(Math.floorMod(local, 86_400_000L) * 1_000_000L);
    }

    public static LocalTime now(ZoneId zone) { return now(Clock.system(zone)); }

    public static LocalTime now(Clock clock) {
        Objects.requireNonNull(clock, "clock");
        return ofInstant(clock.instant(), clock.getZone());
    }

    public static LocalTime of(int hour, int minute) { return of(hour, minute, 0, 0); }

    public static LocalTime of(int hour, int minute, int second) { return of(hour, minute, second, 0); }

    public static LocalTime of(int hour, int minute, int second, int nanoOfSecond) {
        ChronoField.HOUR_OF_DAY.checkValidValue(hour);
        ChronoField.MINUTE_OF_HOUR.checkValidValue(minute);
        ChronoField.SECOND_OF_MINUTE.checkValidValue(second);
        ChronoField.NANO_OF_SECOND.checkValidValue(nanoOfSecond);
        return (minute | second | nanoOfSecond) == 0 ? HOURS[hour] : new LocalTime(hour, minute, second, nanoOfSecond);
    }

    public static LocalTime ofInstant(Instant instant, ZoneId zone) {
        Objects.requireNonNull(instant, "instant");
        Objects.requireNonNull(zone, "zone");
        ZoneOffset offset = zone.getRules().getOffset(instant);
        long localSec = instant.getEpochSecond() + offset.getTotalSeconds();
        int secsOfDay = (int) Math.floorMod(localSec, 86400L);
        return ofNanoOfDay(secsOfDay * SECOND + instant.getNano());
    }

    public static LocalTime ofSecondOfDay(long secondOfDay) {
        ChronoField.SECOND_OF_DAY.checkValidValue(secondOfDay);
        return ofNanoOfDay(secondOfDay * SECOND);
    }

    public static LocalTime ofNanoOfDay(long nanoOfDay) {
        ChronoField.NANO_OF_DAY.checkValidValue(nanoOfDay);
        return of((int) (nanoOfDay / HOUR), (int) (nanoOfDay / MINUTE % 60L), (int) (nanoOfDay / SECOND % 60L), (int) (nanoOfDay % SECOND));
    }

    public static LocalTime from(TemporalAccessor temporal) {
        if (temporal instanceof LocalTime t) return t;
        Objects.requireNonNull(temporal, "temporal");
        LocalTime t = temporal.query(TemporalQueries.localTime());
        if (t == null) {
            throw new DateTimeException("Unable to obtain LocalTime from TemporalAccessor: " + temporal + " of type " + temporal.getClass().getName());
        }
        return t;
    }

    public static LocalTime parse(CharSequence text) {
        return parse(text, DateTimeFormatter.ISO_LOCAL_TIME);
    }

    public static LocalTime parse(CharSequence text, DateTimeFormatter formatter) {
        Objects.requireNonNull(formatter, "formatter");
        return formatter.parse(text, LocalTime::from);
    }

    public int getHour() { return hour; }

    public int getMinute() { return minute; }

    public int getSecond() { return second; }

    public int getNano() { return nano; }

    public int toSecondOfDay() { return hour * 3600 + minute * 60 + second; }

    public long toNanoOfDay() { return toSecondOfDay() * SECOND + nano; }

    public long toEpochSecond(LocalDate date, ZoneOffset offset) {
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(offset, "offset");
        return date.toEpochDay() * 86400L + toSecondOfDay() - offset.getTotalSeconds();
    }

    @Override
    public boolean isSupported(TemporalField field) {
        if (field instanceof ChronoField) return field.isTimeBased();
        return field != null && field.isSupportedBy(this);
    }

    @Override
    public boolean isSupported(TemporalUnit unit) {
        if (unit instanceof ChronoUnit) return unit.isTimeBased();
        return unit != null && unit.isSupportedBy(this);
    }

    @Override
    public ValueRange range(TemporalField field) { return Temporal.super.range(field); }

    @Override
    public long getLong(TemporalField field) {
        if (field instanceof ChronoField cf) {
            return switch (cf) {
                case NANO_OF_SECOND -> nano;
                case NANO_OF_DAY -> toNanoOfDay();
                case MICRO_OF_SECOND -> nano / 1000;
                case MICRO_OF_DAY -> toNanoOfDay() / 1000L;
                case MILLI_OF_SECOND -> nano / 1_000_000;
                case MILLI_OF_DAY -> toNanoOfDay() / 1_000_000L;
                case SECOND_OF_MINUTE -> second;
                case SECOND_OF_DAY -> toSecondOfDay();
                case MINUTE_OF_HOUR -> minute;
                case MINUTE_OF_DAY -> hour * 60 + minute;
                case HOUR_OF_AMPM -> hour % 12;
                case CLOCK_HOUR_OF_AMPM -> { int h = hour % 12; yield h == 0 ? 12 : h; }
                case HOUR_OF_DAY -> hour;
                case CLOCK_HOUR_OF_DAY -> hour == 0 ? 24 : hour;
                case AMPM_OF_DAY -> hour / 12;
                default -> throw new UnsupportedTemporalTypeException("Unsupported field: ".concat(field.toString()));
            };
        }
        return field.getFrom(this);
    }

    @Override
    public LocalTime with(TemporalAdjuster adjuster) {
        if (adjuster instanceof LocalTime t) return t;
        return (LocalTime) adjuster.adjustInto(this);
    }

    @Override
    public LocalTime with(TemporalField field, long newValue) {
        if (field instanceof ChronoField cf) {
            cf.checkValidValue(newValue);
            return switch (cf) {
                case NANO_OF_SECOND -> withNano((int) newValue);
                case NANO_OF_DAY -> ofNanoOfDay(newValue);
                case MICRO_OF_SECOND -> withNano((int) newValue * 1000);
                case MICRO_OF_DAY -> ofNanoOfDay(newValue * 1000L);
                case MILLI_OF_SECOND -> withNano((int) newValue * 1_000_000);
                case MILLI_OF_DAY -> ofNanoOfDay(newValue * 1_000_000L);
                case SECOND_OF_MINUTE -> withSecond((int) newValue);
                case SECOND_OF_DAY -> plusSeconds(newValue - toSecondOfDay());
                case MINUTE_OF_HOUR -> withMinute((int) newValue);
                case MINUTE_OF_DAY -> plusMinutes(newValue - (hour * 60L + minute));
                case HOUR_OF_AMPM -> plusHours(newValue - (hour % 12));
                case CLOCK_HOUR_OF_AMPM -> plusHours((newValue == 12 ? 0 : newValue) - (hour % 12));
                case HOUR_OF_DAY -> withHour((int) newValue);
                case CLOCK_HOUR_OF_DAY -> withHour((int) (newValue == 24 ? 0 : newValue));
                case AMPM_OF_DAY -> plusHours((newValue - (hour / 12)) * 12L);
                default -> throw new UnsupportedTemporalTypeException("Unsupported field: ".concat(field.toString()));
            };
        }
        return field.adjustInto(this, newValue);
    }

    public LocalTime withHour(int hour) { return this.hour == hour ? this : of(hour, minute, second, nano); }

    public LocalTime withMinute(int minute) { return this.minute == minute ? this : of(hour, minute, second, nano); }

    public LocalTime withSecond(int second) { return this.second == second ? this : of(hour, minute, second, nano); }

    public LocalTime withNano(int nanoOfSecond) { return this.nano == nanoOfSecond ? this : of(hour, minute, second, nanoOfSecond); }

    public LocalTime truncatedTo(TemporalUnit unit) {
        if (unit == ChronoUnit.NANOS) return this;
        Duration dur = unit.getDuration();
        if (dur.getSeconds() > 86400L) throw new UnsupportedTemporalTypeException("Unit is too large to be used for truncation");
        long durNanos = dur.toNanos();
        if (DAY % durNanos != 0L) throw new UnsupportedTemporalTypeException("Unit must divide into a standard day without remainder");
        return ofNanoOfDay((toNanoOfDay() / durNanos) * durNanos);
    }

    @Override
    public LocalTime plus(TemporalAmount amountToAdd) { return (LocalTime) amountToAdd.addTo(this); }

    @Override
    public LocalTime plus(long amountToAdd, TemporalUnit unit) {
        if (unit instanceof ChronoUnit cu) {
            return switch (cu) {
                case NANOS -> plusNanos(amountToAdd);
                case MICROS -> plusNanos((amountToAdd % 86_400_000_000L) * 1000L);
                case MILLIS -> plusNanos((amountToAdd % 86_400_000L) * 1_000_000L);
                case SECONDS -> plusSeconds(amountToAdd);
                case MINUTES -> plusMinutes(amountToAdd);
                case HOURS -> plusHours(amountToAdd);
                case HALF_DAYS -> plusHours((amountToAdd % 2L) * 12L);
                default -> throw new UnsupportedTemporalTypeException("Unsupported unit: ".concat(unit.toString()));
            };
        }
        return unit.addTo(this, amountToAdd);
    }

    public LocalTime plusHours(long hoursToAdd) {
        if (hoursToAdd == 0L) return this;
        int newHour = ((int) (hoursToAdd % 24L) + hour + 24) % 24;
        return of(newHour, minute, second, nano);
    }

    public LocalTime plusMinutes(long minutesToAdd) {
        if (minutesToAdd == 0L) return this;
        int mofd = hour * 60 + minute;
        int newMofd = ((int) (minutesToAdd % 1440L) + mofd + 1440) % 1440;
        if (mofd == newMofd) return this;
        return of(newMofd / 60, newMofd % 60, second, nano);
    }

    public LocalTime plusSeconds(long secondsToAdd) {
        if (secondsToAdd == 0L) return this;
        int sofd = toSecondOfDay();
        int newSofd = ((int) (secondsToAdd % 86400L) + sofd + 86400) % 86400;
        if (sofd == newSofd) return this;
        return of(newSofd / 3600, (newSofd / 60) % 60, newSofd % 60, nano);
    }

    public LocalTime plusNanos(long nanosToAdd) {
        if (nanosToAdd == 0L) return this;
        long nofd = toNanoOfDay();
        long newNofd = ((nanosToAdd % DAY) + nofd + DAY) % DAY;
        return nofd == newNofd ? this : ofNanoOfDay(newNofd);
    }

    @Override
    public LocalTime minus(TemporalAmount amountToSubtract) { return (LocalTime) amountToSubtract.subtractFrom(this); }

    @Override
    public LocalTime minus(long amountToSubtract, TemporalUnit unit) {
        return amountToSubtract == Long.MIN_VALUE ? plus(Long.MAX_VALUE, unit).plus(1L, unit) : plus(-amountToSubtract, unit);
    }

    public LocalTime minusHours(long h) { return plusHours(-(h % 24L)); }

    public LocalTime minusMinutes(long m) { return plusMinutes(-(m % 1440L)); }

    public LocalTime minusSeconds(long s) { return plusSeconds(-(s % 86400L)); }

    public LocalTime minusNanos(long n) { return plusNanos(-(n % DAY)); }

    @Override
    @SuppressWarnings("unchecked")
    public <R> R query(TemporalQuery<R> query) {
        if (query == TemporalQueries.chronology() || query == TemporalQueries.zoneId()
                || query == TemporalQueries.zone() || query == TemporalQueries.offset()
                || query == TemporalQueries.localDate()) return null;
        if (query == TemporalQueries.localTime()) return (R) this;
        if (query == TemporalQueries.precision()) return (R) ChronoUnit.NANOS;
        return query.queryFrom(this);
    }

    @Override
    public Temporal adjustInto(Temporal temporal) {
        return temporal.with(ChronoField.NANO_OF_DAY, toNanoOfDay());
    }

    @Override
    public long until(Temporal endExclusive, TemporalUnit unit) {
        LocalTime end = from(endExclusive);
        if (unit instanceof ChronoUnit known) {
            long nanos = end.toNanoOfDay() - toNanoOfDay();
            return switch (known) {
                case NANOS -> nanos;
                case MICROS -> nanos / 1000L;
                case MILLIS -> nanos / 1_000_000L;
                case SECONDS -> nanos / SECOND;
                case MINUTES -> nanos / MINUTE;
                case HOURS -> nanos / HOUR;
                case HALF_DAYS -> nanos / (12L * HOUR);
                default -> throw new UnsupportedTemporalTypeException("Unsupported unit: ".concat(known.toString()));
            };
        }
        return unit.between(this, end);
    }

    public String format(DateTimeFormatter formatter) {
        Objects.requireNonNull(formatter, "formatter");
        return formatter.format(this);
    }

    public LocalDateTime atDate(LocalDate date) { return LocalDateTime.of(date, this); }

    public OffsetTime atOffset(ZoneOffset offset) { return OffsetTime.of(this, offset); }

    @Override
    public int compareTo(LocalTime other) { return Long.compare(toNanoOfDay(), other.toNanoOfDay()); }

    public boolean isAfter(LocalTime other) { return compareTo(other) > 0; }

    public boolean isBefore(LocalTime other) { return compareTo(other) < 0; }

    @Override
    public boolean equals(Object other) { return other instanceof LocalTime time && toNanoOfDay() == time.toNanoOfDay(); }

    @Override
    public int hashCode() { return Long.hashCode(toNanoOfDay()); }

    private static String two(int n) {
        String digits = Integer.toString(n);
        return n < 10 ? "0".concat(digits) : digits;
    }

    @Override
    public String toString() {
        String text = two(hour).concat(":").concat(two(minute));
        if (second == 0 && nano == 0) return text;
        text = text.concat(":").concat(two(second));
        if (nano == 0) return text;
        String digits = Integer.toString(nano % 1_000_000 == 0 ? nano / 1_000_000 + 1000
                : nano % 1000 == 0 ? nano / 1000 + 1_000_000 : nano + 1_000_000_000);
        return text.concat(".").concat(digits.substring(1));
    }
}
