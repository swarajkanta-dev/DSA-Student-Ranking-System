import java.util.Arrays;
import java.util.Locale;

/**
 * Manages a fixed-capacity array of students and the ranking/search operations.
 */
public final class RankingManager {
    private final Student[] students;

    /*
     * This second array is kept sorted by roll number. The ranking array is
     * sorted by marks, so binary-searching that array by roll number would be
     * incorrect. Keeping a separate index makes roll-number lookup O(log n).
     */
    private final Student[] rollNumberIndex;
    private final int capacity;
    private int count;

    public RankingManager() {
        this(100);
    }

    public RankingManager(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero.");
        }

        this.capacity = capacity;
        this.students = new Student[capacity];
        this.rollNumberIndex = new Student[capacity];
        this.count = 0;
    }

    /**
     * Adds a student if there is room and the roll number is not already used.
     *
     * @return true if the student was added; otherwise false
     */
    public boolean addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }
        if (count == capacity || binarySearch(student.getRollNumber()) != null) {
            return false;
        }

        students[count] = student;

        int insertionPoint = count;
        while (insertionPoint > 0
                && rollNumberIndex[insertionPoint - 1]
                        .getRollNumber()
                        .compareTo(student.getRollNumber()) > 0) {
            rollNumberIndex[insertionPoint] = rollNumberIndex[insertionPoint - 1];
            insertionPoint--;
        }
        rollNumberIndex[insertionPoint] = student;
        count++;
        return true;
    }

    /**
     * Sorts the active student records by marks, highest first.
     * Time complexity: O(n log n).
     */
    public void mergeSort() {
        if (count < 2) {
            return;
        }

        Student[] temporary = new Student[count];
        mergeSort(0, count - 1, temporary);
    }

    private void mergeSort(int left, int right, Student[] temporary) {
        if (left >= right) {
            return;
        }

        int middle = left + (right - left) / 2;
        mergeSort(left, middle, temporary);
        mergeSort(middle + 1, right, temporary);
        merge(left, middle, right, temporary);
    }

    private void merge(int left, int middle, int right, Student[] temporary) {
        int first = left;
        int second = middle + 1;
        int destination = left;

        while (first <= middle && second <= right) {
            if (students[first].compareTo(students[second]) <= 0) {
                temporary[destination++] = students[first++];
            } else {
                temporary[destination++] = students[second++];
            }
        }
        while (first <= middle) {
            temporary[destination++] = students[first++];
        }
        while (second <= right) {
            temporary[destination++] = students[second++];
        }
        for (int i = left; i <= right; i++) {
            students[i] = temporary[i];
        }
    }

    /**
     * Sorts the active student records by marks, highest first.
     * Average time complexity: O(n log n).
     */
    public void quickSort() {
        if (count > 1) {
            quickSort(0, count - 1);
        }
    }

    private void quickSort(int low, int high) {
        int left = low;
        int right = high;
        Student pivot = students[low + (high - low) / 2];

        while (left <= right) {
            while (students[left].compareTo(pivot) < 0) {
                left++;
            }
            while (students[right].compareTo(pivot) > 0) {
                right--;
            }
            if (left <= right) {
                swap(left, right);
                left++;
                right--;
            }
        }

        if (low < right) {
            quickSort(low, right);
        }
        if (left < high) {
            quickSort(left, high);
        }
    }

    private void swap(int first, int second) {
        Student temporary = students[first];
        students[first] = students[second];
        students[second] = temporary;
    }

    /**
     * Searches by roll number using the separate, sorted roll-number index.
     * Time complexity: O(log n).
     */
    public Student binarySearch(String rollNumber) {
        if (rollNumber == null || rollNumber.trim().isEmpty()) {
            return null;
        }

        String target = rollNumber.trim().toUpperCase(Locale.ROOT);
        int low = 0;
        int high = count - 1;

        while (low <= high) {
            int middle = low + (high - low) / 2;
            int comparison = rollNumberIndex[middle].getRollNumber().compareTo(target);

            if (comparison == 0) {
                return rollNumberIndex[middle];
            } else if (comparison < 0) {
                low = middle + 1;
            } else {
                high = middle - 1;
            }
        }
        return null;
    }

    /**
     * Finds the first exact name match, ignoring letter case.
     * Time complexity: O(n).
     */
    public Student linearSearch(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }

        String target = name.trim();
        for (int i = 0; i < count; i++) {
            if (students[i].getName().equalsIgnoreCase(target)) {
                return students[i];
            }
        }
        return null;
    }

    /**
     * Prints the active array. Call mergeSort() or quickSort() first to show
     * students in ranking order.
     */
    public void displayRankings() {
        System.out.println("Rankings (Sorted by Marks - Descending):");
        int rank = 1;
        for (Student student : Arrays.copyOf(students, count)) {
            System.out.printf("%d. %s%n", rank++, student);
        }
        if (count == 0) {
            System.out.println("(no students have been added yet)");
        }
    }

    /**
     * Returns the student with the highest marks, or null if the array is empty.
     */
    public Student getTopper() {
        if (count == 0) {
            return null;
        }

        Student topper = students[0];
        for (int i = 1; i < count; i++) {
            if (students[i].compareTo(topper) < 0) {
                topper = students[i];
            }
        }
        return topper;
    }

    /**
     * Returns the current one-based position of a roll number, or -1 if absent.
     * Sort the ranking array first if this position should represent rank.
     */
    public int getRank(String rollNumber) {
        Student target = binarySearch(rollNumber);
        if (target == null) {
            return -1;
        }

        for (int i = 0; i < count; i++) {
            if (students[i].getRollNumber().equals(target.getRollNumber())) {
                return i + 1;
            }
        }
        return -1;
    }

    /**
     * Calculates class average, highest marks, and lowest marks.
     *
     * @return statistics, or null when there are no students
     */
    public Statistics getStatistics() {
        if (count == 0) {
            return null;
        }

        double total = 0.0;
        Student highest = students[0];
        Student lowest = students[0];

        for (int i = 0; i < count; i++) {
            Student student = students[i];
            total += student.getMarks();
            if (student.getMarks() > highest.getMarks()) {
                highest = student;
            }
            if (student.getMarks() < lowest.getMarks()) {
                lowest = student;
            }
        }

        return new Statistics(total / count, highest, lowest);
    }

    public int getCount() {
        return count;
    }

    public int getCapacity() {
        return capacity;
    }

    public static final class Statistics {
        private final double average;
        private final Student highest;
        private final Student lowest;

        private Statistics(double average, Student highest, Student lowest) {
            this.average = average;
            this.highest = highest;
            this.lowest = lowest;
        }

        public double getAverage() {
            return average;
        }

        public double getHighestMarks() {
            return highest.getMarks();
        }

        public Student getHighestStudent() {
            return highest;
        }

        public double getLowestMarks() {
            return lowest.getMarks();
        }

        public Student getLowestStudent() {
            return lowest;
        }
    }
}
