package com.clinware.stack;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MinStackEdgeCaseTest {

    @Test
    void readingAnEmptyStackThrowsAndLeavesItUsable() {
        MinStack s = new MinStack();
        assertThrows(StackEmptyException.class, s::pop);
        assertThrows(StackEmptyException.class, s::peek);
        assertThrows(StackEmptyException.class, s::min);
        assertEquals(0, s.size());

        s.push(1);
        assertEquals(1, s.pop());
        assertThrows(StackEmptyException.class, s::pop);
        assertEquals(0, s.size());
    }

    @Test
    void duplicateMinimumSurvivesPoppingOneCopy() {
        MinStack s = new MinStack();
        s.push(2);
        s.push(2);
        s.pop();
        assertEquals(2, s.min());
    }

    @Test
    void handlesBothEndsOfTheLongRange() {
        MinStack s = new MinStack();
        s.push(Long.MAX_VALUE);
        assertEquals(Long.MAX_VALUE, s.min());
        s.push(Long.MIN_VALUE);
        assertEquals(Long.MIN_VALUE, s.min());
        assertEquals(Long.MIN_VALUE, s.pop());
        assertEquals(Long.MAX_VALUE, s.min());
    }

    @Test
    void minIsNotAffectedByValuesFromBeforeTheStackWasEmptied() {
        MinStack s = new MinStack();
        s.push(-100);
        s.pop();
        s.push(7);
        assertEquals(7, s.min());
    }

    @Test
    void toArrayIsBottomFirstAndIndependentOfTheStack() {
        MinStack s = new MinStack();
        assertArrayEquals(new long[0], s.toArray());
        s.push(5);
        s.push(2);
        s.push(8);

        long[] copy = s.toArray();
        assertArrayEquals(new long[]{5, 2, 8}, copy);
        copy[2] = 99;
        assertEquals(8, s.peek());
    }

    @Test
    void clearEmptiesTheStackAndItCanBeReused() {
        MinStack s = new MinStack();
        for (int i = 0; i < 1_000; i++) {
            s.push(-i);
        }
        s.clear();
        assertTrue(s.isEmpty());
        assertEquals(0, s.toArray().length);
        s.push(3);
        assertEquals(3, s.min());
    }

    @Test
    void matchesANaiveModelWhileGrowingFarPastTheInitialCapacity() {
        int count = 100_000;
        long[] expectedValues = new long[count];
        long[] expectedMins = new long[count];
        Random random = new Random(42);
        MinStack s = new MinStack();

        for (int i = 0; i < count; i++) {
            long value = random.nextLong();
            expectedValues[i] = value;
            expectedMins[i] = i == 0 ? value : Math.min(expectedMins[i - 1], value);
            s.push(value);
        }

        assertEquals(count, s.size());
        assertArrayEquals(expectedValues, s.toArray());
        for (int i = count - 1; i >= 0; i--) {
            assertFalse(s.isEmpty());
            assertEquals(expectedMins[i], s.min());
            assertEquals(expectedValues[i], s.pop());
        }
        assertTrue(s.isEmpty());
    }
}
