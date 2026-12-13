import java.util.Objects;

/**
 * One student record stored inside StudentManager's ArrayList.
 *
 * compareTo() is the "natural order": name A-Z, then ID A-Z.
 */
public class Student implements Comparable<Student> {
    private String id;
    private String name;
    private double grade;

    public Student(String id, String name, double grade) {
        this.id = requireText(id, "ID");
        this.name = requireText(name, "Name");
        setGrade(grade);
    }

    private static String requireText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be blank.");
        }
        return value.trim();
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

    public void setName(String name) {
        this.name = requireText(name, "Name");
    }

    public void setGrade(double grade) {
        if (Double.isNaN(grade) || grade < 0.0 || grade > 100.0) {
            throw new IllegalArgumentException("Grade must be between 0 and 100.");
        }
        this.grade = grade;
    }

    /** Name first, then ID, so equal names and equal grades still sort consistently. */
    @Override
    public int compareTo(Student other) {
        int byName = name.compareToIgnoreCase(other.name);
        if (byName != 0) {
            return byName;
        }
        return id.compareTo(other.id);
    }

    /** Two Student objects represent the same record when their IDs match. */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Student)) {
            return false;
        }
        Student student = (Student) other;
        return id.equals(student.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("%-8s %-24s %6.2f", id, name, grade);
    }
}
