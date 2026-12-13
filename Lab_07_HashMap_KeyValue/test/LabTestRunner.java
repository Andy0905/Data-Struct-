import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lab 07 acceptance tests. Plain Java, no JUnit.
 *
 * Covers the required matrix: empty map, duplicate key, missing key,
 * record update, removal, and repeated characters, plus validation,
 * snapshot safety, inventory, and library behaviour.
 *
 * Compile: javac -d out src/*.java test/*.java
 * Run:     java -ea -cp out LabTestRunner
 */
public class LabTestRunner {
    private static int passed = 0;
    private static int failed = 0;
    private static final List<String> failureLog = new ArrayList<>();

    public static void main(String[] args) {
        boolean assertionsEnabled = false;
        assert assertionsEnabled = true;
        if (!assertionsEnabled) {
            System.out.println("ERROR: assertions are disabled. Run with: java -ea -cp out LabTestRunner");
            System.exit(2);
        }

        System.out.println("Lab 07 - HashMap and Key-Value Structures");
        System.out.println("Acceptance test runner (assertions enabled)");

        run("Empty map", LabTestRunner::testEmptyDirectory);
        run("Add and retrieve", LabTestRunner::testAddAndRetrieve);
        run("Duplicate key", LabTestRunner::testDuplicateKey);
        run("Missing key", LabTestRunner::testMissingKey);
        run("Record update", LabTestRunner::testUpdate);
        run("Removal", LabTestRunner::testRemoval);
        run("Snapshot safety", LabTestRunner::testSnapshotSafety);
        run("Validation", LabTestRunner::testValidation);
        run("Frequency counter", LabTestRunner::testFrequencyCounter);
        run("Product inventory", LabTestRunner::testInventory);
        run("Library tracker", LabTestRunner::testLibrary);

        System.out.println();
        System.out.printf("RESULT: %d passed, %d failed%n", passed, failed);
        if (failed > 0) {
            System.out.println("Failures:");
            for (String failure : failureLog) {
                System.out.println("  - " + failure);
            }
            System.exit(1);
        }
        System.out.println("All acceptance tests passed.");
    }

    private static void testEmptyDirectory() {
        section("Empty map");
        StudentDirectory directory = new StudentDirectory();

        checkEquals("size is zero", 0, directory.size());
        check("isEmpty is true", directory.isEmpty());
        checkEquals("missing lookup returns null", null, directory.findById("2025-999"));
        checkEquals("null lookup returns null", null, directory.findById(null));
        checkEquals("blank lookup returns null", null, directory.findById("   "));
        check("contains is false", !directory.contains("2025-999"));
        check("student list is empty", directory.getStudents().isEmpty());
        check("id list is empty", directory.getIds().isEmpty());
        check("snapshot is empty", directory.snapshot().isEmpty());
        check("average is empty", directory.averageGrade().isEmpty());
        check("update on empty returns false", !directory.updateGrade("2025-999", 80.0));
        check("remove on empty returns false", !directory.removeById("2025-999"));
        check("top(0) is empty", directory.topStudents(0).isEmpty());
    }

    private static void testAddAndRetrieve() {
        section("Add and retrieve");
        StudentDirectory directory = new StudentDirectory();

        check("first add succeeds", directory.addStudent(new Student("2025-001", "Alice", 89.5)));
        checkEquals("size after first add", 1, directory.size());
        check("directory is no longer empty", !directory.isEmpty());

        check("second add succeeds", directory.addStudent(new Student("2025-002", "Ben", 91.0)));

        Student found = directory.findById("2025-002");
        check("record is found", found != null);
        checkEquals("name is correct", "Ben", found == null ? null : found.getName());
        checkEquals("grade is correct", 91.0, found == null ? -1.0 : found.getGrade(), 0.0001);
        checkEquals("lookup ignores case and spaces", "Ben", nameOf(directory, "  2025-002  "));
        checkEquals("wrong ID returns null", null, directory.findById("2025-003"));

        checkEquals("student list is in ID order", "2025-001,2025-002", idsOf(directory));
        check("snapshot has both keys", directory.snapshot().containsKey("2025-001")
                && directory.snapshot().containsKey("2025-002"));
    }

