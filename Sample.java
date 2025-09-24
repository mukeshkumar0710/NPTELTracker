import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.io.*;

public class Sample {
    public static void main(String[] args) {
        StudentManager manager = new StudentManager();
        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            System.out.print("Choose option: ");
            String opt = sc.nextLine().trim();
            try {
                switch (opt) {
                    case "1" -> listStudents(manager);
                    case "2" -> addAttempt(sc, manager);
                    case "3" -> listAttempts(manager);
                    case "4" -> searchByNptel(sc, manager);
                    case "5" -> filterBySemester(sc, manager);
                    case "6" -> generateReports(sc, manager);
                    case "7" -> {
                        System.out.println("Exiting. Bye 👋");
                        running = false;
                    }
                    default -> System.out.println("Unknown option. Try again.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
            System.out.println();
        }
        sc.close();
    }

    private static void printMenu() {
        System.out.println("=== NPTEL Exam Attending Student Tracker ===");
        System.out.println("1. List Students");
        System.out.println("2. Add Exam Attempt");
        System.out.println("3. List All Attempts");
        System.out.println("4. Search Student by NPTEL ID");
        System.out.println("5. Filter Attempts (Semester/Batch/Course)");
        System.out.println("6. Generate Reports");
        System.out.println("7. Exit");
    }

    private static void listStudents(StudentManager manager) {
        System.out.println("All Students:");
        manager.getAllStudents().stream()
                .sorted(Comparator.comparing(Student::getBatchYear).thenComparing(Student::getName))
                .forEach(System.out::println);
    }

    private static void addAttempt(Scanner sc, StudentManager manager) {
        System.out.println("Add Exam Attempt");
        System.out.print("Student NPTEL ID: ");
        String id = sc.nextLine().trim();
        Student s = manager.getStudentByNptel(id);
        if (s == null) {
            System.out.println("No such student.");
            return;
        }
        System.out.print("Course Name: ");
        String course = sc.nextLine().trim();
        System.out.print("Semester (integer): ");
        int sem = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Score (0-100) or leave blank if pending: ");
        String scoreIn = sc.nextLine().trim();
        if (scoreIn.isEmpty()) {
            ExamAttempt attempt = new ExamAttempt(course, sem);
            manager.addAttemptToStudent(id, attempt);
            System.out.println("Attempt recorded (score pending).");
        } else {
            int score = Integer.parseInt(scoreIn);
            System.out.print("Date (yyyy-MM-dd) or leave blank for today: ");
            String dateIn = sc.nextLine().trim();
            LocalDate date = dateIn.isEmpty() ? LocalDate.now() : LocalDate.parse(dateIn);
            ExamAttempt attempt = new ExamAttempt(course, sem, score, date);
            manager.addAttemptToStudent(id, attempt);
            System.out.println("Attempt recorded with score.");
        }
    }

    private static void listAttempts(StudentManager manager) {
        System.out.println("All Attempts:");
        manager.getAllAttempts().stream()
                .sorted(Comparator.comparing(ExamAttempt::getDate, Comparator.nullsLast(Comparator.naturalOrder())))
                .forEach(System.out::println);
    }

    private static void searchByNptel(Scanner sc, StudentManager manager) {
        System.out.print("Enter NPTEL ID: ");
        String id = sc.nextLine().trim();
        Student s = manager.getStudentByNptel(id);
        if (s == null) {
            System.out.println("No such student.");
            return;
        }
        System.out.println("Student: " + s);
        List<ExamAttempt> attempts = manager.getAttemptsForStudent(id);
        if (attempts.isEmpty()) System.out.println("No attempts recorded.");
        else attempts.forEach(System.out::println);
    }

    private static void filterBySemester(Scanner sc, StudentManager manager) {
        System.out.print("Filter by (1) Semester (2) Batch (3) Course : ");
        String opt = sc.nextLine().trim();
        switch (opt) {
            case "1" -> {
                System.out.print("Enter semester number: ");
                int sem = Integer.parseInt(sc.nextLine().trim());
                List<ExamAttempt> list = manager.filterAttemptsBySemester(sem);
                list.forEach(System.out::println);
                System.out.println("Total: " + list.size());
            }
            case "2" -> {
                System.out.print("Enter batch year: ");
                int batch = Integer.parseInt(sc.nextLine().trim());
                List<ExamAttempt> list = manager.filterAttemptsByBatch(batch);
                list.forEach(System.out::println);
                System.out.println("Total: " + list.size());
            }
            case "3" -> {
                System.out.print("Enter course name (exact): ");
                String course = sc.nextLine().trim();
                List<ExamAttempt> list = manager.filterAttemptsByCourse(course);
                list.forEach(System.out::println);
                System.out.println("Total: " + list.size());
            }
            default -> System.out.println("Unknown option.");
        }
    }

    private static void generateReports(Scanner sc, StudentManager manager) {
        System.out.println("Reports Menu:");
        System.out.println("1. Semester Summary (avg score per course)");
        System.out.println("2. Batch Summary (avg score per batch)");
        System.out.println("3. Student Summary (per-student averages)");
        System.out.print("Choose report: ");
        String r = sc.nextLine().trim();
        switch (r) {
            case "1" -> {
                System.out.print("Enter semester number: ");
                int sem = Integer.parseInt(sc.nextLine().trim());
                manager.printSemesterSummary(sem);
            }
            case "2" -> {
                System.out.print("Enter batch year: ");
                int batch = Integer.parseInt(sc.nextLine().trim());
                manager.printBatchSummary(batch);
            }
            case "3" -> manager.printStudentSummaries();
            default -> System.out.println("Unknown option.");
        }
    }
}

class Student {
    private String name;
    private String rollNo;
    private String nptelId;
    private int batchYear;

    public Student(String name, String rollNo, String nptelId, int batchYear) {
        this.name = name;
        this.rollNo = rollNo;
        this.nptelId = nptelId;
        this.batchYear = batchYear;
    }

    public String getName() { return name; }
    public String getRollNo() { return rollNo; }
    public String getNptelId() { return nptelId; }
    public int getBatchYear() { return batchYear; }

    @Override
    public String toString() {
        return String.format("%s | Roll: %s | NPTEL ID: %s | Batch: %d",
                name, rollNo, nptelId, batchYear);
    }
}

class ExamAttempt {
    private String nptelId;
    private String courseName;
    private int semester;
    private Integer score;
    private LocalDate date;

    public ExamAttempt(String courseName, int semester) {
        this.courseName = courseName;
        this.semester = semester;
        this.score = null;
        this.date = null;
    }

    public ExamAttempt(String courseName, int semester, int score, LocalDate date) {
        this.courseName = courseName;
        this.semester = semester;
        this.score = score;
        this.date = date;
    }

    public ExamAttempt(String nptelId, String courseName, int semester, Integer score, LocalDate date) {
        this.nptelId = nptelId;
        this.courseName = courseName;
        this.semester = semester;
        this.score = score;
        this.date = date;
    }

    public String getNptelId() { return nptelId; }
    public String getCourseName() { return courseName; }
    public int getSemester() { return semester; }
    public Integer getScore() { return score; }
    public LocalDate getDate() { return date; }

    public void setNptelId(String id) { this.nptelId = id; }

    @Override
    public String toString() {
        return String.format("NPTEL:%s | Course:%s | Sem:%d | Score:%s | Date:%s",
                nptelId,
                courseName,
                semester,
                score == null ? "PENDING" : score.toString(),
                date == null ? "N/A" : date.toString());
    }
}

class StudentManager {
    private Map<String, Student> students = new HashMap<>();
    private List<ExamAttempt> attempts = new ArrayList<>();

    public StudentManager() {
        preloadStudents();
    }

    private void preloadStudents() {
        addStudent(new Student("Alice", "21CS001", "NPTEL1001", 2022));
        addStudent(new Student("Bob", "21CS002", "NPTEL1002", 2022));
        addStudent(new Student("Charlie", "21CS003", "NPTEL1003", 2022));
        addStudent(new Student("David", "21CS004", "NPTEL1004", 2023));
        addStudent(new Student("Eve", "21CS005", "NPTEL1005", 2023));
        addStudent(new Student("Frank", "21CS006", "NPTEL1006", 2023));
        addStudent(new Student("Grace", "21CS007", "NPTEL1007", 2024));
        addStudent(new Student("Heidi", "21CS008", "NPTEL1008", 2024));
        addStudent(new Student("Ivan", "21CS009", "NPTEL1009", 2024));
        addStudent(new Student("Judy", "21CS010", "NPTEL1010", 2025));
    }

    public boolean addStudent(Student s) {
        if (students.containsKey(s.getNptelId())) return false;
        students.put(s.getNptelId(), s);
        return true;
    }

    public Student getStudentByNptel(String nptelId) {
        return students.get(nptelId);
    }

    public Collection<Student> getAllStudents() {
        return students.values();
    }

    public void addAttemptToStudent(String nptelId, ExamAttempt a) {
        if (!students.containsKey(nptelId)) throw new IllegalArgumentException("Student not found");
        a.setNptelId(nptelId);
        attempts.add(a);
    }

    public List<ExamAttempt> getAttemptsForStudent(String nptelId) {
        return attempts.stream()
                .filter(a -> nptelId.equals(a.getNptelId()))
                .collect(Collectors.toList());
    }

    public List<ExamAttempt> getAllAttempts() {
        return new ArrayList<>(attempts);
    }

    public List<ExamAttempt> filterAttemptsBySemester(int sem) {
        return attempts.stream().filter(a -> a.getSemester() == sem).collect(Collectors.toList());
    }

    public List<ExamAttempt> filterAttemptsByBatch(int batchYear) {
        Set<String> ids = students.values().stream()
                .filter(s -> s.getBatchYear() == batchYear)
                .map(Student::getNptelId).collect(Collectors.toSet());
        return attempts.stream().filter(a -> ids.contains(a.getNptelId())).collect(Collectors.toList());
    }

    public List<ExamAttempt> filterAttemptsByCourse(String course) {
        return attempts.stream().filter(a -> a.getCourseName().equalsIgnoreCase(course)).collect(Collectors.toList());
    }

    public void printSemesterSummary(int semester) {
        List<ExamAttempt> semAttempts = filterAttemptsBySemester(semester).stream()
                .filter(a -> a.getScore() != null).collect(Collectors.toList());
        if (semAttempts.isEmpty()) {
            System.out.println("No scored attempts for semester " + semester);
            return;
        }
        Map<String, Double> avgByCourse = semAttempts.stream()
                .collect(Collectors.groupingBy(ExamAttempt::getCourseName,
                        Collectors.averagingInt(ExamAttempt::getScore)));
        System.out.println("Semester " + semester + " summary (avg score per course):");
        avgByCourse.forEach((course, avg) -> System.out.printf(" - %s : %.2f%n", course, avg));
    }

    public void printBatchSummary(int batchYear) {
        List<ExamAttempt> batchAttempts = filterAttemptsByBatch(batchYear).stream()
                .filter(a -> a.getScore() != null).collect(Collectors.toList());
        if (batchAttempts.isEmpty()) {
            System.out.println("No scored attempts for batch " + batchYear);
            return;
        }
        double avg = batchAttempts.stream().mapToInt(ExamAttempt::getScore).average().orElse(Double.NaN);
        System.out.printf("Batch %d average score across all attempts: %.2f%n", batchYear, avg);
        Map<String, Double> avgByCourse = batchAttempts.stream()
                .collect(Collectors.groupingBy(ExamAttempt::getCourseName,
                        Collectors.averagingInt(ExamAttempt::getScore)));
        System.out.println("Avg by course:");
        avgByCourse.forEach((course, a) -> System.out.printf(" - %s : %.2f%n", course, a));
    }

    public void printStudentSummaries() {
        System.out.println("Per-student summaries (average scored attempts):");
        for (Student s : students.values()) {
            List<ExamAttempt> sa = getAttemptsForStudent(s.getNptelId()).stream()
                    .filter(a -> a.getScore() != null).collect(Collectors.toList());
            if (sa.isEmpty()) {
                System.out.printf("%s : No scored attempts%n", s.getName());
            } else {
                double avg = sa.stream().mapToInt(ExamAttempt::getScore).average().orElse(Double.NaN);
                System.out.printf("%s : Avg = %.2f (%d attempts)%n", s.getName(), avg, sa.size());
            }
        }
    }
}
