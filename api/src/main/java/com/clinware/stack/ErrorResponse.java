package com.clinware.stack;

/** JSON error body. {@code error} is a stable code, {@code message} is for humans. */
public record ErrorResponse(String error, String message) {
}
