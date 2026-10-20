public class Main {

    public static void main(String[] args) throws Exception {

        SPEEDFileStorage storage = new SPEEDFileStorage();

        // Load saved data before creating demo/default objects.
        if (storage.hasSavedData()) {
            SPEEDData savedData = storage.loadData();
            System.out.println("Loaded saved SPEED data.");
            System.out.println("Students: " + savedData.getStudents().size());
            System.out.println("Subjects: " + savedData.getSubjects().size());
            System.out.println("Tasks: " + savedData.getTasks().size());
            System.out.println("Progress: " + storage.loadProgress() + "%");
            storage.displaySavedData();
            return;
        }

        // Creating Student objects
        Student student1 = new Student(
                "Jashwanth",
                "jash@speed.com",
                "CSE",
                2
        );

        Student student2 = new Student(
                "Rahul",
                "rahul@speed.com",
                "ECE",
                2
        );

        Student student3 = new Student(
                "Ananya",
                "ananya@speed.com",
                "AIML",
                2
        );

        // Inherited methods from User
        student1.displayUserInfo();
        student1.login();

        // Introducing students
        student1.introduce();
        student2.introduce();
        student3.introduce();

        // Students studying
        student1.study(5);
        student2.study(10);
        student3.study(4);

        // Display profiles
        System.out.println(student1.getProfile());
        System.out.println(student2.getProfile());
        System.out.println(student3.getProfile());

        // Getter
        System.out.println("Student 1 name: " + student1.getName());

        // Setter validation
        student1.setName("");

        System.out.println("Student name: " + student1.getName());

        // Subject
        Subject subject1 = new Subject("Data Structures", "DSA", 4);

        System.out.println(subject1.getName());
        System.out.println(subject1.getCode());
        System.out.println(subject1.getCredits());
        System.out.println(subject1.getSubjectInfo());

        subject1.setCredits(3);

        System.out.println(subject1.getSubjectInfo());

        // Project
        Project project1 = new Project(
                "SPEED Java Project",
                "Build a Java OOP project for SPEED"
        );

        System.out.println("Project: " + project1.getName());
        System.out.println("Description: " + project1.getDescription());
        System.out.println("Status: " + project1.getProjectStatus());

        project1.completeProject();

        System.out.println("Status after completion: " + project1.getProjectStatus());

        // Task
        Task task1 = new Task("Complete Java OOP");

        System.out.println("Task: " + task1.getTitle());
        System.out.println("Status: " + task1.getTaskStatus());

        task1.completeTask();

        System.out.println("Status after completion: " + task1.getTaskStatus());

        // Assessment
        Assessment assessment1 = new Assessment("Java OOP Test", 100);

        System.out.println("Assessment: " + assessment1.getName());
        System.out.println("Marks: " + assessment1.getMarks());
        System.out.println("Max Marks: " + assessment1.getMaxMarks());
        System.out.println("Percentage: " + assessment1.getPercentage());

        assessment1.setMarks(85);

        System.out.println("Updated Marks: " + assessment1.getMarks());
        System.out.println("Updated Percentage: " + assessment1.getPercentage());


        // Mentor
        Mentor mentor1 = new Mentor(
                "Dr. Kumar",
                "kumar@speed.com",
                "Java and AI"
        );

        mentor1.displayUserInfo();
        System.out.println("Specialization: " + mentor1.getSpecialization());

        mentor1.login();
        mentor1.guideStudent();

        // Task inheritance
        Assignment assignment1 = new Assignment("Java Assignment");
        CodingTask codingTask1 = new CodingTask("Build SPEED Feature");
        ProjectTask projectTask1 = new ProjectTask("Complete SPEED Project");

        assignment1.submitAssignment();
        codingTask1.writeCode();
        projectTask1.buildProject();
        // Polymorphism
Task taskA = new Assignment("Java Assignment");
Task taskB = new CodingTask("Build SPEED Feature");
Task taskC = new ProjectTask("Complete SPEED Project");

System.out.println("Assignment Priority: " + taskA.calculatePriority());
System.out.println("Coding Task Priority: " + taskB.calculatePriority());
System.out.println("Project Task Priority: " + taskC.calculatePriority());

// Method overloading
System.out.println("Priority with 1 day left: " + taskA.calculatePriority(1));
System.out.println("Priority with 5 days left: " + taskA.calculatePriority(5));
// Progress Calculator
StudentProgress progress = new StudentProgress(7, 10);

System.out.println(
        "Student Progress: " + progress.calculateProgress() + "%"
);
// Recommendation Engine
StudyRecommendation recommendation =
        new StudyRecommendation(35);

System.out.println(
        "Recommendation: " + recommendation.generateRecommendation()
);
// Notification Service
ConsoleNotification notification =
        new ConsoleNotification();

notification.sendNotification("Java assignment deadline is tomorrow.");
// Day 7: Collections

SPEEDData speedData = new SPEEDData();

// Add existing objects to collections
speedData.addStudent(student1);
speedData.addSubject(subject1);
speedData.addTask(task1);
speedData.addProject(project1);

// Display collection sizes
System.out.println("\n===== SPEED COLLECTIONS =====");

System.out.println("Students: " + speedData.getStudents().size());
System.out.println("Subjects: " + speedData.getSubjects().size());
System.out.println("Tasks: " + speedData.getTasks().size());
System.out.println("Projects: " + speedData.getProjects().size());

// Iterate through students
System.out.println("\n===== STUDENT LIST =====");

for (Student student : speedData.getStudents()) {
    System.out.println(student.getProfile());
}
// Day 7: HashMap registry
StudentRegistry registry = new StudentRegistry();

registry.registerStudent(student1);
registry.registerStudent(student2);
registry.registerStudent(student3);

System.out.println("\n===== STUDENT REGISTRY =====");
System.out.println("Registered students: " + registry.getStudentCount());

Student foundStudent = registry.findStudent("jash@speed.com");

if (foundStudent != null) {
    System.out.println("Found: " + foundStudent.getProfile());
}
// Day 7: HashSet
CourseRegistry courseRegistry = new CourseRegistry();

courseRegistry.addCourse("Java");
courseRegistry.addCourse("Python");
courseRegistry.addCourse("Java"); // Duplicate

System.out.println("\n===== UNIQUE COURSES =====");
System.out.println("Unique course count: " + courseRegistry.getCourseCount());

for (String course : courseRegistry.getCourses()) {
    System.out.println(course);
}
// Day 8: Exception handling
System.out.println("\n===== DAY 8: EXCEPTION HANDLING =====");
try {
    new Task("   ");
} catch (InvalidTaskException e) {
    System.out.println("Caught task error: " + e.getMessage());
} finally {
    System.out.println("Task validation finished.");
}

try {
    assessment1.setMarks(150);
} catch (InvalidMarksException e) {
    System.out.println("Caught marks error: " + e.getMessage());
}

try {
    new Student("", "bad@speed.com", "CSE", 2);
} catch (InvalidStudentException e) {
    System.out.println("Caught student error: " + e.getMessage());
}

        // Day 9: File Handling
        System.out.println("\n===== DAY 9: FILE HANDLING =====");

        StudentProgress fileProgress = new StudentProgress(7, 10);

        storage.saveData(speedData, fileProgress.calculateProgress());

        storage.displaySavedData();

    }
    
}




