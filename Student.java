/**
 * Immutable data model representing a single student and their associated grade.
 * Enforces grade validity at construction time to keep invariants consistent
 * across the application.
 */
public final class Student {

    private final String name;
    private final double grade;

    /**
     * @param name  the student's full name; must be non-null and non-blank
     * @param grade a numeric score in the range [0, 100]
     * @throws IllegalArgumentException if either parameter violates its contract
     */
    public Student(String name, double grade) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name must not be blank.");
        }
        if (grade < 0 || grade > 100) {
            throw new IllegalArgumentException("Grade must be between 0 and 100.");
        }
        this.name = name.trim();
        this.grade = grade;
    }

    public String getName() {
        return name;
    }

    public double getGrade() {
        return grade;
    }

    @Override
    public String toString() {
        return String.format("%-25s %.2f", name, grade);
    }
}