    private static void testDuplicateKey() {
        section("Duplicate key");
        StudentDirectory directory = new StudentDirectory();
        directory.addStudent(new Student("S-1", "Alice", 90.0));

        check("duplicate ID is rejected", !directory.addStudent(new Student("S-1", "Impostor", 50.0)));
        checkEquals("size unchanged after duplicate", 1, directory.size());
        checkEquals("original name is preserved", "Alice", nameOf(directory, "S-1"));
        checkEquals("original grade is preserved", 90.0, gradeOf(directory, "S-1"), 0.0001);

        check("lower-case duplicate is rejected",
                !directory.addStudent(new Student("s-1", "Impostor", 50.0)));
        check("space-padded duplicate is rejected",
                !directory.addStudent(new Student("  S-1 ", "Impostor", 50.0)));
        checkEquals("still only one record", 1, directory.size());
        checkEquals("snapshot still has one record after rejection", 1, directory.snapshot().size());

        check("different ID is accepted", directory.addStudent(new Student("S-2", "Ben", 85.0)));
    }

    private static void testMissingKey() {
        section("Missing key");
        StudentDirectory directory = new StudentDirectory();
        directory.addStudent(new Student("2025-001", "Alice", 90.0));

        checkEquals("absent lookup returns null", null, directory.findById("2025-404"));
        check("contains is false", !directory.contains("2025-404"));
        check("update reports false", !directory.updateGrade("2025-404", 95.0));
        checkEquals("failed update did not add a record", 1, directory.size());
        check("remove reports false", !directory.removeById("2025-404"));
        checkEquals("failed remove did not change size", 1, directory.size());
        checkEquals("existing record is untouched", "Alice", nameOf(directory, "2025-001"));
    }

    private static void testUpdate() {
        section("Record update");
        StudentDirectory directory = new StudentDirectory();
        Student original = new Student("2025-001", "Alice", 90.0);
        directory.addStudent(original);
        directory.addStudent(new Student("2025-002", "Ben", 80.0));
        Map<String, Student> beforeUpdate = directory.snapshot();

        check("existing ID updates", directory.updateGrade("2025-001", 75.5));
        Student updated = directory.findById("2025-001");
        checkEquals("new grade is stored", 75.5, updated == null ? -1.0 : updated.getGrade(), 0.0001);
        checkEquals("name is preserved", "Alice", updated == null ? null : updated.getName());
        checkEquals("ID is preserved", "2025-001", updated == null ? null : updated.getId());
        checkEquals("snapshot taken before update keeps old grade", 90.0,
                beforeUpdate.get("2025-001").getGrade(), 0.0001);
        checkEquals("caller's old object is unchanged", 90.0, original.getGrade(), 0.0001);
        check("update ignores case and spaces", directory.updateGrade("  2025-001  ", 88.0));
        checkEquals("second update is stored", 88.0, gradeOf(directory, "2025-001"), 0.0001);

        check("lower boundary 0 is accepted", directory.updateGrade("2025-001", 0.0));
        check("upper boundary 100 is accepted", directory.updateGrade("2025-001", 100.0));

        checkThrows("grade below 0 is rejected", IllegalArgumentException.class,
                () -> directory.updateGrade("2025-001", -0.1));
        checkThrows("grade above 100 is rejected", IllegalArgumentException.class,
                () -> directory.updateGrade("2025-001", 100.1));
        checkThrows("NaN grade is rejected", IllegalArgumentException.class,
                () -> directory.updateGrade("2025-001", Double.NaN));
        checkThrows("infinite grade is rejected", IllegalArgumentException.class,
                () -> directory.updateGrade("2025-001", Double.POSITIVE_INFINITY));
        checkEquals("failed updates leave grade unchanged", 100.0,
                gradeOf(directory, "2025-001"), 0.0001);

        checkEquals("other record is untouched", 80.0, gradeOf(directory, "2025-002"), 0.0001);
        checkEquals("average uses updated grades", 90.0, directory.averageGrade().orElse(-1), 0.0001);
        List<Student> top = directory.topStudents(1);
        checkEquals("top student is correct", "2025-001", top.isEmpty() ? null : top.get(0).getId());
    }

    private static void testRemoval() {
        section("Removal");
        StudentDirectory directory = new StudentDirectory();
        directory.addStudent(new Student("2025-001", "Alice", 90.0));
        directory.addStudent(new Student("2025-002", "Ben", 80.0));

        check("existing ID is removed", directory.removeById(" 2025-001 "));
        checkEquals("size after remove", 1, directory.size());
        checkEquals("removed record cannot be found", null, directory.findById("2025-001"));
        check("removing the same ID twice returns false", !directory.removeById("2025-001"));
        check("null ID returns false", !directory.removeById(null));
        check("blank ID returns false", !directory.removeById("   "));
        checkEquals("other record is untouched", "Ben", nameOf(directory, "2025-002"));

        check("last record is removed", directory.removeById("2025-002"));
        check("directory is empty again", directory.isEmpty());
        check("removed record is not contained", !directory.contains("2025-002"));
        check("id list is empty after removals", directory.getIds().isEmpty());
    }

