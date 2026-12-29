package java.time;

import java.time.chrono.ChronoLocalDate;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalUnit;

/**
 * The model of java.time.LocalDate: a date of the ISO calendar, its year, month and day, made from them or from the days
 * since 1970-01-01, and today's in the system's time zone (jOffset). Not modelled: its fields, adding to it, the time
 * between two, its other makers, its formats.
 */
public final class LocalDate implements Temporal, ChronoLocalDate, java.io.Serializable {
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

    /**
     * How far the system's local time is from UTC at an instant, in seconds: by the zone the JDK takes as its default,
     * its rules read in the system's zone files (src/horizonneo/localtime.rs); refuses where it can't be told.
     */
    static native int jOffset(long epochSecond);

    /** Not the JDK's: a moment's milliseconds, on the clocks of where the system is. */
    public static long jLocal(long millis) {
        return millis + jOffset(Math.floorDiv(millis, 1000L)) * 1000L;
    }

    public static LocalDate now() {
        long now = Math.floorDiv(System.currentTimeMillis(), 1000L);
        return ofEpochDay(Math.floorDiv(now + jOffset(now), 86400L));
    }

    public static LocalDate of(int year, Month month, int dayOfMonth) {
        if (month == null) throw new NullPointerException("month");
        return of(year, month.getValue(), dayOfMonth);
    }

    public static LocalDate of(int year, int month, int dayOfMonth) {
        LocalTime.check("Year", year, -999999999, 999999999, "-999999999 - 999999999");
        LocalTime.check("MonthOfYear", month, 1, 12, "1 - 12");
        LocalTime.check("DayOfMonth", dayOfMonth, 1, 31, "1 - 28/31");
        if (dayOfMonth > length(year, month)) {
            if (dayOfMonth == 29) throw new DateTimeException("Invalid date 'February 29' as '".concat(Integer.toString(year)).concat("' is not a leap year"));
            throw new DateTimeException("Invalid date '".concat(Month.values()[month - 1].name()).concat(" ").concat(Integer.toString(dayOfMonth)).concat("'"));
        }
        return new LocalDate(year, month, dayOfMonth);
    }

    /** By cycles of 400 years, whose years are counted from March, so that a leap day ends one. */
    public static LocalDate ofEpochDay(long epochDay) {
        LocalTime.check("EpochDay", epochDay, FIRST_DAY, LAST_DAY, "-365243219162 - 365241780471");
        // The days from 0000-03-01, and those of their cycle.
        long days = epochDay + 719468L;
        long cycle = Math.floorDiv(days, 146097L);
        int in = (int) (days - cycle * 146097L);
        int year = (in - in / 1460 + in / 36524 - in / 146096) / 365;
        int rest = in - (365 * year + year / 4 - year / 100);
        int march = (5 * rest + 2) / 153;
        int day = rest - (153 * march + 2) / 5 + 1;
        int month = march < 10 ? march + 3 : march - 9;
        return new LocalDate((int) (year + cycle * 400L) + (month <= 2 ? 1 : 0), month, day);
    }

    private static boolean leap(long year) {
        return (year & 3) == 0 && (year % 100 != 0 || year % 400 == 0);
    }

    private static int length(int year, int month) {
        if (month == 2) return leap(year) ? 29 : 28;
        return month == 4 || month == 6 || month == 9 || month == 11 ? 30 : 31;
    }

    public int getYear() {
        return year;
    }

    public int getMonthValue() {
        return month;
    }

    public Month getMonth() {
        return Month.values()[month - 1];
    }

    public int getDayOfMonth() {
        return day;
    }

    public int getDayOfYear() {
        int days = day;
        for (int m = 1; m < month; m++) days += length(year, m);
        return days;
    }

    @Override
    public boolean isLeapYear() {
        return leap(year);
    }

    @Override
    public int lengthOfMonth() {
        return length(year, month);
    }

    @Override
    public int lengthOfYear() {
        return leap(year) ? 366 : 365;
    }

    @Override
    public long toEpochDay() {
        long before = year - 1L;
        return 365L * before + Math.floorDiv(before, 4L) - Math.floorDiv(before, 100L) + Math.floorDiv(before, 400L) + getDayOfYear() - 719163L;
    }

    @Override
    public long until(Temporal endExclusive, TemporalUnit unit) {
        throw new UnsupportedOperationException("the time between two dates isn't modelled (horizon-port-neoforge)");
    }

    /** By the years, else the months, else the days: how many there are between. */
    private int compare(LocalDate other) {
        if (year != other.year) return year - other.year;
        return month != other.month ? month - other.month : day - other.day;
    }

    @Override
    public int compareTo(ChronoLocalDate other) {
        return compare((LocalDate) other);
    }

    @Override
    public boolean isAfter(ChronoLocalDate other) {
        return compare((LocalDate) other) > 0;
    }

    @Override
    public boolean isBefore(ChronoLocalDate other) {
        return compare((LocalDate) other) < 0;
    }

    @Override
    public boolean isEqual(ChronoLocalDate other) {
        return compare((LocalDate) other) == 0;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof LocalDate date && compare(date) == 0;
    }

    /** The JDK's (observed on Java 21 and 25). */
    @Override
    public int hashCode() {
        return (year & 0xFFFFF800) ^ ((year << 11) + (month << 6) + day);
    }

    /** "2026-12-22": four digits of a year at least, a sign before one of more or below 0. */
    @Override
    public String toString() {
        String digits = Integer.toString(Math.abs(year));
        while (digits.length() < 4) digits = "0".concat(digits);
        String sign = year < 0 ? "-" : year > 9999 ? "+" : "";
        return sign.concat(digits).concat(month < 10 ? "-0" : "-").concat(Integer.toString(month)).concat(day < 10 ? "-0" : "-").concat(Integer.toString(day));
    }
}
