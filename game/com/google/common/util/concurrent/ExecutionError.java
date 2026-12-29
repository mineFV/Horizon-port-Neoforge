package com.google.common.util.concurrent;

/** The stand-in for Guava's ExecutionError: the error a task threw. */
public class ExecutionError extends Error {
    private static final long serialVersionUID = 1L;

    protected ExecutionError() {}

    protected ExecutionError(String message) {
        super(message);
    }

    public ExecutionError(String message, Error cause) {
        super(message, cause);
    }

    public ExecutionError(Error cause) {
        super(cause);
    }
}