    private static void testSnapshotSafety() {
        section("Snapshot safety");
        StudentDirectory directory = new StudentDirectory();
        directory.addStudent(new Student("2025-001", "Alice", 90.0));
        directory.addStudent(new Student("2025-002", "Ben", 80.0));

        Map<String, Student> snapshot = directory.snapshot();
        checkEquals("snapshot starts with both records", 2, snapshot.size());
        Student snapAlice = snapshot.get("2025-001");
        checkEquals("snapshot is keyed by ID", "Alice",
                snapAlice == null ? null : snapAlice.getName());

        directory.addStudent(new Student("2025-003", "Cara", 88.0));
        checkEquals("snapshot is not a live view", 2, snapshot.size());
        checkEquals("live directory has the new record", 3, directory.size());

        directory.updateGrade("2025-001", 10.0);
        Student snapAliceAfter = snapshot.get("2025-001");
        checkEquals("snapshot value is unchanged by a later update", 90.0,
                snapAliceAfter == null ? -1.0 : snapAliceAfter.getGrade(), 0.0001);
        checkEquals("live value shows the update", 10.0,
                gradeOf(directory, "2025-001"), 0.0001);

        checkThrows("snapshot cannot be modified", UnsupportedOperationException.class,
                () -> snapshot.put("X", new Student("X", "X", 1.0)));
        checkThrows("snapshot entries cannot be removed", UnsupportedOperationException.class,
                () -> snapshot.remove("2025-001"));
        checkThrows("snapshot entry values cannot be replaced", UnsupportedOperationException.class,
                () -> snapshot.entrySet().iterator().next().setValue(new Student("X", "X", 1.0)));
        checkThrows("snapshot key set cannot remove", UnsupportedOperationException.class,
                () -> snapshot.keySet().remove("2025-001"));
        checkThrows("student list is read-only", UnsupportedOperationException.class,
                () -> directory.getStudents().clear());
        checkThrows("id list is read-only", UnsupportedOperationException.class,
                () -> directory.getIds().clear());
        checkThrows("top list is read-only", UnsupportedOperationException.class,
                () -> directory.topStudents(1).clear());

        List<Student> listBefore = directory.getStudents();
        List<String> idsBefore = directory.getIds();
        List<Student> topBefore = directory.topStudents(2);
        directory.addStudent(new Student("2025-004", "Dana", 99.0));
        checkEquals("student list is a copy", 3, listBefore.size());
        checkEquals("id list is a copy", 3, idsBefore.size());
        checkEquals("top list is a copy", 2, topBefore.size());
        check("top copy does not gain the new record", !idsIn(topBefore).contains("2025-004"));
        checkEquals("live directory still grows", 4, directory.size());

        StudentDirectory lowercase = new StudentDirectory();
        lowercase.addStudent(new Student("s-77", "Zoe", 80.0));
        check("snapshot uses the canonical key", lowercase.snapshot().containsKey("S-77"));
        check("snapshot has no original-case key", !lowercase.snapshot().containsKey("s-77"));
        checkEquals("record keeps its original ID spelling", "s-77",
                lowercase.findById("S-77").getId());
    }

    private static void testValidation() {
        section("Validation");
        checkThrows("null ID is rejected", IllegalArgumentException.class,
                () -> new Student(null, "Alice", 90.0));
        checkThrows("blank ID is rejected", IllegalArgumentException.class,
                () -> new Student("   ", "Alice", 90.0));
        checkThrows("null name is rejected", IllegalArgumentException.class,
                () -> new Student("2025-001", null, 90.0));
        checkThrows("blank name is rejected", IllegalArgumentException.class,
                () -> new Student("2025-001", "  ", 90.0));
        checkThrows("negative grade is rejected", IllegalArgumentException.class,
                () -> new Student("2025-001", "Alice", -1.0));
        checkThrows("grade above 100 is rejected", IllegalArgumentException.class,
                () -> new Student("2025-001", "Alice", 100.5));
        checkThrows("null student is rejected by addStudent", IllegalArgumentException.class,
                () -> new StudentDirectory().addStudent(null));
        checkThrows("negative top limit is rejected", IllegalArgumentException.class,
                () -> new StudentDirectory().topStudents(-1));

        Student padded = new Student("  2025-009  ", "  Ana  ", 90.0);
        checkEquals("ID is trimmed", "2025-009", padded.getId());
        checkEquals("name is trimmed", "Ana", padded.getName());
    }

