package test;

import java.util.Objects;

final class TestSupport {
    private TestSupport() {
    }

    static void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " (expected <" + expected + ">, actual <" + actual + ">)");
        }
    }

    static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
    }

    static void assertNull(Object actual, String message) {
        if (actual != null) {
            throw new AssertionError(message + " (expected null, actual <" + actual + ">)");
        }
    }

    static void assertNotNull(Object actual, String message) {
        if (actual == null) {
            throw new AssertionError(message + " (expected non-null)");
        }
    }

    static void assertThrows(Class<? extends Throwable> expectedType, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable thrown) {
            if (expectedType.isInstance(thrown)) {
                return;
            }
            throw new AssertionError(message + " (expected " + expectedType.getSimpleName()
                    + ", got " + thrown.getClass().getSimpleName() + ": " + thrown.getMessage() + ")", thrown);
        }
        throw new AssertionError(message + " (expected " + expectedType.getSimpleName()
                + " but nothing was thrown)");
    }
}
