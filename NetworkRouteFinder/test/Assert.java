/**
 * Minimal assertion helpers so the lab stays dependency-free (no JUnit needed).
 */
public class Assert {

    protected Assert() {
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
    }

    public static void assertEquals(Object expected, Object actual, String message) {
        if (!java.util.Objects.equals(expected, actual)) {
            throw new AssertionError(message + " — expected <" + expected + "> but was <" + actual + ">");
        }
    }

    public static void assertNotEquals(Object unexpected, Object actual, String message) {
        if (java.util.Objects.equals(unexpected, actual)) {
            throw new AssertionError(message + " — value must not be <" + unexpected + ">");
        }
    }

    public static void assertNull(Object actual, String message) {
        if (actual != null) {
            throw new AssertionError(message + " — expected null but was <" + actual + ">");
        }
    }

    public static void assertNotNull(Object actual, String message) {
        if (actual == null) {
            throw new AssertionError(message + " — expected a value but was null");
        }
    }

    public static void assertEmpty(java.util.List<?> actual, String message) {
        assertTrue(actual.isEmpty(), message + " — expected an empty list but was " + actual);
    }

    public static <T extends Throwable> T assertThrows(Class<T> expectedType, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable thrown) {
            if (expectedType.isInstance(thrown)) {
                return expectedType.cast(thrown);
            }
            throw new AssertionError(message + " — threw " + thrown.getClass().getSimpleName()
                    + " instead of " + expectedType.getSimpleName(), thrown);
        }
        throw new AssertionError(message + " — nothing was thrown");
    }
}
