/**
 * Console demonstration of StudentManager.
 * Run with:  javac *.java  then  java StudentManagerDemo
 */
public class StudentManagerDemo {

    public static void main(String[] args) {
        StudentManager manager = new StudentManager();

        section("1. ADD STUDENTS");
        add(manager, new Student("S-1001", "Maria Santos", 88.5));
        add(manager, new Student("S-1002", "Aaron Reyes", 91.0));
        add(manager, new Student("S-1003", "Bea Cruz", 88.5));
        add(manager, new Student("S-1004", "Carlo Dela Cruz", 91.0));
        add(manager, new Student("S-1005", "Dana Lim", 79.0));
        add(manager, new Student("S-1006", "Aaron Reyes", 91.0)); // same name + grade as S-1002

        System.out.println("\nTry adding duplicate ID S-1003:");
        boolean duplicateAdded = manager.addStudent(new Student("S-1003", "Someone Else", 70.0));
        System.out.println("addStudent(S-1003) -> " + duplicateAdded + " (expected false)");
        manager.displayAll();

        section("2. FIND BY ID");
        Student found = manager.findById("S-1003");
        System.out.println("findById(\"S-1003\")  -> " + (found == null ? "null" : found));
        System.out.println("findById(\" s-9999 \") -> " + manager.findById(" s-9999 ") + " (expected null)");

        section("3. UPDATE GRADE");
        System.out.println("updateGrade(S-1001, 95.0) -> " + manager.updateGrade("S-1001", 95.0));
        System.out.println("updateGrade(S-9999, 90.0) -> " + manager.updateGrade("S-9999", 90.0)
                + " (expected false)");
        manager.displayAll();

        section("4. REMOVE BY ID");
        System.out.println("removeById(S-1005) -> " + manager.removeById("S-1005"));
        System.out.println("removeById(S-9999) -> " + manager.removeById("S-9999")
                + " (expected false)");
        manager.displayAll();

        section("5. SORT BY NAME (A-Z, then ID)");
        manager.sortByName();
        manager.displayAll();

        section("6. SORT BY GRADE (HIGH TO LOW, then name, then ID)");
        manager.sortByGrade();
        manager.displayAll();

        section("7. EDGE-CASE CHECKS");
        try {
            new Student("", "Blank ID", 80.0);
        } catch (IllegalArgumentException ex) {
            System.out.println("Blank ID rejected -> " + ex.getMessage());
        }

        try {
            new Student("S-2000", "Bad Grade", 101.0);
        } catch (IllegalArgumentException ex) {
            System.out.println("Grade 101 rejected -> " + ex.getMessage());
        }

        try {
            manager.addStudent(null);
        } catch (IllegalArgumentException ex) {
            System.out.println("Null student rejected -> " + ex.getMessage());
        }

        try {
            manager.updateGrade("S-1001", -5.0);
        } catch (IllegalArgumentException ex) {
            System.out.println("Grade -5 rejected -> " + ex.getMessage());
        }
        System.out.println("Maria's grade after rejected update -> "
                + manager.findById("S-1001").getGrade() + " (still 95.0)");

        section("FINAL LIST");
        manager.displayAll();
    }

    private static void add(StudentManager manager, Student student) {
        boolean added = manager.addStudent(student);
        System.out.printf("addStudent(%s, %-16s, %5.1f) -> %s%n",
                student.getId(), student.getName(), student.getGrade(), added);
    }

    private static void section(String title) {
        System.out.println("\n=== " + title + " ===");
    }
}
