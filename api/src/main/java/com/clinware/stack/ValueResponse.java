package com.clinware.stack;

/** Response body for GET /api/stack/peek and GET /api/stack/min. */
public record ValueResponse(String value) {

    public static ValueResponse of(long value) {
        return new ValueResponse(Long.toString(value));
    }
}
