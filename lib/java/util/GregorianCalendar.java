package java.util;

/** The model of java.util.GregorianCalendar: the date and the time where the system is, as it was made (Calendar). */
public class GregorianCalendar extends Calendar {
    public static final int BC = 0, AD = 1;
    private final long time;
    private final java.time.LocalDate date;
    /** The milliseconds of the day. */
    private final int within;

    public GregorianCalendar() {
        this.time = System.currentTimeMillis();
        long local = java.time.LocalDate.jLocal(time);
        this.date = java.time.LocalDate.ofEpochDay(Math.floorDiv(local, 86_400_000L));
        this.within = (int) Math.floorMod(local, 86_400_000L);
    }

    @Override
    public long getTimeInMillis() {
        return time;
    }

    @Override
    public int get(int field) {
        return switch (field) {
            case ERA -> AD;
            case YEAR -> date.getYear();
            case MONTH -> date.getMonthValue() - 1;
            case DAY_OF_MONTH -> date.getDayOfMonth();
            case DAY_OF_YEAR -> date.getDayOfYear();
            // The first of January 1970 was a Thursday.
            case DAY_OF_WEEK -> (int) Math.floorMod(date.toEpochDay() + 4, 7L) + 1;
            case DAY_OF_WEEK_IN_MONTH -> (date.getDayOfMonth() - 1) / 7 + 1;
            case AM_PM -> within / 43_200_000;
            case HOUR -> within / 3_600_000 % 12;
            case HOUR_OF_DAY -> within / 3_600_000;
            case MINUTE -> within / 60_000 % 60;
            case SECOND -> within / 1000 % 60;
            case MILLISECOND -> within % 1000;
            case WEEK_OF_YEAR, WEEK_OF_MONTH, ZONE_OFFSET, DST_OFFSET -> throw new UnsupportedOperationException("a calendar's weeks and zone aren't modelled (horizon-port-neoforge)");
            default -> throw new ArrayIndexOutOfBoundsException("Index " + field + " out of bounds for length 17");
        };
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof GregorianCalendar other && time == other.time;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(time);
    }

    public boolean isLeapYear(int year) {
        return year % 4 == 0 && (year % 100 != 0 || year % 400 == 0 || year <= 1582);
    }
}
