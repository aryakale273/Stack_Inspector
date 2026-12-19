package com.clinware.stack;

/**
 * Snapshot of the stack returned by most endpoints. See README for the JSON contract.
 * Values are strings because JSON numbers lose precision beyond 2^53 in JavaScript clients.
 */
public class StackState {
    public String[] items;
    public int size;
    public String top;
    public String min;

    public static StackState of(MinStack stack) {
        StackState s = new StackState();
        s.items = toStrings(stack.toArray());
        s.size = stack.size();
        s.top = stack.isEmpty() ? null : Long.toString(stack.peek());
        s.min = stack.isEmpty() ? null : Long.toString(stack.min());
        return s;
    }

    private static String[] toStrings(long[] values) {
        String[] strings = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            strings[i] = Long.toString(values[i]);
        }
        return strings;
    }
}
