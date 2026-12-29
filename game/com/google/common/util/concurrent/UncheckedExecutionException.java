package com.google.common.util.concurrent;

/** The stand-in for Guava's UncheckedExecutionException: what a task threw, unchecked. */
public class UncheckedExecutionException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    protected UncheckedExecutionException() {}

    protected UncheckedExecutionException(String message) {
        super(message);
    }

    public UncheckedExecutionException(String message, Throwable cause) {
        super(message, cause);
    }

    public UncheckedExecutionException(Throwable cause) {
        super(cause);
    }
}
