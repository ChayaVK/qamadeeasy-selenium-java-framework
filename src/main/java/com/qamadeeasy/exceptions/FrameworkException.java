package com.qamadeeasy.exceptions;

/** Thrown when the framework itself is set up wrongly: missing config, unknown browser, bad test data. */
public class FrameworkException extends RuntimeException {

    public FrameworkException(String message) {
        super(message);
    }

    public FrameworkException(String message, Throwable cause) {
        super(message, cause);
    }
}
