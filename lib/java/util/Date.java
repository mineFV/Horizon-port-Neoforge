package java.util;

import java.io.Serializable;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.TextStyle;

/** The model of java.util.Date: millisecond timestamp since 1970-01-01T00:00:00Z. */
public class Date implements Serializable, Cloneable, Comparable<Date> {
    private static final String[] DOW_SHORT = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
    private static final String[] MON_SHORT = {
            "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    private long millis;

    public Date() {
        this(System.currentTimeMillis());
    }

    public Date(long date) {
        this.millis = date;
    }

    @Deprecated
    public Date(int year, int month, int date) {
        this(year, month, date, 0, 0, 0);
    }

    @Deprecated
    public Date(int year, int month, int date, int hrs, int min) {
        this(year, month, date, hrs, min, 0);
    }

    @Deprecated
    public Date(int year, int month, int date, int hrs, int min, int sec) {
        java.time.LocalDate d = java.time.LocalDate.of(year + 1900, 1, 1)
                .plusMonths(month)
                .plusDays(date - 1L);
        java.time.LocalDateTime ldt = d.atStartOfDay()
                .plusHours(hrs)
                .plusMinutes(min)
                .plusSeconds(sec);
        ZoneId z = TimeZone.getDefault().toZoneId();
        this.millis = ldt.atZone(z).toInstant().toEpochMilli();
    }

    public long getTime() {
        return millis;
    }

    public void setTime(long time) {
        this.millis = time;
    }

    public boolean before(Date when) {
        return millis < when.millis;
    }

    public boolean after(Date when) {
        return millis > when.millis;
    }

    @Override
    public int compareTo(Date anotherDate) {
        return Long.compare(millis, anotherDate.millis);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Date other && millis == other.millis;
    }

    @Override
    public int hashCode() {
        return (int) (millis ^ (millis >>> 32));
    }

    @Override
    public Object clone() {
        try {
            return super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
    }

    public Instant toInstant() {
        return Instant.ofEpochMilli(millis);
    }

    public static Date from(Instant instant) {
        Objects.requireNonNull(instant, "instant");
        try {
            return new Date(instant.toEpochMilli());
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException(ex);
        }
    }

    @Override
    public String toString() {
        TimeZone tz = TimeZone.getDefault();
        ZonedDateTime zdt = Instant.ofEpochMilli(millis).atZone(tz.toZoneId());
        boolean dst = tz.inDaylightTime(this);
        String tzName = tz.getDisplayName(dst, TimeZone.SHORT, Locale.US);
        StringBuilder b = new StringBuilder(28);
        b.append(DOW_SHORT[zdt.getDayOfWeek().getValue() - 1]).append(' ');
        b.append(MON_SHORT[zdt.getMonthValue() - 1]).append(' ');
        appendTwo(b, zdt.getDayOfMonth());
        b.append(' ');
        appendTwo(b, zdt.getHour());
        b.append(':');
        appendTwo(b, zdt.getMinute());
        b.append(':');
        appendTwo(b, zdt.getSecond());
        b.append(' ').append(tzName).append(' ').append(zdt.getYear());
        return b.toString();
    }

    private static void appendTwo(StringBuilder b, int v) {
        b.append((char) ('0' + v / 10)).append((char) ('0' + v % 10));
    }
}
