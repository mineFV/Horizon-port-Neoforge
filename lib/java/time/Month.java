package java.time;

/**
 * The model of java.time.Month: its twelve constants, in the year's order, and their numbers. Not modelled: of,
 * from, plus, minus, the months' lengths and display names, and the temporal interfaces (TemporalAccessor,
 * TemporalAdjuster) the JDK's implements.
 */
public enum Month {
    JANUARY,
    FEBRUARY,
    MARCH,
    APRIL,
    MAY,
    JUNE,
    JULY,
    AUGUST,
    SEPTEMBER,
    OCTOBER,
    NOVEMBER,
    DECEMBER;

    /** The month's number: 1 for January, 12 for December. */
    public int getValue() {
        return ordinal() + 1;
    }
}
