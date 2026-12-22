package java.time.temporal;

/** The model of java.time.temporal.TemporalUnit: a unit of dates or times. Not modelled: its duration, adding it, a mod's own. */
public interface TemporalUnit {
    boolean isDurationEstimated();

    boolean isDateBased();

    boolean isTimeBased();

    @Override
    String toString();
}
