package java.util.concurrent;

/** The model of java.util.concurrent.RejectedExecutionHandler. */
public interface RejectedExecutionHandler {
    void rejectedExecution(Runnable r, ThreadPoolExecutor executor);
}
