import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Stores Student objects in a resizable ArrayList and provides
 * add, find, update, remove, display, and sort operations.
 */
public class StudentManager {
    private final ArrayList<Student> students = new ArrayList<>();

    /**
     * Adds a student if the ID is not already present.
     *
     * @return true when added; false when the ID already exists
     */
    public boolean addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }
        if (findById(student.getId()) != null) {
            return false;
        }
        students.add(student);
        return true;
    }

    /**
     * Linear search by ID. Comparison ignores surrounding spaces and letter case.
     *
     * @return the matching Student, or null when not found
     */
    public Student findById(String id) {
        String wantedId = normalizeId(id);
        if (wantedId.isEmpty()) {
            return null;
        }
        for (Student student : students) {
            if (student.getId().equalsIgnoreCase(wantedId)) {
                return student;
            }
        }
        return null;
    }

    /**
     * Updates the grade of the student with the given ID.
     *
     * @return true when the student was found and updated; false otherwise
     * @throws IllegalArgumentException when the grade is outside 0..100
     */
    public boolean updateGrade(String id, double grade) {
        Student student = findById(id);
        if (student == null) {
            return false;
        }
        student.setGrade(grade);
        return true;
    }

    /**
     * Removes the student with the given ID.
     *
     * @return true when removed; false when the ID was not found
     */
    public boolean removeById(String id) {
        String wantedId = normalizeId(id);
        if (wantedId.isEmpty()) {
            return false;
        }
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId().equalsIgnoreCase(wantedId)) {
                students.remove(i);
                return true;
            }
        }
        return false;
    }

    /** Prints every record in its current ArrayList order. */
    public void displayAll() {
        if (students.isEmpty()) {
            System.out.println("(no students in the list)");
            return;
        }

        System.out.println("Idx  ID       Name                       Grade");
        System.out.println("---  -------  -------------------------  -----");
        for (int i = 0; i < students.size(); i++) {
            System.out.printf("%-3d  %s%n", i, students.get(i));
        }
    }

    /** Sorts by name A-Z, then by ID to break equal-name ties. */
    public void sortByName() {
        Collections.sort(students); // uses Student.compareTo()
    }

    /** Sorts by grade high-to-low, then name A-Z, then ID. */
    public void sortByGrade() {
        Comparator<Student> byGradeDescending =
                Comparator.comparingDouble(Student::getGrade).reversed()
                        .thenComparing(Student::getName, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Student::getId);

        Collections.sort(students, byGradeDescending);
    }

    /** Read-only view, useful for tests and for the demonstration class. */
    public List<Student> getStudents() {
        return Collections.unmodifiableList(students);
    }

    public int size() {
        return students.size();
    }

    private static String normalizeId(String id) {
        return id == null ? "" : id.trim();
    }
}
