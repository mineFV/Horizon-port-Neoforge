package java.time;

import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalUnit;
import java.time.temporal.UnsupportedTemporalTypeException;

/**
 * The model of java.time.LocalTime: a time of the day, to the nanosecond, and now's in the system's time zone
 * (LocalDate.jOffset), to the millisecond. The time from one to another in ChronoUnit's units. Not modelled: the time
 * between it and anything else, its fields, adding to it, its other makers, its formats.
 */
public final class LocalTime implements Temporal, Comparable<LocalTime>, java.io.Serializable {
    private static final long serialVersionUID = 6414437269572265201L;
    private static final long SECOND = 1_000_000_000L, MINUTE = 60L * SECOND, HOUR = 60L * MINUTE, DAY = 24L * HOUR;

    /** The whole hours, each one object, as the JDK's. */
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

    /** A value outside what a field takes is refused, in the JDK's words. */
    static void check(String field, long value, long least, long most, String range) {
        if (value >= least && value <= most) return;
        throw new DateTimeException("Invalid value for ".concat(field).concat(" (valid values ").concat(range).concat("): ").concat(Long.toString(value)));
    }

    public static LocalTime now() {
        long millis = System.currentTimeMillis();
        long local = millis + LocalDate.jOffset(Math.floorDiv(millis, 1000L)) * 1000L;
        return ofNanoOfDay(Math.floorMod(local, 86_400_000L) * 1_000_000L);
    }

    public static LocalTime of(int hour, int minute) {
        return of(hour, minute, 0, 0);
    }

    public static LocalTime of(int hour, int minute, int second) {
        return of(hour, minute, second, 0);
    }

    public static LocalTime of(int hour, int minute, int second, int nanoOfSecond) {
        check("HourOfDay", hour, 0, 23, "0 - 23");
        check("MinuteOfHour", minute, 0, 59, "0 - 59");
        check("SecondOfMinute", second, 0, 59, "0 - 59");
        check("NanoOfSecond", nanoOfSecond, 0, 999_999_999, "0 - 999999999");
        return (minute | second | nanoOfSecond) == 0 ? HOURS[hour] : new LocalTime(hour, minute, second, nanoOfSecond);
    }

    public static LocalTime ofSecondOfDay(long secondOfDay) {
        check("SecondOfDay", secondOfDay, 0, 86399, "0 - 86399");
        return ofNanoOfDay(secondOfDay * SECOND);
    }

    public static LocalTime ofNanoOfDay(long nanoOfDay) {
        check("NanoOfDay", nanoOfDay, 0, DAY - 1, "0 - 86399999999999");
        return of((int) (nanoOfDay / HOUR), (int) (nanoOfDay / MINUTE % 60), (int) (nanoOfDay / SECOND % 60), (int) (nanoOfDay % SECOND));
    }

    public int getHour() {
        return hour;
    }

    public int getMinute() {
        return minute;
    }

    public int getSecond() {
        return second;
    }

    public int getNano() {
        return nano;
    }

    public int toSecondOfDay() {
        return hour * 3600 + minute * 60 + second;
    }

    public long toNanoOfDay() {
        return toSecondOfDay() * SECOND + nano;
    }

    @Override
    public long until(Temporal endExclusive, TemporalUnit unit) {
        if (endExclusive == null) throw new NullPointerException("temporal");
        if (!(endExclusive instanceof LocalTime end)) throw new UnsupportedOperationException("the time until anything but a LocalTime isn't modelled (horizon-port-neoforge)");
        if (unit == null) throw new NullPointerException();
        if (!(unit instanceof ChronoUnit known)) throw new UnsupportedOperationException("a unit that isn't one of ChronoUnit's isn't modelled (horizon-port-neoforge)");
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

    @Override
    public int compareTo(LocalTime other) {
        return Long.compare(toNanoOfDay(), other.toNanoOfDay());
    }

    public boolean isAfter(LocalTime other) {
        return compareTo(other) > 0;
    }

    public boolean isBefore(LocalTime other) {
        return compareTo(other) < 0;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof LocalTime time && toNanoOfDay() == time.toNanoOfDay();
    }

    /** The JDK's (observed on Java 21 and 25). */
    @Override
    public int hashCode() {
        return Long.hashCode(toNanoOfDay());
    }

    private static String two(int n) {
        String digits = Integer.toString(n);
        return n < 10 ? "0".concat(digits) : digits;
    }

    /** "10:15", with the seconds when there are some, and as many of 3, 6 or 9 digits of theirs as it takes. */
    @Override
    public String toString() {
        String text = two(hour).concat(":").concat(two(minute));
        if (second == 0 && nano == 0) return text;
        text = text.concat(":").concat(two(second));
        if (nano == 0) return text;
        String digits = Integer.toString(nano % 1_000_000 == 0 ? nano / 1_000_000 + 1000 : nano % 1000 == 0 ? nano / 1000 + 1_000_000 : nano + 1_000_000_000);
        return text.concat(".").concat(digits.substring(1));
    }
}
