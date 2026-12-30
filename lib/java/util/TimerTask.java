package java.util;

/** The model of java.util.TimerTask. */
public abstract class TimerTask implements Runnable {
    static final int FRESH = 0;
    static final int QUEUED = 1;
    static final int DONE = 2;
    static final int ABORTED = 3;

    final Object gate = new Object();
    int phase = FRESH;
    long dueTime;
    long interval; // >0 fixed-rate, <0 fixed-delay, 0 one-shot

    protected TimerTask() {}

    @Override
    public abstract void run();

    public boolean cancel() {
        synchronized (gate) {
            boolean wasActive = (phase == QUEUED);
            phase = ABORTED;
            return wasActive;
        }
    }

    public long scheduledExecutionTime() {
        synchronized (gate) {
            return interval < 0 ? dueTime + interval : dueTime - interval;
        }
    }
}
