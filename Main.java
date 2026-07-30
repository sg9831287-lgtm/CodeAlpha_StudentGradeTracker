import java.util.InputMismatchException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Entry point and CLI controller for the Student Grade Tracker.
 *
 * <p>Responsibilities are intentionally limited to I/O orchestration:
 * reading and validating user input, delegating all business logic to
 * {@link GradeManager}, and rendering the formatted report. No grade
 * calculations are performed here.
 */
public class Main {

    private static final String SEPARATOR  = "=".repeat(55);
    private static final String THIN_LINE  = "-".repeat(55);
    private static final int    MAX_RETRIES = 3;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        GradeManager manager = new GradeManager();

        System.out.println(SEPARATOR);
        System.out.println("       STUDENT GRADE TRACKER");
        System.out.println(SEPARATOR);

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readMenuChoice(scanner);

            switch (choice) {
                case 1 -> addStudentFlow(scanner, manager);
                case 2 -> printReport(manager);
                case 3 -> {
                    System.out.println("\nExiting. Goodbye.");
                    running = false;
                }
                default -> System.out.println("[!] Invalid option. Please select 1, 2, or 3.\n");
            }
        }

        scanner.close();
    }

    // -------------------------------------------------------------------------
    // Input flows
    // -------------------------------------------------------------------------

    /**
     * Guides the user through entering a student name and a valid numeric grade,
     * then delegates persistence to {@link GradeManager#addStudent(Student)}.
     * Retries up to {@value #MAX_RETRIES} times on invalid grade input before
     * aborting the operation to prevent infinite loops on persistent bad input.
     */
    private static void addStudentFlow(Scanner scanner, GradeManager manager) {
        System.out.print("\nEnter student name: ");
        String name = scanner.nextLine().trim();

        if (name.isBlank()) {
            System.out.println("[!] Name cannot be empty. Operation cancelled.\n");
            return;
        }

        double grade = Double.MIN_VALUE;
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            System.out.print("Enter grade for " + name + " (0 – 100): ");
            try {
                grade = Double.parseDouble(scanner.nextLine().trim());
                if (grade < 0 || grade > 100) {
                    System.out.printf("[!] Grade must be between 0 and 100. (%d/%d)%n",
                            attempt, MAX_RETRIES);
                    grade = Double.MIN_VALUE;
                } else {
                    break;
                }
            } catch (NumberFormatException e) {
                System.out.printf("[!] Invalid input — please enter a numeric value. (%d/%d)%n",
                        attempt, MAX_RETRIES);
            }
        }

        if (grade == Double.MIN_VALUE) {
            System.out.println("[!] Maximum retries reached. Student not added.\n");
            return;
        }

        manager.addStudent(new Student(name, grade));
        System.out.printf("%n[✓] Added: %s with grade %.2f (%s)%n%n",
                name, grade, GradeManager.letterGrade(grade));
    }

    // -------------------------------------------------------------------------
    // Report rendering
    // -------------------------------------------------------------------------

    /**
     * Renders the full class summary report to stdout.
     * Gracefully informs the user if no data is available rather than
     * propagating exceptions from empty-collection operations.
     */
    private static void printReport(GradeManager manager) {
        System.out.println("\n" + SEPARATOR);
        System.out.println("              CLASS SUMMARY REPORT");
        System.out.println(SEPARATOR);

        if (manager.isEmpty()) {
            System.out.println("  No students have been added yet.");
            System.out.println(SEPARATOR + "\n");
            return;
        }

        List<Student> students = manager.getStudents();

        System.out.printf("%-5s %-25s %-10s %-6s%n", "#", "Student Name", "Grade", "Letter");
        System.out.println(THIN_LINE);

        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            System.out.printf("%-5d %-25s %-10.2f %-6s%n",
                    i + 1,
                    s.getName(),
                    s.getGrade(),
                    GradeManager.letterGrade(s.getGrade()));
        }

        System.out.println(THIN_LINE);

        Optional<Double>  avg    = manager.calculateAverage();
        Optional<Student> top    = manager.getTopStudent();
        Optional<Student> bottom = manager.getBottomStudent();

        // All three Optionals are guaranteed present here because isEmpty() was false above.
        System.out.printf("%n  %-20s %.2f (%s)%n", "Class Average:",
                avg.get(), GradeManager.letterGrade(avg.get()));
        System.out.printf("  %-20s %s — %.2f%n", "Highest Score:",
                top.get().getName(), top.get().getGrade());
        System.out.printf("  %-20s %s — %.2f%n", "Lowest Score:",
                bottom.get().getName(), bottom.get().getGrade());
        System.out.printf("  %-20s %d%n", "Total Students:", students.size());

        System.out.println(SEPARATOR + "\n");
    }

    // -------------------------------------------------------------------------
    // Utility helpers
    // -------------------------------------------------------------------------

    private static void printMenu() {
        System.out.println("  1. Add Student");
        System.out.println("  2. View Report");
        System.out.println("  3. Exit");
        System.out.print("Select an option: ");
    }

    /**
     * Reads a single integer menu choice from stdin, consuming the full line to
     * prevent stale newline characters from corrupting subsequent {@code nextLine()} reads.
     *
     * @return the parsed integer, or {@code -1} if parsing fails
     */
    private static int readMenuChoice(Scanner scanner) {
        try {
            String line = scanner.nextLine().trim();
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
