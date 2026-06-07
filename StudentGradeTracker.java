import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

/**
 * Student Grade Tracker
 * Manages student grades with average, highest, lowest calculations
 * and a full summary report.
 */
public class StudentGradeTracker {

    // ── Inner record to hold one student's data ──────────────────────────────
    static class Student {
        String name;
        ArrayList<Double> grades;

        Student(String name) {
            this.name   = name;
            this.grades = new ArrayList<>();
        }

        void addGrade(double grade) {
            grades.add(grade);
        }

        double average() {
            if (grades.isEmpty()) return 0;
            double sum = 0;
            for (double g : grades) sum += g;
            return sum / grades.size();
        }

        double highest() {
            return grades.isEmpty() ? 0 : Collections.max(grades);
        }

        double lowest() {
            return grades.isEmpty() ? 0 : Collections.min(grades);
        }

        String letterGrade() {
            double avg = average();
            if (avg >= 90) return "A";
            if (avg >= 80) return "B";
            if (avg >= 70) return "C";
            if (avg >= 60) return "D";
            return "F";
        }

        String status() {
            return average() >= 60 ? "PASS" : "FAIL";
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    static final String DIVIDER  = "=".repeat(65);
    static final String DIVIDER2 = "-".repeat(65);

    static void printHeader(String title) {
        System.out.println("\n" + DIVIDER);
        System.out.printf("  %s%n", title);
        System.out.println(DIVIDER);
    }

    static double promptGrade(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double val = Double.parseDouble(sc.nextLine().trim());
                if (val >= 0 && val <= 100) return val;
                System.out.println("  ⚠  Grade must be between 0 and 100. Try again.");
            } catch (NumberFormatException e) {
                System.out.println("  ⚠  Invalid input. Enter a numeric grade.");
            }
        }
    }

