import java.util.List;

/**
 * Plain-Java test harness (no JUnit needed).
 * Run with:  javac *.java  then  java StudentManagerTest
 */
public class StudentManagerTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testAddAndDuplicate();
        testFindById();
        testUpdateGrade();
        testRemoveById();
        testSortByName();
        testSortByGrade();
        testValidation();
        testReadOnlyView();

        System.out.printf("%nRESULT: %d passed, %d failed%n", passed, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testAddAndDuplicate() {
        section("addStudent");
        StudentManager manager = new StudentManager();

        check("first student is added", manager.addStudent(new Student("S-1", "Ana", 90.0)));
        checkEquals("size after first add", 1, manager.size());
        check("second student is added", manager.addStudent(new Student("S-2", "Ben", 85.0)));
        checkEquals("size after second add", 2, manager.size());
        check("duplicate ID is rejected", !manager.addStudent(new Student("S-1", "Other Name", 70.0)));
        checkEquals("size unchanged after duplicate", 2, manager.size());
        checkEquals("original duplicate record is untouched", "Ana", manager.findById("S-1").getName());
    }

    private static void testFindById() {
        section("findById");
        StudentManager manager = new StudentManager();
        manager.addStudent(new Student("S-1", "Ana", 90.0));
        manager.addStudent(new Student("S-2", "Ben", 85.0));

        checkEquals("exact ID", "S-2", manager.findById("S-2").getId());
        checkEquals("trimmed + case-insensitive ID", "S-2", manager.findById("  s-2  ").getId());
        checkEquals("missing ID returns null", null, manager.findById("S-999"));
        checkEquals("null ID returns null", null, manager.findById(null));
        checkEquals("blank ID returns null", null, manager.findById("   "));
    }

    private static void testUpdateGrade() {
        section("updateGrade");
        StudentManager manager = new StudentManager();
        manager.addStudent(new Student("S-1", "Ana", 90.0));

        check("existing ID is updated", manager.updateGrade("s-1", 75.5));
        checkEquals("new grade is stored", 75.5, manager.findById("S-1").getGrade(), 0.0001);
        check("missing ID is not updated", !manager.updateGrade("S-999", 80.0));
        checkEquals("missing update did not create a record", 1, manager.size());

        checkThrows("grade below 0 is rejected", IllegalArgumentException.class,
                () -> manager.updateGrade("S-1", -0.1));
        checkThrows("grade above 100 is rejected", IllegalArgumentException.class,
                () -> manager.updateGrade("S-1", 100.1));
        checkThrows("NaN grade is rejected", IllegalArgumentException.class,
                () -> manager.updateGrade("S-1", Double.NaN));
        checkEquals("failed updates leave grade unchanged", 75.5,
                manager.findById("S-1").getGrade(), 0.0001);
    }

    private static void testRemoveById() {
        section("removeById");
        StudentManager manager = new StudentManager();
        manager.addStudent(new Student("S-1", "Ana", 90.0));
        manager.addStudent(new Student("S-2", "Ben", 85.0));

        check("existing ID is removed", manager.removeById(" s-1 "));
        checkEquals("size after remove", 1, manager.size());
        checkEquals("removed record can no longer be found", null, manager.findById("S-1"));
        check("same ID cannot be removed twice", !manager.removeById("S-1"));
        check("missing ID returns false", !manager.removeById("S-999"));
        check("null ID returns false", !manager.removeById(null));
        checkEquals("other record is untouched", "Ben", manager.findById("S-2").getName());
    }

    private static void testSortByName() {
        section("sortByName");
        StudentManager manager = new StudentManager();
        manager.addStudent(new Student("S-20", "Zoe", 85.0));
        manager.addStudent(new Student("S-10", "amy", 85.0));
        manager.addStudent(new Student("S-11", "Amy", 90.0));
        manager.addStudent(new Student("S-30", "Bob", 85.0));

        manager.sortByName();

        checkEquals("name A-Z then ID for equal names",
                "S-10,S-11,S-30,S-20", ids(manager));
    }

    private static void testSortByGrade() {
        section("sortByGrade");
        StudentManager manager = new StudentManager();
        manager.addStudent(new Student("S-20", "Zoe", 90.0));
        manager.addStudent(new Student("S-10", "amy", 85.0));
        manager.addStudent(new Student("S-11", "Amy", 90.0));
        manager.addStudent(new Student("S-12", "Amy", 90.0));
        manager.addStudent(new Student("S-30", "Bob", 85.0));

        manager.sortByGrade();

        checkEquals("grade high-to-low, then name, then ID",
                "S-11,S-12,S-20,S-10,S-30", ids(manager));
    }

    private static void testValidation() {
        section("validation");
        checkThrows("blank ID is rejected", IllegalArgumentException.class,
                () -> new Student("  ", "Ana", 90.0));
        checkThrows("null name is rejected", IllegalArgumentException.class,
                () -> new Student("S-1", null, 90.0));
        checkThrows("null student is rejected by addStudent", IllegalArgumentException.class,
                () -> new StudentManager().addStudent(null));
    }

    private static void testReadOnlyView() {
        section("getStudents view");
        StudentManager manager = new StudentManager();
        manager.addStudent(new Student("S-1", "Ana", 90.0));

        try {
            manager.getStudents().clear();
            fail("returned list should be read-only");
        } catch (UnsupportedOperationException ex) {
            pass("returned list cannot be modified externally");
        }
    }

    private static String ids(StudentManager manager) {
        List<Student> students = manager.getStudents();
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < students.size(); i++) {
            if (i > 0) {
                result.append(',');
            }
            result.append(students.get(i).getId());
        }
        return result.toString();
    }

    private static void check(String label, boolean condition) {
        if (condition) {
            pass(label);
        } else {
            fail(label);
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
        System.out.println("FAIL  " + label);
    }

    private static void section(String title) {
        System.out.println("\n-- " + title + " --");
    }
}
