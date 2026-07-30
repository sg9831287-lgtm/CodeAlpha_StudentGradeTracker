import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Stateful service that owns the student roster and exposes all
 * grade-management and statistical operations.
 *
 * <p>All query methods return {@link Optional} where the result is undefined
 * on an empty roster, eliminating the need for callers to perform null or
 * size checks before consuming results.
 */
public class GradeManager {

    private final List<Student> students = new ArrayList<>();

    /**
     * Adds a validated {@link Student} to the roster.
     *
     * @param student a fully constructed, non-null student record
     */
    public void addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Cannot add a null student.");
        }
        students.add(student);
    }

    /**
     * @return an unmodifiable view of the current roster, preserving insertion order
     */
    public List<Student> getStudents() {
        return Collections.unmodifiableList(students);
    }

    public boolean isEmpty() {
        return students.isEmpty();
    }

    /**
     * Computes the arithmetic mean of all grades.
     *
     * @return the average grade, or {@link Optional#empty()} if the roster is empty
     */
    public Optional<Double> calculateAverage() {
        if (students.isEmpty()) {
            return Optional.empty();
        }
        double sum = students.stream()
                .mapToDouble(Student::getGrade)
                .sum();
        return Optional.of(sum / students.size());
    }

    /**
     * @return the student with the highest grade, or {@link Optional#empty()} if the roster is empty
     */
    public Optional<Student> getTopStudent() {
        return students.stream()
                .max(Comparator.comparingDouble(Student::getGrade));
    }

    /**
     * @return the student with the lowest grade, or {@link Optional#empty()} if the roster is empty
     */
    public Optional<Student> getBottomStudent() {
        return students.stream()
                .min(Comparator.comparingDouble(Student::getGrade));
    }

    /**
     * Derives a letter grade from a numeric score using standard academic thresholds.
     *
     * @param grade a numeric score in [0, 100]
     * @return a single letter grade string
     */
    public static String letterGrade(double grade) {
        if (grade >= 90) return "A";
        if (grade >= 80) return "B";
        if (grade >= 70) return "C";
        if (grade >= 60) return "D";
        return "F";
    }
}
