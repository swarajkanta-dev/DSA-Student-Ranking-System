# Student Ranking System (Java)

This console program follows the supplied report and presentation. It uses a
`Student` class, a `RankingManager` class with fixed-capacity arrays, and a
`StudentRankingSystem` menu program.

## Compile and run

Open a terminal in this folder and compile:

```text
javac -d out Student.java RankingManager.java StudentRankingSystem.java
```

Run the interactive program:

```text
java -cp out StudentRankingSystem
```

Run the report's three-student example:

```text
java -cp out StudentRankingSystem --demo
```

The demo uses the report's sample names, roll numbers, and marks.

## Included features

- Add student records to an array; reject duplicate roll numbers and a full array.
- Rank by marks, highest first, using Merge Sort or Quick Sort.
- Find a roll number with Binary Search and a name with Linear Search.
- Display rankings, identify the topper, and calculate average/highest/lowest marks.
- Validate names, roll numbers, and marks (0 to 100).

The ranking array is sorted by marks, so it cannot also be binary-searched by
roll number. `RankingManager` maintains a separate array sorted by roll number;
this keeps binary search correct and gives O(log n) lookup after insertion.
