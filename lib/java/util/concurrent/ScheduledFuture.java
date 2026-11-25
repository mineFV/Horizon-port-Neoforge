package java.util.concurrent;

/** The model of java.util.concurrent.ScheduledFuture: a task's result, after a delay. */
public interface ScheduledFuture<V> extends Delayed, Future<V> {
}
