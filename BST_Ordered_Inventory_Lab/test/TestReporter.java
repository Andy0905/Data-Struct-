package test;

import java.util.ArrayList;
import java.util.List;

final class TestReporter {
    private int passed;
    private final List<String> failures = new ArrayList<>();

    void run(String name, Runnable test) {
        try {
            test.run();
            passed++;
            System.out.println("PASS  " + name);
        } catch (Throwable failure) {
            failures.add(name + " :: " + failure);
            System.out.println("FAIL  " + name + " :: " + failure);
        }
    }

    int finish(String suiteName) {
        System.out.println();
        System.out.println("----------------------------------------------------------------");
        System.out.printf("%s: %d passed, %d failed, %d total%n",
                suiteName, passed, failures.size(), passed + failures.size());
        if (!failures.isEmpty()) {
            System.out.println();
            System.out.println("Failure details:");
            for (String failure : failures) {
                System.out.println("  - " + failure);
            }
            return 1;
        }
        return 0;
    }
}
