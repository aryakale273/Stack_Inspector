package com.clinware.stack;

/** Thrown when a push request does not carry a valid value string. */
public class InvalidValueException extends IllegalArgumentException {

    public InvalidValueException(String message) {
        super(message);
    }
}
