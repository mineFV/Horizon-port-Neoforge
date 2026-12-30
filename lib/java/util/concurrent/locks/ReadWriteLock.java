package java.util.concurrent.locks;

/** The model of java.util.concurrent.locks.ReadWriteLock. */
public interface ReadWriteLock {
    Lock readLock();

    Lock writeLock();
}
