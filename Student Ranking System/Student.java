import java.util.Locale;

/**
 * Stores one student's name, roll number, and marks.
 *
 * Students are ordered by marks from highest to lowest. Roll number is used
 * as a deterministic tie-breaker when two students have the same marks.
 */
public final class Student implements Comparable<Student> {
    private final String name;
    private final String rollNumber;
    private final double marks;

    public Student(String name, String rollNumber, double marks) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be empty.");
        }
        if (rollNumber == null || rollNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Roll number cannot be empty.");
        }
        if (!Double.isFinite(marks) || marks < 0.0 || marks > 100.0) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }

        this.name = name.trim();
        this.rollNumber = rollNumber.trim().toUpperCase(Locale.ROOT);
        this.marks = marks;
    }

    public String getName() {
        return name;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public double getMarks() {
        return marks;
    }

    /**
     * Natural order is ranking order: highest marks first.
     */
    @Override
    public int compareTo(Student other) {
        if (other == null) {
            throw new NullPointerException("Cannot compare a student with null.");
        }

        int marksOrder = Double.compare(other.marks, marks);
        if (marksOrder != 0) {
            return marksOrder;
        }

        int rollOrder = rollNumber.compareTo(other.rollNumber);
        if (rollOrder != 0) {
            return rollOrder;
        }
        return name.compareToIgnoreCase(other.name);
    }

    @Override
    public String toString() {
        return String.format(
                Locale.ROOT,
                "%s - %s - %.1f",
                name,
                rollNumber,
                marks
        );
    }
}
