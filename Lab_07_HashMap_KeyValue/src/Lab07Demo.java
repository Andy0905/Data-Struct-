import java.util.HashMap;
import java.util.Map;
import java.util.OptionalDouble;

/**
 * Lab 07 demonstration.
 *
 * Runs the Part A tasks (1-4) and Practice Problems 1-3, printing the
 * observable behaviour used as evidence in the report.
 *
 * Compile:  javac -d out src/*.java test/*.java
 * Run:      java -cp out Lab07Demo
 */
public class Lab07Demo {
    public static void main(String[] args) {
        task1HashMapBasics();
        task2Iteration();
        task3HashMapOfObjects();
        task4ProductInventory();
        practice1StudentDirectory();
        practice2Library();
        practice3FrequencyCounter();
        challengeQuestion();
    }

    private static void task1HashMapBasics() {
        banner("TASK 1 - HashMap basics (grades)");
        Map<String, Double> grades = new HashMap<>();
        grades.put("Alice", 89.5);
        grades.put("Ben", 91.0);
        grades.put("Carla", 85.5);

        System.out.println("After put():        " + grades);
        System.out.println("get(\"Ben\"):          " + grades.get("Ben"));
        System.out.println("containsKey(\"Alice\"): " + grades.containsKey("Alice"));
        System.out.println("containsKey(\"Dan\"):   " + grades.containsKey("Dan"));
        System.out.println("remove(\"Carla\"):      " + grades.remove("Carla"));
        System.out.println("After remove():     " + grades);
        System.out.println("get(\"Carla\") after remove: " + grades.get("Carla"));
    }

    private static void task2Iteration() {
        banner("TASK 2 - Iteration with entrySet()");
        Map<String, Double> grades = new HashMap<>();
        grades.put("Alice", 89.5);
        grades.put("Ben", 91.0);
        grades.put("Carla", 85.5);

        double total = 0.0;
        for (Map.Entry<String, Double> entry : grades.entrySet()) {
            System.out.printf("%s: %.1f%n", entry.getKey(), entry.getValue());
            total += entry.getValue();
        }
        System.out.printf("Average: %.2f%n", total / grades.size());
        System.out.println("keySet(): " + grades.keySet());
        System.out.println("values(): " + grades.values());
    }

    private static void task3HashMapOfObjects() {
        banner("TASK 3 - HashMap of Student objects");
        StudentDirectory directory = new StudentDirectory();
        directory.addStudent(new Student("2025-001", "Alice", 89.5));
        directory.addStudent(new Student("2025-002", "Ben", 91.0));
        directory.addStudent(new Student("2025-003", "Carla", 85.5));

        System.out.println("Duplicate 2025-001 accepted? "
                + directory.addStudent(new Student("2025-001", "Impostor", 50.0)));

        directory.updateGrade("2025-002", 94.0);
        System.out.println("Retrieved 2025-002: " + directory.findById("2025-002"));
        System.out.println("Case/space-insensitive lookup: " + directory.findById(" 2025-002 "));

        directory.displayAll();
        System.out.println("Snapshot keys: " + directory.snapshot().keySet());
        OptionalDouble average = directory.averageGrade();
        System.out.printf("Average grade: %.2f%n", average.orElse(0.0));
        System.out.println("Top student: " + directory.topStudents(1).get(0));
    }

    private static void task4ProductInventory() {
        banner("TASK 4 - Mini application: product inventory");
        ProductInventory inventory = new ProductInventory();
        inventory.addProduct("P-100", 12);
        inventory.addProduct("P-200", 5);
        inventory.addProduct("P-300", 0);

        System.out.println("Duplicate P-100 accepted? " + inventory.addProduct("P-100", 99));
        System.out.println("Restock P-200 by 10: " + inventory.adjustStock("P-200", 10));
        System.out.println("Sell 3 of P-100:    " + inventory.adjustStock("P-100", -3));
        System.out.println("P-200 quantity: " + inventory.quantityOf("P-200"));

        try {
            inventory.adjustStock("P-200", -1000);
        } catch (IllegalArgumentException ex) {
            System.out.println("Rejected oversell: " + ex.getMessage());
        }

        inventory.displayAll();
        System.out.println("Total units: " + inventory.totalUnits());
        System.out.println("Remove P-300: " + inventory.removeProduct("P-300"));
        System.out.println("P-300 after remove: " + inventory.quantityOf("P-300"));
    }

    private static void practice1StudentDirectory() {
        banner("PRACTICE 1 - Student directory (5 records)");
        StudentDirectory directory = new StudentDirectory();
        directory.addStudent(new Student("2025-001", "Alice", 89.5));
        directory.addStudent(new Student("2025-002", "Ben", 91.0));
        directory.addStudent(new Student("2025-003", "Carla", 85.5));
        directory.addStudent(new Student("2025-004", "Dan", 78.0));
        directory.addStudent(new Student("2025-005", "Eve", 95.5));

        System.out.println("Record 2025-004: " + directory.findById("2025-004"));
        System.out.println("Update 2025-004: " + directory.updateGrade("2025-004", 82.25));
        System.out.println("Record after update: " + directory.findById("2025-004"));
        System.out.printf("Average: %.2f%n", directory.averageGrade().orElse(0.0));
        System.out.println("Top 3:");
        for (Student student : directory.topStudents(3)) {
            System.out.println("  " + student);
        }
    }

    private static void practice2Library() {
        banner("PRACTICE 2 - Library book tracker");
        Library library = new Library();
        library.addBook("Clean Code", 2);
        library.addBook("Effective Java", 1);
        System.out.println("Borrow Clean Code:  " + library.borrow("Clean Code"));
        System.out.println("Borrow Clean Code:  " + library.borrow("Clean Code"));
        System.out.println("Borrow extra copy:  " + library.borrow("Clean Code"));
        System.out.println("Copies available:   " + library.copiesOf("Clean Code"));
        System.out.println("Return Clean Code:  " + library.returnCopy("Clean Code"));
        System.out.println("Copies available:   " + library.copiesOf("Clean Code"));
        System.out.println("Remove missing book: " + library.removeBook("Unknown"));
        System.out.println("Snapshot: " + library.snapshot());
    }

    private static void practice3FrequencyCounter() {
        banner("PRACTICE 3 - Frequency counter");
        String sentence = "Hello, World!";
        Map<Character, Integer> counts = FrequencyCounter.letterFrequency(sentence);
        System.out.println("Input: \"" + sentence + "\"");
        System.out.println("Alphabetical: " + FrequencyCounter.formatAlphabetical(counts));
        System.out.println("By count:     " + FrequencyCounter.formatByCount(counts));

        String repeated = "AABBBCCCC";
        System.out.println("Input: \"" + repeated + "\"");
        System.out.println("Output: " + FrequencyCounter.formatAlphabetical(
                FrequencyCounter.letterFrequency(repeated)));
    }

    private static void challengeQuestion() {
        banner("CHALLENGE QUESTION - Two keys, one hash code");
        System.out.println("HashMap computes index = (n - 1) & hash(key) and finds two entries");
        System.out.println("in the same bucket. The entries are kept in a chain and equals()");
        System.out.println("selects the exact key; put() with an equal key replaces the value.");
        System.out.println("Since Java 8 a long chain (>= 8 entries) can become a red-black tree.");
        System.out.println("That gives O(log n) only when keys are Comparable (or hashes differ);");
        System.out.println("non-Comparable keys sharing one hash can still degrade to O(n).");
    }

    private static void banner(String title) {
        System.out.println();
        System.out.println("============================================================");
        System.out.println(title);
        System.out.println("============================================================");
    }
}
