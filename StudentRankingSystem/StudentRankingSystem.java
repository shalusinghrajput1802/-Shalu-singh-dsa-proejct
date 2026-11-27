import java.io.*;
import java.util.Scanner;

class Student {
    String rollNumber;
    String name;
    int marks;

    Student(String rollNumber, String name, int marks) {
        this.rollNumber = rollNumber;
        this.name = name;
        this.marks = marks;
    }
}

public class StudentRankingSystem {
    static final String FILE_NAME = "students.txt";
    static final int MAX_STUDENTS = 1000;

    static Student[] students = new Student[MAX_STUDENTS];
    static int count = 0;
    static int nextRollNumber = 101;

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        loadFromFile();

        int choice;
        do {
            System.out.println("\n===== STUDENT RANKING SYSTEM =====");
            System.out.println("1. Add Student");
            System.out.println("2. Display Rank List");
            System.out.println("3. Search Student");
            System.out.println("4. Show Topper");
            System.out.println("5. Exit");

            choice = readInteger("Enter your choice: ");

            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    displayRankList();
                    break;
                case 3:
                    searchStudent();
                    break;
                case 4:
                    showTopper();
                    break;
                case 5:
                    saveToFile();
                    System.out.println("Data saved. Thank you!");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter 1 to 5.");
            }
        } while (choice != 5);
    }

    // Reads an integer safely from the user.
    static int readInteger(String message) {
        while (true) {
            System.out.print(message);
            String input = sc.nextLine();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // Adds a new student to the array.
    static void addStudent() {
        if (count == MAX_STUDENTS) {
            System.out.println("Student limit reached.");
            return;
        }

        System.out.print("Enter student name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        int marks = readInteger("Enter marks (0-100): ");

        if (marks < 0 || marks > 100) {
            System.out.println("Invalid marks. Marks must be between 0 and 100.");
            return;
        }

        String roll = "R" + nextRollNumber;
        students[count] = new Student(roll, name, marks);
        count++;
        nextRollNumber++;

        System.out.println("Student added. Roll: " + roll + " | " + name + " | " + marks);

        // Save immediately as well as when the user exits.
        saveToFile();
    }

    // Returns a sorted copy, so the original array remains unchanged.
    static Student[] getSortedStudents() {
        Student[] sorted = new Student[count];

        for (int i = 0; i < count; i++) {
            sorted[i] = students[i];
        }

        // Bubble sort in descending order of marks.
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - 1 - i; j++) {
                if (sorted[j].marks < sorted[j + 1].marks) {
                    Student temp = sorted[j];
                    sorted[j] = sorted[j + 1];
                    sorted[j + 1] = temp;
                }
            }
        }

        return sorted;
    }

    // Displays students from highest marks to lowest marks.
    static void displayRankList() {
        if (count == 0) {
            System.out.println("No student records found.");
            return;
        }

        Student[] sorted = getSortedStudents();

        System.out.println("\n----- STUDENT RANK LIST -----");
        for (int i = 0; i < count; i++) {
            System.out.println("Rank " + (i + 1) + ": "
                    + sorted[i].rollNumber + " | "
                    + sorted[i].name + " | "
                    + sorted[i].marks);
        }
    }

    // Searches by roll number or by student name.
    static void searchStudent() {
        if (count == 0) {
            System.out.println("No student records found.");
            return;
        }

        System.out.print("Enter roll number or name: ");
        String key = sc.nextLine().trim();

        if (key.isEmpty()) {
            System.out.println("Search value cannot be empty.");
            return;
        }

        Student[] sorted = getSortedStudents();

        for (int i = 0; i < count; i++) {
            if (sorted[i].rollNumber.equalsIgnoreCase(key)
                    || sorted[i].name.equalsIgnoreCase(key)) {
                System.out.println("Found: " + sorted[i].rollNumber + " | "
                        + sorted[i].name + " | " + sorted[i].marks
                        + " | Rank: " + (i + 1));
                return;
            }
        }

        System.out.println("Student not found.");
    }

    // Shows the student with the highest marks.
    static void showTopper() {
        if (count == 0) {
            System.out.println("No student records found.");
            return;
        }

        Student[] sorted = getSortedStudents();
        Student topper = sorted[0];

        System.out.println("Topper: " + topper.rollNumber + " | "
                + topper.name + " | " + topper.marks);
    }

    // Loads saved student records when the program starts.
    static void loadFromFile() {
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = br.readLine()) != null && count < MAX_STUDENTS) {
                String[] parts = line.split("\\|", 3);

                if (parts.length == 3) {
                    try {
                        String roll = parts[0].trim();
                        String name = parts[1].trim();
                        int marks = Integer.parseInt(parts[2].trim());

                        if (!name.isEmpty() && marks >= 0 && marks <= 100) {
                            students[count] = new Student(roll, name, marks);
                            count++;

                            int number = Integer.parseInt(roll.substring(1));
                            if (number >= nextRollNumber) {
                                nextRollNumber = number + 1;
                            }
                        }
                    } catch (NumberFormatException | IndexOutOfBoundsException e) {
                        System.out.println("Skipping invalid record: " + line);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read " + FILE_NAME + ": " + e.getMessage());
        }
    }

    // Saves all student records to the text file.
    static void saveToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (int i = 0; i < count; i++) {
                bw.write(students[i].rollNumber + "|"
                        + students[i].name + "|"
                        + students[i].marks);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }
}
