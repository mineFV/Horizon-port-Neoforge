package java.time.chrono;

import java.time.temporal.Temporal;

/** The model of java.time.chrono.ChronoLocalDate: a date of any calendar. Only the ISO one's are modelled: LocalDate. */
public interface ChronoLocalDate extends Temporal, Comparable<ChronoLocalDate> {
    boolean isLeapYear();

    int lengthOfMonth();

    int lengthOfYear();

    long toEpochDay();

    @Override
    int compareTo(ChronoLocalDate other);

    boolean isAfter(ChronoLocalDate other);

    boolean isBefore(ChronoLocalDate other);

    boolean isEqual(ChronoLocalDate other);
}
