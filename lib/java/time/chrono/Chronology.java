package java.time.chrono;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.ChronoField;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalQueries;
import java.time.temporal.ValueRange;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** The model of java.time.chrono.Chronology (ISO chronology alone). */
public interface Chronology extends Comparable<Chronology> {
    static Chronology from(TemporalAccessor temporal) {
        Objects.requireNonNull(temporal, "temporal");
        Chronology c = temporal.query(TemporalQueries.chronology());
        return c != null ? c : IsoChronology.INSTANCE;
    }

    static Chronology of(String id) {
        Objects.requireNonNull(id, "id");
        if ("ISO".equals(id) || "iso8601".equals(id)) return IsoChronology.INSTANCE;
        throw new DateTimeException("Unknown chronology: ".concat(id));
    }

    static Set<Chronology> getAvailableChronologies() {
        return Set.of(IsoChronology.INSTANCE);
    }

    String getId();

    String getCalendarType();

    ChronoLocalDate date(int prolepticYear, int month, int dayOfMonth);

    ChronoLocalDate dateYearDay(int prolepticYear, int dayOfYear);

    ChronoLocalDate dateEpochDay(long epochDay);

    default ChronoLocalDate dateNow() { return dateNow(Clock.systemDefaultZone()); }

    default ChronoLocalDate dateNow(ZoneId zone) { return dateNow(Clock.system(zone)); }

    ChronoLocalDate dateNow(Clock clock);

    ChronoLocalDate date(TemporalAccessor temporal);

    ChronoLocalDateTime<? extends ChronoLocalDate> localDateTime(TemporalAccessor temporal);

    ChronoZonedDateTime<? extends ChronoLocalDate> zonedDateTime(TemporalAccessor temporal);

    ChronoZonedDateTime<? extends ChronoLocalDate> zonedDateTime(Instant instant, ZoneId zone);

    boolean isLeapYear(long prolepticYear);

    int prolepticYear(Era era, int yearOfEra);

    Era eraOf(int eraValue);

    List<Era> eras();

    ValueRange range(ChronoField field);

    ChronoPeriod period(int years, int months, int days);
}
