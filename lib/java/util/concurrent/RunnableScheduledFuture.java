package java.util.concurrent;

/** The model of java.util.concurrent.RunnableScheduledFuture: a scheduled task that is run, once or again and again. */
public interface RunnableScheduledFuture<V> extends RunnableFuture<V>, ScheduledFuture<V> {
    boolean isPeriodic();
}
