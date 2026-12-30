package java.time.temporal;

/** The model of java.time.temporal.TemporalQuery. */
@FunctionalInterface
public interface TemporalQuery<R> {
    R queryFrom(TemporalAccessor temporal);
}