    private static void testFrequencyCounter() {
        section("Frequency counter (repeated characters)");
        Map<Character, Integer> hello = FrequencyCounter.letterFrequency("Hello, World!");
        checkEquals("letter counts are correct", counts(
                'H', 1, 'E', 1, 'L', 3, 'O', 2, 'W', 1, 'R', 1, 'D', 1), hello);
        checkEquals("case is ignored", counts('A', 2, 'Z', 2),
                FrequencyCounter.letterFrequency("aAzZ!"));
        checkEquals("digits and punctuation are ignored", counts('A', 1, 'B', 1, 'C', 1),
                FrequencyCounter.letterFrequency("a1 b2! c3?"));
        checkEquals("repeated character accumulates", counts('A', 4),
                FrequencyCounter.letterFrequency("AAAA"));
        checkEquals("single letter", counts('Q', 1), FrequencyCounter.letterFrequency("q"));
        check("empty input gives empty map", FrequencyCounter.letterFrequency("").isEmpty());
        check("only punctuation gives empty map", FrequencyCounter.letterFrequency("123 !!!").isEmpty());
        checkThrows("null text is rejected", IllegalArgumentException.class,
                () -> FrequencyCounter.letterFrequency(null));

        Map<Character, Integer> repeated = FrequencyCounter.letterFrequency("AABBBCCCC");
        checkEquals("alphabetical format", "A=2, B=3, C=4",
                FrequencyCounter.formatAlphabetical(repeated));
        checkEquals("count format", "C=4, B=3, A=2",
                FrequencyCounter.formatByCount(repeated));

        List<Map.Entry<Character, Integer>> sorted = FrequencyCounter.sortedByCount(repeated);
        checkEquals("most frequent letter first", 'C', sorted.get(0).getKey());
        checkEquals("most frequent count", 4, sorted.get(0).getValue());
        checkEquals("least frequent letter last", 'A', sorted.get(sorted.size() - 1).getKey());
        checkEquals("full count order", "C,B,A", keysOf(sorted));

        List<Map.Entry<Character, Integer>> tie = FrequencyCounter.sortedByCount(
                FrequencyCounter.letterFrequency("BA"));
        checkEquals("equal counts are ordered A-Z", "A,B", keysOf(tie));
        checkEquals("tie first count", 1, tie.get(0).getValue());
        checkEquals("tie second count", 1, tie.get(1).getValue());

        checkThrows("sorted view source cannot be null", IllegalArgumentException.class,
                () -> FrequencyCounter.sortedByCount(null));
        checkThrows("format source cannot be null", IllegalArgumentException.class,
                () -> FrequencyCounter.formatAlphabetical(null));
    }

    private static void testInventory() {
        section("Product inventory");
        ProductInventory inventory = new ProductInventory();

        check("new product is added", inventory.addProduct("P-100", 5));
        check("duplicate product is rejected", !inventory.addProduct("P-100", 99));
        checkEquals("initial quantity", 5, inventory.quantityOf("P-100"));
        check("zero-stock product is allowed", inventory.addProduct("P-200", 0));

        check("stock can decrease", inventory.adjustStock("P-100", -2));
        checkEquals("quantity after decrease", 3, inventory.quantityOf("P-100"));
        check("stock can increase", inventory.adjustStock("P-100", 4));
        checkEquals("quantity after increase", 7, inventory.quantityOf("P-100"));
        check("missing product cannot be adjusted", !inventory.adjustStock("P-404", 1));
        checkThrows("oversell is rejected", IllegalArgumentException.class,
                () -> inventory.adjustStock("P-100", -100));
        checkEquals("failed oversell leaves stock unchanged", 7, inventory.quantityOf("P-100"));

        check("stock can be set", inventory.setStock("P-200", 10));
        checkEquals("set quantity", 10, inventory.quantityOf("P-200"));
        check("missing product cannot be set", !inventory.setStock("P-404", 1));
        checkEquals("total units", 17, inventory.totalUnits());

        checkThrows("negative initial quantity is rejected", IllegalArgumentException.class,
                () -> inventory.addProduct("P-300", -1));
        checkThrows("blank product code is rejected", IllegalArgumentException.class,
                () -> inventory.addProduct("   ", 1));

        check("product is removed", inventory.removeProduct("P-200"));
        checkEquals("removed product has no quantity", null, inventory.quantityOf("P-200"));
        check("removing twice returns false", !inventory.removeProduct("P-200"));
        checkThrows("snapshot cannot be modified", UnsupportedOperationException.class,
                () -> inventory.snapshot().put("HACK", 1));
        checkEquals("lookup ignores case and spaces", 7, inventory.quantityOf(" p-100 "));
    }

