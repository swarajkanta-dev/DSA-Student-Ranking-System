import java.util.Locale;
import java.util.Scanner;

/**
 * Console application for the Student Ranking System project.
 */
public final class StudentRankingSystem {
    private static final int DEFAULT_CAPACITY = 100;

    private StudentRankingSystem() {
    }

    public static void main(String[] args) {
        RankingManager manager = new RankingManager(DEFAULT_CAPACITY);

        if (args.length > 0 && "--demo".equalsIgnoreCase(args[0])) {
            runDemo(manager);
        } else {
            runMenu(manager);
        }
    }

    /**
     * Demonstrates the same sample records and results shown in the report.
     */
    private static void runDemo(RankingManager manager) {
        System.out.println("Adding Students...");
        addDemoStudent(manager, 1, "Swaraj Kanta", "RU-25-10387", 95.5);
        addDemoStudent(manager, 2, "Rahul Sharma", "RU-25-10401", 88.0);
        addDemoStudent(manager, 3, "Priya Singh", "RU-25-10412", 92.5);

        manager.mergeSort();
        manager.displayRankings();

        String searchRollNumber = "RU-25-10412";
        System.out.printf(
                "%nSearching for %s using Binary Search...%n",
                searchRollNumber
        );
        Student found = manager.binarySearch(searchRollNumber);
        if (found == null) {
            System.out.println("Student not found.");
        } else {
            System.out.printf(
                    "Found: %s (Rank %d)%n",
                    found,
                    manager.getRank(searchRollNumber)
            );
        }

        printStatistics(manager);
    }

    private static void addDemoStudent(
            RankingManager manager,
            int number,
            String name,
            String rollNumber,
            double marks
    ) {
        Student student = new Student(name, rollNumber, marks);
        manager.addStudent(student);
        System.out.printf(
                "Student %d: %s, %s, %.1f%n",
                number,
                student.getName(),
                student.getRollNumber(),
                student.getMarks()
        );
    }

    private static void runMenu(RankingManager manager) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("Student Ranking System");
        System.out.println("Enter student records, sort rankings, and search records.");

        while (running) {
            printMenu();
            String choice = readLine(scanner, "Choose an option: ");

            switch (choice) {
                case "1":
                    addStudentFromInput(scanner, manager);
                    break;
                case "2":
                    manager.mergeSort();
                    manager.displayRankings();
                    break;
                case "3":
                    manager.quickSort();
                    manager.displayRankings();
                    break;
                case "4":
                    searchByRollNumber(scanner, manager);
                    break;
                case "5":
                    searchByName(scanner, manager);
                    break;
                case "6":
                    showTopper(manager);
                    break;
                case "7":
                    printStatistics(manager);
                    break;
                case "8":
                    running = false;
                    System.out.println("Goodbye.");
                    break;
                default:
                    System.out.println("Please choose a number from 1 to 8.");
            }
            System.out.println();
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("1. Add student");
        System.out.println("2. Display rankings (Merge Sort)");
        System.out.println("3. Display rankings (Quick Sort)");
        System.out.println("4. Search by roll number (Binary Search)");
        System.out.println("5. Search by name (Linear Search)");
        System.out.println("6. Show topper");
        System.out.println("7. Show class statistics");
        System.out.println("8. Exit");
    }

    private static void addStudentFromInput(
            Scanner scanner,
            RankingManager manager
    ) {
        String name = readLine(scanner, "Student name: ");
        String rollNumber = readLine(scanner, "Roll number: ");
        double marks = readMarks(scanner);

        try {
            Student student = new Student(name, rollNumber, marks);
            if (manager.addStudent(student)) {
                System.out.println("Student added successfully.");
            } else {
                System.out.println(
                        "Student was not added. The roll number may already exist "
                                + "or the array may be full."
                );
            }
        } catch (IllegalArgumentException exception) {
            System.out.println("Invalid student: " + exception.getMessage());
        }
    }

    private static void searchByRollNumber(
            Scanner scanner,
            RankingManager manager
    ) {
        String rollNumber = readLine(scanner, "Enter roll number: ");
        Student found = manager.binarySearch(rollNumber);

        if (found == null) {
            System.out.println("Student not found.");
            return;
        }

        manager.mergeSort();
        System.out.printf(
                "Found: %s (Rank %d)%n",
                found,
                manager.getRank(rollNumber)
        );
    }

    private static void searchByName(Scanner scanner, RankingManager manager) {
        String name = readLine(scanner, "Enter student name: ");
        Student found = manager.linearSearch(name);

        if (found == null) {
            System.out.println("Student not found.");
            return;
        }

        manager.mergeSort();
        System.out.printf(
                "Found: %s (Rank %d)%n",
                found,
                manager.getRank(found.getRollNumber())
        );
    }

    private static void showTopper(RankingManager manager) {
        Student topper = manager.getTopper();
        if (topper == null) {
            System.out.println("No student records are available.");
        } else {
            System.out.println("Topper: " + topper);
        }
    }

    private static void printStatistics(RankingManager manager) {
        RankingManager.Statistics statistics = manager.getStatistics();
        if (statistics == null) {
            System.out.println("No statistics available until a student is added.");
            return;
        }

        System.out.println("Statistics:");
        System.out.printf(
                Locale.ROOT,
                "Average Marks: %.1f%n",
                statistics.getAverage()
        );
        System.out.printf(
                Locale.ROOT,
                "Highest Marks: %.1f (%s)%n",
                statistics.getHighestMarks(),
                statistics.getHighestStudent().getName()
        );
        System.out.printf(
                Locale.ROOT,
                "Lowest Marks: %.1f (%s)%n",
                statistics.getLowestMarks(),
                statistics.getLowestStudent().getName()
        );
    }

    private static double readMarks(Scanner scanner) {
        while (true) {
            String input = readLine(scanner, "Marks (0-100): ");
            try {
                double marks = Double.parseDouble(input);
                if (Double.isFinite(marks) && marks >= 0.0 && marks <= 100.0) {
                    return marks;
                }
            } catch (NumberFormatException ignored) {
                // Show the same helpful message as for out-of-range values.
            }
            System.out.println("Enter a valid number from 0 to 100.");
        }
    }

    private static String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
