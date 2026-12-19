package com.clinware.stack;

/**
 * A stack of signed 64-bit integers that can also report its minimum.
 *
 * <p>Backed by two plain arrays of equal length. {@code values[i]} is the i-th
 * value from the bottom and {@code mins[i]} is the smallest of
 * {@code values[0..i]}, so the current minimum is always {@code mins[size - 1]}
 * and popping restores the previous one without any searching.
 *
 * <p>push is amortised O(1) because the arrays double when full; pop, peek, min,
 * size and clear are O(1).
 *
 * <p>Not thread-safe: callers that share an instance must synchronise on it.
 */
public class MinStack {

    private static final int INITIAL_CAPACITY = 16;

    /** Largest array length that common JVMs will allocate. */
    private static final int MAX_CAPACITY = Integer.MAX_VALUE - 8;

    private long[] values = new long[INITIAL_CAPACITY];
    private long[] mins = new long[INITIAL_CAPACITY];
    private int size;

    /** Pushes a value onto the top of the stack. */
    public void push(long value) {
        if (size == values.length) {
            grow();
        }
        values[size] = value;
        mins[size] = size == 0 ? value : Math.min(value, mins[size - 1]);
        size++;
    }

    /**
     * Removes and returns the top value.
     *
     * @throws StackEmptyException if the stack is empty
     */
    public long pop() {
        requireNotEmpty("pop");
        size--;
        return values[size];
    }

    /**
     * Returns the top value without removing it.
     *
     * @throws StackEmptyException if the stack is empty
     */
    public long peek() {
        requireNotEmpty("peek");
        return values[size - 1];
    }

    /**
     * Returns the smallest value currently in the stack. O(1).
     *
     * @throws StackEmptyException if the stack is empty
     */
    public long min() {
        requireNotEmpty("read the minimum");
        return mins[size - 1];
    }

    /** Number of values in the stack. */
    public int size() {
        return size;
    }

    /** True when the stack holds no values. */
    public boolean isEmpty() {
        return size == 0;
    }

    /** Removes every value and releases the memory a large stack was using. */
    public void clear() {
        values = new long[INITIAL_CAPACITY];
        mins = new long[INITIAL_CAPACITY];
        size = 0;
    }

    /** Copy of the values, index 0 = bottom, last index = top. O(n). */
    public long[] toArray() {
        return copy(values, size);
    }

    private void grow() {
        if (values.length == MAX_CAPACITY) {
            throw new OutOfMemoryError("Stack cannot hold more than " + MAX_CAPACITY + " values");
        }
        // Compare before doubling so the new capacity cannot overflow an int.
        int capacity = values.length > MAX_CAPACITY / 2 ? MAX_CAPACITY : values.length * 2;
        // Allocate both before assigning either, so a failed allocation leaves the stack intact.
        long[] newValues = copy(values, capacity);
        long[] newMins = copy(mins, capacity);
        values = newValues;
        mins = newMins;
    }

    private long[] copy(long[] source, int length) {
        long[] target = new long[length];
        System.arraycopy(source, 0, target, 0, size);
        return target;
    }

    private void requireNotEmpty(String operation) {
        if (size == 0) {
            throw new StackEmptyException("Cannot " + operation + ": the stack is empty");
        }
    }
}
