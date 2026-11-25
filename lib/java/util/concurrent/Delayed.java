package java.util.concurrent;

/** The model of java.util.concurrent.Delayed: what is left of a delay, in a unit. */
public interface Delayed extends Comparable<Delayed> {
    long getDelay(TimeUnit unit);
}