    private static void testLibrary() {
        section("Library book tracker");
        Library library = new Library();
        library.addBook("Clean Code", 2);
        check("duplicate title is rejected", !library.addBook("Clean Code", 5));
        checkEquals("initial copies", 2, library.copiesOf("Clean Code"));

        check("first borrow succeeds", library.borrow("Clean Code"));
        check("second borrow succeeds", library.borrow("Clean Code"));
        check("borrow at zero copies fails", !library.borrow("Clean Code"));
        checkEquals("no copies left", 0, library.copiesOf("Clean Code"));

        check("return succeeds", library.returnCopy("Clean Code"));
        checkEquals("one copy available", 1, library.copiesOf("Clean Code"));
        check("returning an unknown title fails", !library.returnCopy("Unknown"));
        check("borrowing an unknown title fails", !library.borrow("Unknown"));

        check("book is removed", library.removeBook("Clean Code"));
        checkEquals("removed title has no copies", null, library.copiesOf("Clean Code"));
        check("removing twice returns false", !library.removeBook("Clean Code"));
        checkThrows("negative copy count is rejected", IllegalArgumentException.class,
                () -> library.addBook("Bad Book", -1));
        checkThrows("blank title is rejected", IllegalArgumentException.class,
                () -> library.addBook("   ", 1));
    }

    private static void run(String section, Runnable test) {
        try {
            test.run();
        } catch (RuntimeException | AssertionError ex) {
            failed++;
            String message = section + " threw " + ex.getClass().getSimpleName() + ": " + ex.getMessage();
            failureLog.add(message);
            System.out.println("FAIL  " + message);
        }
    }

    private static String nameOf(StudentDirectory directory, String id) {
        Student student = directory.findById(id);
        return student == null ? null : student.getName();
    }

    private static double gradeOf(StudentDirectory directory, String id) {
        Student student = directory.findById(id);
        return student == null ? -1.0 : student.getGrade();
    }

    private static String idsIn(List<Student> students) {
        StringBuilder result = new StringBuilder();
        for (Student student : students) {
            if (result.length() > 0) {
                result.append(',');
            }
            result.append(student.getId());
        }
        return result.toString();
    }

    private static String keysOf(List<Map.Entry<Character, Integer>> entries) {
        StringBuilder result = new StringBuilder();
        for (Map.Entry<Character, Integer> entry : entries) {
            if (result.length() > 0) {
                result.append(',');
            }
            result.append(entry.getKey());
        }
        return result.toString();
    }

    private static String idsOf(StudentDirectory directory) {
        StringBuilder result = new StringBuilder();
        for (String id : directory.getIds()) {
            if (result.length() > 0) {
                result.append(',');
            }
            result.append(id);
        }
        return result.toString();
    }

    private static Map<Character, Integer> counts(Object... pairs) {
        Map<Character, Integer> result = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            result.put((Character) pairs[i], (Integer) pairs[i + 1]);
        }
        return result;
    }

    private static void check(String label, boolean condition) {
        if (condition) {
            pass(label);
        } else {
            fail(label + " (condition was false)");
        }
    }

    private static void checkEquals(String label, Object expected, Object actual) {
        if (expected == null ? actual == null : expected.equals(actual)) {
            pass(label + " (expected " + expected + ")");
        } else {
            fail(label + " (expected " + expected + ", got " + actual + ")");
        }
    }

    private static void checkEquals(String label, double expected, double actual, double tolerance) {
        if (Math.abs(expected - actual) <= tolerance) {
            pass(label + " (expected " + expected + ")");
        } else {
            fail(label + " (expected " + expected + ", got " + actual + ")");
        }
    }

    private static void checkThrows(String label, Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run();
            fail(label + " (no exception was thrown)");
        } catch (RuntimeException ex) {
            if (type.isInstance(ex)) {
                pass(label + " -> " + ex.getMessage());
            } else {
                fail(label + " (wrong exception: " + ex.getClass().getSimpleName() + ")");
            }
        }
    }

    private static void pass(String label) {
        passed++;
        System.out.println("PASS  " + label);
    }

    private static void fail(String label) {
        failed++;
        failureLog.add(label);
        System.out.println("FAIL  " + label);
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("-- " + title + " --");
    }
}
