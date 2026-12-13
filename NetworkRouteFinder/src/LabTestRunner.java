import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Dependency-free test runner (no JUnit, no build tool).
 *
 * <p>Discovers every public zero-argument method named {@code test*} in
 * {@link GraphTests}, runs each one in a fresh instance, and prints PASS/FAIL with
 * a stack-trace summary for the first failure of a test.
 *
 * <p>Usage:
 * <pre>
 *   java -cp out LabTestRunner            # run all tests
 *   java -cp out LabTestRunner Cycle      # run tests whose name contains "Cycle"
 * </pre>
 * Exit code is 0 only when every selected test passes.
 */
public final class LabTestRunner {

    public static void main(String[] args) throws Exception {
        String filter = args.length > 0 ? args[0] : "";

        List<Method> tests = new ArrayList<>();
        for (Method method : GraphTests.class.getDeclaredMethods()) {
            if (method.getName().startsWith("test")
                    && method.getParameterCount() == 0
                    && method.getReturnType() == void.class
                    && method.getName().contains(filter)) {
                tests.add(method);
            }
        }
        tests.sort(Comparator.comparing(Method::getName));

        System.out.println("Lab 2 - Network Route Finder | dependency-free test runner");
        System.out.println("Test class: GraphTests | filter: \"" + filter + "\" | tests found: " + tests.size());
        System.out.println("--------------------------------------------------------------------------");

        if (tests.isEmpty()) {
            System.out.println("No tests matched the filter.");
            System.exit(1);
        }

        int passed = 0;
        List<String> failures = new ArrayList<>();
        long suiteStart = System.nanoTime();

        for (Method test : tests) {
            Object instance = GraphTests.class.getDeclaredConstructor().newInstance();
            long start = System.nanoTime();
            try {
                test.invoke(instance);
                long millis = (System.nanoTime() - start) / 1_000_000;
                passed++;
                System.out.printf("PASS  %-58s %3d ms%n", test.getName(), millis);
            } catch (InvocationTargetException wrapped) {
                Throwable cause = wrapped.getCause();
                failures.add(test.getName());
                long millis = (System.nanoTime() - start) / 1_000_000;
                System.out.printf("FAIL  %-58s %3d ms%n", test.getName(), millis);
                System.out.println("      " + cause.getClass().getSimpleName() + ": " + cause.getMessage());
                StackTraceElement[] trace = cause.getStackTrace();
                if (trace.length > 0) {
                    System.out.println("      at " + trace[0]);
                }
                System.out.println();
            }
        }

        long totalMillis = (System.nanoTime() - suiteStart) / 1_000_000;
        System.out.println("--------------------------------------------------------------------------");
        System.out.printf("Result: %d passed, %d failed, %d total (%d ms)%n",
                passed, failures.size(), tests.size(), totalMillis);
        if (!failures.isEmpty()) {
            System.out.println("Failed: " + failures);
            System.exit(1);
        }
        System.out.println("All selected tests passed.");
    }
}
