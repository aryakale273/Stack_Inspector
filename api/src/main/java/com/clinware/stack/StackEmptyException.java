package com.clinware.stack;

/** Thrown when an operation needs at least one value but the stack is empty. */
public class StackEmptyException extends IllegalStateException {

    public StackEmptyException(String message) {
        super(message);
    }
}
