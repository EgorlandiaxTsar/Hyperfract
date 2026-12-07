package com.egorgoncharov.hyperfract.exception;

public class DIException extends Exception {
    public DIException(String message) {
        super(message);
    }

    public DIException(String message, Exception e) {
        super(message, e);
    }
}
