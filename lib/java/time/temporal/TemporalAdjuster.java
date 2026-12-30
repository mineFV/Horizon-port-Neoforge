package java.time.temporal;

/** The model of java.time.temporal.TemporalAdjuster. */
@FunctionalInterface
public interface TemporalAdjuster {
    Temporal adjustInto(Temporal temporal);
}
