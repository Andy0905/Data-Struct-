import java.util.Objects;

/**
 * One immutable student record stored as a value inside StudentDirectory's HashMap.
 *
 * Immutability is deliberate: a directory snapshot is a shallow copy of the map,
 * so sharing value objects between the live map and a snapshot is only safe when
 * the values themselves cannot change. updateGrade() therefore replaces the
 * record instead of mutating it.
 *
 * compareTo() is the natural order: name A-Z, then ID A-Z.
 */
public final class Student implements Comparable<Student> {
    private final String id;
    private final String name;
    private final double grade;

    public Student(String id, String name, double grade) {
        this.id = requireText(id, "ID");
        this.name = requireText(name, "Name");
        this.grade = requireGrade(grade);
    }

    private static String requireText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be blank.");
        }
        return value.trim();
    }

    private static double requireGrade(double grade) {
        if (Double.isNaN(grade) || Double.isInfinite(grade) || grade < 0.0 || grade > 100.0) {
            throw new IllegalArgumentException("Grade must be a finite number between 0 and 100.");
        }
        return grade;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getGrade() {
        return grade;
    }

    /**
     * Returns a new record with the same ID and name but a new grade.
     * The receiver is never modified, so failed validation cannot corrupt the map.
     */
    public Student withGrade(double newGrade) {
        return new Student(id, name, newGrade);
    }

    /** Name first, then ID, so records with equal names still sort consistently. */
    @Override
    public int compareTo(Student other) {
        int byName = name.compareToIgnoreCase(other.name);
        if (byName != 0) {
            return byName;
        }
        return id.compareToIgnoreCase(other.id);
    }

    /** Value equality over all three fields. */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Student)) {
            return false;
        }
        Student student = (Student) other;
        return id.equalsIgnoreCase(student.id)
                && name.equals(student.name)
                && Double.compare(grade, student.grade) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id.toUpperCase(java.util.Locale.ROOT), name, grade);
    }

    @Override
    public String toString() {
        return String.format("%-9s %-24s %6.2f", id, name, grade);
    }
}
