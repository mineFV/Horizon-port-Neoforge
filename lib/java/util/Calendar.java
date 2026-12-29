package java.util;

/**
 * The model of java.util.Calendar, for who asks it what day or what time it is (holidays, mostly): one of now, in the system's zone, whose fields are read.
 * Not modelled: setting or adding to them, the weeks, other calendars, zones and languages, java.util.Date.
 */
public abstract class Calendar implements Cloneable, Comparable<Calendar>, java.io.Serializable {
    public static final int ERA = 0, YEAR = 1, MONTH = 2, WEEK_OF_YEAR = 3, WEEK_OF_MONTH = 4, DATE = 5, DAY_OF_MONTH = 5, DAY_OF_YEAR = 6, DAY_OF_WEEK = 7, DAY_OF_WEEK_IN_MONTH = 8, AM_PM = 9, HOUR = 10,
            HOUR_OF_DAY = 11, MINUTE = 12, SECOND = 13, MILLISECOND = 14, ZONE_OFFSET = 15, DST_OFFSET = 16, FIELD_COUNT = 17;
    public static final int SUNDAY = 1, MONDAY = 2, TUESDAY = 3, WEDNESDAY = 4, THURSDAY = 5, FRIDAY = 6, SATURDAY = 7;
    public static final int JANUARY = 0, FEBRUARY = 1, MARCH = 2, APRIL = 3, MAY = 4, JUNE = 5, JULY = 6, AUGUST = 7, SEPTEMBER = 8, OCTOBER = 9, NOVEMBER = 10, DECEMBER = 11, UNDECIMBER = 12;
    public static final int AM = 0, PM = 1;

    protected Calendar() {}

    /** Now. */
    public static Calendar getInstance() {
        return new GregorianCalendar();
    }

    public abstract long getTimeInMillis();

    public abstract int get(int field);

    @Override
    public int compareTo(Calendar anotherCalendar) {
        return Long.compare(getTimeInMillis(), anotherCalendar.getTimeInMillis());
    }

    public boolean before(Object when) {
        return when instanceof Calendar other && compareTo(other) < 0;
    }

    public boolean after(Object when) {
        return when instanceof Calendar other && compareTo(other) > 0;
    }
}