    static int promptInt(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = Integer.parseInt(sc.nextLine().trim());
                if (val >= min && val <= max) return val;
                System.out.printf("  ⚠  Enter a number between %d and %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("  ⚠  Invalid input. Enter a whole number.");
            }
        }
    }

    // ── Summary report ────────────────────────────────────────────────────────
    static void printReport(ArrayList<Student> students) {
        printHeader("STUDENT GRADE REPORT");

        System.out.printf("  %-20s %7s %7s %7s %7s %6s %5s%n",
                "Name", "Avg", "High", "Low", "Grade", "Status", "#Sub");
        System.out.println(DIVIDER2);

        double classTotal   = 0;
        double classHighest = Double.MIN_VALUE;
        double classLowest  = Double.MAX_VALUE;
        int    passCount    = 0;

        for (Student s : students) {
            double avg  = s.average();
            double high = s.highest();
            double low  = s.lowest();

            System.out.printf("  %-20s %7.2f %7.2f %7.2f %7s %6s %5d%n",
                    s.name, avg, high, low,
                    s.letterGrade(), s.status(), s.grades.size());

            classTotal   += avg;
            if (high > classHighest) classHighest = high;
            if (low  < classLowest)  classLowest  = low;
            if (s.average() >= 60)   passCount++;
        }

        System.out.println(DIVIDER2);

        double classAvg = classTotal / students.size();
        int    failCount = students.size() - passCount;

        System.out.printf("%n  CLASS STATISTICS%n");
        System.out.printf("  %-28s %.2f%n", "Class Average:",    classAvg);
        System.out.printf("  %-28s %.2f%n", "Highest Grade:",    classHighest);
        System.out.printf("  %-28s %.2f%n", "Lowest Grade:",     classLowest);
        System.out.printf("  %-28s %d%n",   "Total Students:",   students.size());
        System.out.printf("  %-28s %d  (%.1f%%)%n",
                "Passing:", passCount, (passCount * 100.0 / students.size()));
        System.out.printf("  %-28s %d  (%.1f%%)%n",
                "Failing:", failCount, (failCount * 100.0 / students.size()));

        // Top performer
        Student top = students.get(0);
        for (Student s : students)
            if (s.average() > top.average()) top = s;
        System.out.printf("  %-28s %s (%.2f)%n", "Top Performer:", top.name, top.average());

        System.out.println(DIVIDER);
    }

    // ── Main menu ─────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ArrayList<Student> students = new ArrayList<>();

        printHeader("STUDENT GRADE TRACKER  v1.0");
        System.out.println("  Track student grades, view statistics, and generate reports.");

        boolean running = true;
        while (running) {
            System.out.println("\n  MENU");
            System.out.println("  1. Add a new student");
            System.out.println("  2. Add grades to existing student");
            System.out.println("  3. View student summary");
            System.out.println("  4. View full class report");
            System.out.println("  5. Remove a student");
            System.out.println("  0. Exit");
            System.out.print("\n  Choose an option: ");

            String choice = sc.nextLine().trim();

            switch (choice) {

                // ── Add student ─────────────────────────────────────────────
                case "1": {
                    System.out.print("  Student name: ");
                    String name = sc.nextLine().trim();
                    if (name.isEmpty()) { System.out.println("  ⚠  Name cannot be empty."); break; }

                    // Check duplicate
                    boolean exists = false;
                    for (Student s : students)
                        if (s.name.equalsIgnoreCase(name)) { exists = true; break; }
                    if (exists) { System.out.println("  ⚠  A student with that name already exists."); break; }

                    Student student = new Student(name);
                    int numGrades = promptInt(sc, "  How many grades to enter? (0–20): ", 0, 20);
                    for (int i = 1; i <= numGrades; i++) {
                        double g = promptGrade(sc, String.format("  Grade %d of %d: ", i, numGrades));
                        student.addGrade(g);
                    }
                    students.add(student);
                    System.out.printf("  ✓ %s added successfully.%n", name);
                    break;
                }

                // ── Add grades to existing student ──────────────────────────
                case "2": {
                    if (students.isEmpty()) { System.out.println("  No students yet. Add one first."); break; }
                    System.out.print("  Student name: ");
                    String name = sc.nextLine().trim();
                    Student found = null;
                    for (Student s : students)
                        if (s.name.equalsIgnoreCase(name)) { found = s; break; }
                    if (found == null) { System.out.println("  ⚠  Student not found."); break; }
                    int n = promptInt(sc, "  How many grades to add? (1–20): ", 1, 20);
                    for (int i = 1; i <= n; i++) {
                        double g = promptGrade(sc, String.format("  Grade %d: ", i));
                        found.addGrade(g);
                    }
                    System.out.printf("  ✓ %d grade(s) added to %s. New average: %.2f%n",
                            n, found.name, found.average());
                    break;
                }

                // ── View one student ────────────────────────────────────────
                case "3": {
                    if (students.isEmpty()) { System.out.println("  No students yet."); break; }
                    System.out.print("  Student name: ");
                    String name = sc.nextLine().trim();
                    Student found = null;
                    for (Student s : students)
                        if (s.name.equalsIgnoreCase(name)) { found = s; break; }
                    if (found == null) { System.out.println("  ⚠  Student not found."); break; }

                    System.out.println("\n  " + DIVIDER2);
                    System.out.printf("  Student  : %s%n", found.name);
                    System.out.printf("  Grades   : %s%n", found.grades);
                    System.out.printf("  Average  : %.2f  (%s)%n", found.average(), found.letterGrade());
                    System.out.printf("  Highest  : %.2f%n", found.highest());
                    System.out.printf("  Lowest   : %.2f%n", found.lowest());
                    System.out.printf("  Status   : %s%n", found.status());
                    System.out.println("  " + DIVIDER2);
                    break;
                }

                // ── Full report ─────────────────────────────────────────────
                case "4": {
                    if (students.isEmpty()) { System.out.println("  No students yet."); break; }
                    printReport(students);
                    break;
                }

                // ── Remove student ──────────────────────────────────────────
                case "5": {
                    if (students.isEmpty()) { System.out.println("  No students yet."); break; }
                    System.out.print("  Student name to remove: ");
                    String name = sc.nextLine().trim();
                    boolean removed = students.removeIf(s -> s.name.equalsIgnoreCase(name));
                    System.out.println(removed
                            ? "  ✓ " + name + " removed."
                            : "  ⚠  Student not found.");
                    break;
                }

                // ── Exit ────────────────────────────────────────────────────
                case "0":
                    running = false;
                    System.out.println("\n  Goodbye!\n");
                    break;

                default:
                    System.out.println("  ⚠  Invalid option. Choose 0–5.");
            }
        }

        sc.close();
    }
}
