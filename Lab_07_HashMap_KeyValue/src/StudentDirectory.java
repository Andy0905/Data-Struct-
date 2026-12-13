import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalDouble;

/**
 * Keyed student directory backed by java.util.HashMap.
 *
 * Key   = canonical student ID (trimmed, upper-case) -> gives O(1) average lookup
 * Value = immutable Student record
 *
 * IDs are compared ignoring surrounding spaces and letter case, matching the
 * behaviour of the Lab 06 ArrayList version, while the HashMap still performs
 * a single hash lookup instead of a linear scan.
 *
 * The backing map is private. Callers receive read-only snapshots (new copies),
 * so no external code can add, remove, or reorder directory entries directly.
 */
public class StudentDirectory {
    private static final Comparator<Student> BY_ID =
            Comparator.comparing(Student::getId, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(Student::getId);

    private final Map<String, Student> byId = new HashMap<>();

    /**
     * Adds a student if the ID is not already present.
     *
     * @return true when added; false when the ID already exists
     * @throws IllegalArgumentException when the student is null
     */
    public boolean addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }
        String key = keyOf(student.getId());
        if (byId.containsKey(key)) {
            return false;
        }
        byId.put(key, student);
        return true;
    }

    /**
     * HashMap lookup by ID. Comparison ignores surrounding spaces and letter case.
     *
     * @return the matching Student, or null when the ID is missing or invalid
     */
    public Student findById(String id) {
        String key = keyOf(id);
        return key.isEmpty() ? null : byId.get(key);
    }

    /** @return true when a record exists for the given ID */
    public boolean contains(String id) {
        return findById(id) != null;
    }

    /**
     * Replaces the grade of an existing record with a new immutable record.
     * An invalid grade throws before the map is touched.
     *
     * @return true when the student was found and updated; false otherwise
     * @throws IllegalArgumentException when the grade is outside 0..100
     */
    public boolean updateGrade(String id, double grade) {
        String key = keyOf(id);
        if (key.isEmpty()) {
            return false;
        }
        Student current = byId.get(key);
        if (current == null) {
            return false;
        }
        byId.put(key, current.withGrade(grade));
        return true;
    }

    /**
     * Removes the student with the given ID.
     *
     * @return true when removed; false when the ID was not found
     */
    public boolean removeById(String id) {
        String key = keyOf(id);
        return !key.isEmpty() && byId.remove(key) != null;
    }

    /** @return number of stored records */
    public int size() {
        return byId.size();
    }

    /** @return true when no records are stored */
    public boolean isEmpty() {
        return byId.isEmpty();
    }

    /**
     * Returns a new, sorted, read-only list. Later directory changes do not
     * affect the returned list.
     */
    public List<Student> getStudents() {
        List<Student> copy = new ArrayList<>(byId.values());
        copy.sort(BY_ID);
        return Collections.unmodifiableList(copy);
    }

    /** @return a new sorted, read-only list of the stored IDs */
    public List<String> getIds() {
        List<String> ids = new ArrayList<>();
        for (Student student : getStudents()) {
            ids.add(student.getId());
        }
        return Collections.unmodifiableList(ids);
    }

    /**
     * Returns a read-only copy of the directory keyed by canonical ID.
     * The copy costs O(n); it is not sorted, so iteration order is unspecified.
     * The map structure is independent of the backing map, and Student values
     * are immutable, so the snapshot cannot change after it is taken.
     */
    public Map<String, Student> snapshot() {
        Map<String, Student> copy = new LinkedHashMap<>();
        for (Map.Entry<String, Student> entry : byId.entrySet()) {
            copy.put(entry.getKey(), entry.getValue());
        }
        return Collections.unmodifiableMap(copy);
    }

    /** @return average grade, or empty when the directory is empty */
    public OptionalDouble averageGrade() {
        if (byId.isEmpty()) {
            return OptionalDouble.empty();
        }
        double total = 0.0;
        for (Student student : byId.values()) {
            total += student.getGrade();
        }
        return OptionalDouble.of(total / byId.size());
    }

    /**
     * Returns the highest-graded students, best first.
     *
     * @throws IllegalArgumentException when limit is negative
     */
    public List<Student> topStudents(int limit) {
        if (limit < 0) {
            throw new IllegalArgumentException("Limit cannot be negative.");
        }
        List<Student> sorted = new ArrayList<>(byId.values());
        sorted.sort(Comparator.comparingDouble(Student::getGrade).reversed()
                .thenComparing(Student::getId, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Student::getId));
        if (sorted.size() > limit) {
            sorted = new ArrayList<>(sorted.subList(0, limit));
        }
        return Collections.unmodifiableList(sorted);
    }

    /** Prints every record in ID order. */
    public void displayAll() {
        if (isEmpty()) {
            System.out.println("(no students in the directory)");
            return;
        }
        System.out.println("ID         Name                       Grade");
        System.out.println("---------  -------------------------  -----");
        for (Student student : getStudents()) {
            System.out.println(student);
        }
    }

    /** Map key: trim + upper-case so lookups are case-insensitive and O(1). */
    private static String keyOf(String id) {
        return id == null ? "" : id.trim().toUpperCase(Locale.ROOT);
    }
}
