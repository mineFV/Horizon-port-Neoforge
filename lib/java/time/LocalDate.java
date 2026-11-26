package java.time;

/**
 * The model of java.time.LocalDate: a date's year, month and day of the month. Today's date (now) refuses: it is the
 * date in the system's time zone, which isn't modelled (the JDK finds it from TZ and /etc/localtime, and keeps rules
 * of its own for each zone), and nothing else makes one. Not modelled: the rest.
 */
public final class LocalDate {
    private final int year;
    private final Month month;
    private final int day;

    private LocalDate(int year, Month month, int day) {
        this.year = year;
        this.month = month;
        this.day = day;
    }

    public static LocalDate now() {
        throw new UnsupportedOperationException("today's date isn't modelled: the system's time zone isn't (horizon-port-neoforge)");
    }

    public int getYear() {
        return year;
    }

    public Month getMonth() {
        return month;
    }

    public int getDayOfMonth() {
        return day;
    }
}
