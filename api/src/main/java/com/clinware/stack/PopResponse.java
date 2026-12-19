package com.clinware.stack;

/** Response body for POST /api/stack/pop. */
public record PopResponse(String popped, StackState state) {
}
