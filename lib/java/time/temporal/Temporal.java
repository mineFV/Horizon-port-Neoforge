package java.time.temporal;

/** The model of java.time.temporal.Temporal: a date or a time. Not modelled: its fields, adding to it. */
public interface Temporal {
    /** How many whole units there are from this one to another, negative when that one is before. */
    long until(Temporal endExclusive, TemporalUnit unit);
}
