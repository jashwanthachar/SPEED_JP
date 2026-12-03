package speed.app;

import java.util.Scanner;
import speed.exception.InvalidMarksException;
import speed.exception.InvalidStudentException;
import speed.exception.InvalidTaskException;
import speed.model.Assessment;
import speed.model.Goal;
import speed.model.Project;
import speed.model.Role;
import speed.model.Session;
import speed.model.SPEEDData;
import speed.model.Student;
import speed.model.StudyRecommendation;
import speed.model.Subject;
import speed.model.Task;
import speed.repository.SPEEDFileStorage;
import speed.service.ProgressService;
import speed.service.StudentService;
import speed.service.SubjectService;
import speed.service.TaskService;
import speed.service.ProjectService;
import speed.service.AssessmentService;
import speed.service.GoalService;
import speed.service.AuthenticationService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Console entry point for the S.P.E.E.D. application. */
public class Main {
    private static final Scanner INPUT = new Scanner(System.in);
    private static final SPEEDFileStorage STORAGE = new SPEEDFileStorage();
    private static final ProgressService PROGRESS = new ProgressService();
    private static final StudentService STUDENTS = new StudentService();
    private static final SubjectService SUBJECTS = new SubjectService();
    private static final TaskService TASKS = new TaskService();
    private static final ProjectService PROJECTS = new ProjectService();
    private static final AssessmentService ASSESSMENTS = new AssessmentService();
    private static final GoalService GOALS = new GoalService();
    private static final AuthenticationService AUTH = new AuthenticationService();
    private static final List<Subject> LEGACY_SUBJECTS = new ArrayList<>();
    private static final List<Task> LEGACY_TASKS = new ArrayList<>();
    private static final List<Project> LEGACY_PROJECTS = new ArrayList<>();
    private static final List<Assessment> LEGACY_ASSESSMENTS = new ArrayList<>();
    private static final List<Goal> LEGACY_GOALS = new ArrayList<>();
    private static boolean legacySubjectsImported;
    private static boolean legacyTasksImported;
    private static boolean legacyProjectsImported;
    private static boolean legacyAssessmentsImported;
    private static boolean legacyGoalsImported;

    public static void main(String[] args) {
        final Session session;
        try {
            AUTH.initialize();
            session = authenticate();
            if (session == null) return;
        } catch (SQLException | IllegalArgumentException e) {
            System.out.println("Authentication unavailable: " + e.getMessage());
            return;
        }
        SPEEDData data = STORAGE.loadData();
        LEGACY_SUBJECTS.addAll(data.getSubjects());
        LEGACY_TASKS.addAll(data.getTasks());
        LEGACY_PROJECTS.addAll(data.getProjects());
        LEGACY_ASSESSMENTS.addAll(data.getAssessments());
        LEGACY_GOALS.addAll(data.getGoals());
        try {
            migrateLegacyStudents(data);
            data.getStudents().clear();
        } catch (SQLException | InvalidStudentException e) {
            System.out.println("Unable to load students from the database: " + e.getMessage());
            return;
        }
        System.out.println("S.P.E.E.D. Console Application | " + session.getRole() + " | " + session.getEmail());
        if (STORAGE.hasSavedData()) System.out.println("Loaded saved data.");
        boolean running = true;
        while (running) {
            printMenu(session);
            switch (readInt("Choose an option: ")) {
                case 1: if (session.getRole() != Role.STUDENT) manageStudents(); else showStudentProfile(session); break;
                case 2: manageSubjects(data, session); break;
                case 3: manageTasks(data, session); break;
                case 4: manageProjects(data, session); break;
                case 5: manageAssessments(data, session); break;
                case 6: showProgress(data, session); break;
                case 7: manageGoals(data, session); break;
                case 8: if (session.getRole() != Role.STUDENT) showReport(data); else showStudentProgress(data, session); break;
                case 9: showRecommendations(data, session); break;
                case 0: save(data); System.out.println("Saved. Goodbye!"); running = false; break;
                default: System.out.println("Choose a number from 0 to 9.");
            }
        }
    }

    private static Session authenticate() throws SQLException {
        while (true) {
            System.out.println("\n1. Login\n2. Register account\n0. Exit");
            int option = readInt("Choose: ");
            if (option == 0) return null;
            if (option == 1) {
                String email = readLine("Email: ").trim();
                char[] password = readLine("Password: ").toCharArray();
                Session session = AUTH.login(email, password);
                java.util.Arrays.fill(password, '\0');
                if (session != null) return session;
                System.out.println("Invalid email or password.");
            } else if (option == 2) {
                try {
                    String email = readLine("Email: ").trim();
                    char[] password = readLine("Password (8+ characters): ").toCharArray();
                    System.out.println("Role: 1. Student  2. Admin  3. Mentor");
                    int roleChoice = readInt("Choose role: ");
                    Role role = roleChoice == 1 ? Role.STUDENT : roleChoice == 2 ? Role.ADMIN : roleChoice == 3 ? Role.MENTOR : null;
                    if (role == null) { java.util.Arrays.fill(password, '\0'); System.out.println("Invalid role."); continue; }
                    Long studentId = null;
                    if (role == Role.STUDENT) {
                        Student student;
                        try { student = STUDENTS.findByEmail(readLine("Existing student profile email: ").trim()); }
                        catch (InvalidStudentException e) { throw new IllegalArgumentException(e.getMessage()); }
                        if (student == null) { java.util.Arrays.fill(password, '\0'); System.out.println("Create the student profile first (menu requires staff account)."); continue; }
                        studentId = student.getStudentId();
                    }
                    AUTH.register(email, password, role, studentId);
                    java.util.Arrays.fill(password, '\0');
                    System.out.println("Account created. Please log in.");
                } catch (IllegalArgumentException | SQLException e) {
                    System.out.println("Registration failed: " + e.getMessage());
                }
            } else System.out.println("Choose 0, 1, or 2.");
        }
    }

    private static void printMenu(Session session) {
        String actions = session.getRole() == Role.STUDENT
                ? "1. My Profile\n2. My Subjects\n3. My Tasks\n4. My Projects\n5. My Assessments\n6. My Progress\n7. My Goals\n8. My Report\n9. Recommendations\n0. Exit"
                : "1. Student Profiles\n2. Subjects\n3. Tasks\n4. Projects\n5. Assessments\n6. Progress\n7. Goals\n8. Reports\n9. Recommendations\n0. Exit";
        System.out.println("\n===== SPEED =====\n" + actions);
    }

    private static void showStudentProfile(Session session) {
        try {
            List<Student> students = STUDENTS.getAllStudents();
            for (Student student : students) if (student.getStudentId() == session.getStudentId()) { displayStudent(student); return; }
            System.out.println("Linked student profile is unavailable.");
        } catch (SQLException | InvalidStudentException e) { showDatabaseError(e); }
    }

    private static void showStudentProgress(SPEEDData data, Session session) {
        try {
            loadStudentAcademicData(data, session.getStudentId());
            loadStudentProjects(data, session.getStudentId());
            loadStudentAssessments(data, session.getStudentId());
            loadStudentGoals(data, session.getStudentId());
            showProgress(data, session);
        } catch (SQLException | InvalidTaskException | InvalidMarksException e) { showDatabaseError(e); }
    }

    private static void manageStudents() {
        System.out.println("\n===== STUDENT PROFILES =====");
        try {
            displayStudents(STUDENTS.getAllStudents());
        } catch (SQLException | InvalidStudentException e) {
            showDatabaseError(e);
            return;
        }

        System.out.println("A. Register   S. Search   U. Update   D. Delete   Enter. Back");
        String action = readLine("Action: ").trim();
        try {
            if (action.equalsIgnoreCase("A")) {
                Student student = new Student(readLine("Name: "), readLine("Email: "),
                        readLine("Branch (AIDS/CSE/ISE/ECE/EEE/MECH): "), readInt("Academic year (1-4): "));
                STUDENTS.register(student);
                System.out.println("Student registered successfully.");
            } else if (action.equalsIgnoreCase("S")) {
                Student student = STUDENTS.findByEmail(readLine("Email: ").trim());
                if (student == null) System.out.println("Student not found.");
                else displayStudent(student);
            } else if (action.equalsIgnoreCase("U")) {
                String email = readLine("Current email: ").trim();
                Student current = STUDENTS.findByEmail(email);
                if (current == null) {
                    System.out.println("Student not found.");
                } else {
                    Student updated = new Student(current.getStudentId(), readLine("Name: "),
                            readLine("Email: "), readLine("Branch (AIDS/CSE/ISE/ECE/EEE/MECH): "),
                            readInt("Academic year (1-4): "));
                    if (STUDENTS.update(updated)) System.out.println("Student updated successfully.");
                    else System.out.println("Student was not updated.");
                }
            } else if (action.equalsIgnoreCase("D")) {
                if (STUDENTS.deleteByEmail(readLine("Email to delete: ").trim()))
                    System.out.println("Student deleted successfully.");
                else System.out.println("Student not found.");
            }
        } catch (InvalidStudentException e) {
            System.out.println("Invalid student: " + e.getMessage());
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private static void displayStudents(List<Student> students) {
        if (students.isEmpty()) System.out.println("No student profiles saved yet.");
        for (Student student : students) displayStudent(student);
    }

    private static void displayStudent(Student student) {
        System.out.println(student.getProfile() + " | " + student.getEmail());
    }

    private static void migrateLegacyStudents(SPEEDData data) throws SQLException, InvalidStudentException {
        for (Student student : data.getStudents()) {
            if (STUDENTS.findByEmail(student.getEmail()) == null) STUDENTS.register(student);
        }
    }

    private static void showDatabaseError(Exception error) {
        System.out.println("Database operation failed: " + error.getMessage());
    }

    private static void manageSubjects(SPEEDData data, Session session) {
        long studentId = selectStudentId(session);
        if (studentId <= 0) return;
        try {
            loadStudentAcademicData(data, studentId);
        } catch (SQLException | InvalidTaskException e) {
            showDatabaseError(e);
            return;
        }
        System.out.println("\n===== SUBJECTS =====");
        for (int i=0;i<data.getSubjects().size();i++) { Subject s=data.getSubjects().get(i); System.out.printf("%d. [id %d] %s | topics %d/%d | %.1f%%\n",i+1,s.getSubjectId(),s.getSubjectInfo(),s.getCompletedTopics(),s.getTotalTopics(),PROGRESS.subjectProgress(s)); }
        System.out.println("A. Add   U. Update topic progress   E. Edit   D. Delete   Enter. Back");
        String action=readLine("Action: ").trim();
        try {
            if (action.equalsIgnoreCase("A")) {
                Subject subject = new Subject(readLine("Name: "), readLine("Code: "), readInt("Credits: "));
                SUBJECTS.add(studentId, subject);
                reloadStudentAcademicData(data, studentId);
                save(data);
                System.out.println("Subject saved.");
            } else if (action.equalsIgnoreCase("U") || action.equalsIgnoreCase("E")) {
                int index = readInt("Subject number: ") - 1;
                if (!valid(index, data.getSubjects().size())) {
                    System.out.println("Invalid subject number.");
                    return;
                }
                Subject existing = data.getSubjects().get(index);
                if (action.equalsIgnoreCase("U")) {
                    int total = readInt("Total topics: ");
                    int done = readInt("Completed topics: ");
                    existing.setTopicProgress(done, total);
                } else {
                    Subject edited = new Subject(existing.getSubjectId(), readLine("Name: "),
                            readLine("Code: "), readInt("Credits: "));
                    edited.setTopicProgress(existing.getCompletedTopics(), existing.getTotalTopics());
                    existing = edited;
                }
                if (SUBJECTS.update(studentId, existing)) {
                    reloadStudentAcademicData(data, studentId);
                    save(data);
                    System.out.println("Subject updated.");
                } else System.out.println("Subject not found for this student.");
            } else if (action.equalsIgnoreCase("D")) {
                int index = readInt("Subject number: ") - 1;
                if (!valid(index, data.getSubjects().size())) {
                    System.out.println("Invalid subject number.");
                    return;
                }
                if (SUBJECTS.delete(studentId, data.getSubjects().get(index).getSubjectId())) {
                    reloadStudentAcademicData(data, studentId);
                    save(data);
                    System.out.println("Subject deleted.");
                } else System.out.println("Subject not found for this student.");
            }
        } catch (SQLException | IllegalArgumentException e) {
            showDatabaseError(e);
        } catch (InvalidTaskException e) {
            showDatabaseError(e);
        }
    }

    private static void manageTasks(SPEEDData data, Session session) {
        long studentId = selectStudentId(session);
        if (studentId <= 0) return;
        try {
            loadStudentAcademicData(data, studentId);
        } catch (SQLException | InvalidTaskException e) {
            showDatabaseError(e);
            return;
        }
        System.out.println("\n===== TASKS =====");
        for(int i=0;i<data.getTasks().size();i++) System.out.println((i+1)+". [id "+data.getTasks().get(i).getTaskId()+"] "+data.getTasks().get(i).getTaskStatus());
        System.out.println("A. Add   D. Mark done   U. Update title   X. Delete   Enter. Back");
        String action=readLine("Action: ").trim();
        try {
            if (action.equalsIgnoreCase("A")) {
                TASKS.add(studentId, new Task(readLine("Task title: ")));
            } else if (action.equalsIgnoreCase("D") || action.equalsIgnoreCase("U") || action.equalsIgnoreCase("X")) {
                int index = readInt("Task number: ") - 1;
                if (!valid(index, data.getTasks().size())) {
                    System.out.println("Invalid task number.");
                    return;
                }
                Task task = data.getTasks().get(index);
                if (action.equalsIgnoreCase("X")) {
                    if (!TASKS.delete(studentId, task.getTaskId())) {
                        System.out.println("Task not found for this student.");
                        return;
                    }
                } else {
                    if (action.equalsIgnoreCase("D")) task.completeTask();
                    else task.setTitle(readLine("New task title: "));
                    if (!TASKS.update(studentId, task)) {
                        System.out.println("Task not found for this student.");
                        return;
                    }
                }
            } else return;
            reloadStudentAcademicData(data, studentId);
            save(data);
            System.out.println("Task saved.");
        } catch (SQLException | InvalidTaskException e) {
            showDatabaseError(e);
        }
    }

    private static long selectStudentId(Session session) {
        if (session.getRole() == Role.STUDENT) return session.getStudentId() == null ? -1 : session.getStudentId();
        try {
            List<Student> students = STUDENTS.getAllStudents();
            if (students.isEmpty()) {
                System.out.println("Register a student before adding subjects or tasks.");
                return -1;
            }
            System.out.println("Choose the student who owns these records:");
            for (Student student : students) {
                System.out.println(student.getEmail() + " | " + student.getProfile() + " | ID " + student.getStudentId());
            }
            if (students.size() == 1) return students.get(0).getStudentId();
            String email = readLine("Student email: ").trim();
            for (Student student : students) {
                if (student.getEmail().equalsIgnoreCase(email)) return student.getStudentId();
            }
            System.out.println("Student not found.");
        } catch (SQLException | InvalidStudentException e) {
            showDatabaseError(e);
        }
        return -1;
    }

    private static void loadStudentAcademicData(SPEEDData data, long studentId) throws SQLException, InvalidTaskException {
        List<Subject> savedSubjects = SUBJECTS.getForStudent(studentId);
        if (!legacySubjectsImported) {
            if (savedSubjects.isEmpty()) {
                for (Subject legacy : LEGACY_SUBJECTS) {
                    Subject copy = new Subject(legacy.getName(), legacy.getCode(), legacy.getCredits());
                    copy.setTopicProgress(legacy.getCompletedTopics(), legacy.getTotalTopics());
                    SUBJECTS.add(studentId, copy);
                }
                savedSubjects = SUBJECTS.getForStudent(studentId);
            }
            legacySubjectsImported = true;
        }
        List<Task> savedTasks = TASKS.getForStudent(studentId);
        if (!legacyTasksImported) {
            if (savedTasks.isEmpty()) {
                for (Task legacy : LEGACY_TASKS) {
                    Task copy = new Task(legacy.getTitle());
                    copy.setCompleted(legacy.isCompleted());
                    TASKS.add(studentId, copy);
                }
                savedTasks = TASKS.getForStudent(studentId);
            }
            legacyTasksImported = true;
        }
        data.getSubjects().clear();
        data.getSubjects().addAll(savedSubjects);
        data.getTasks().clear();
        data.getTasks().addAll(savedTasks);
    }

    private static void reloadStudentAcademicData(SPEEDData data, long studentId) throws SQLException, InvalidTaskException {
        data.getSubjects().clear();
        data.getSubjects().addAll(SUBJECTS.getForStudent(studentId));
        data.getTasks().clear();
        data.getTasks().addAll(TASKS.getForStudent(studentId));
    }

    private static void loadStudentProjects(SPEEDData data, long studentId) throws SQLException {
        List<Project> saved = PROJECTS.getForStudent(studentId);
        if (!legacyProjectsImported) {
            if (saved.isEmpty()) {
                for (Project legacy : LEGACY_PROJECTS) {
                    PROJECTS.add(studentId, new Project(0, legacy.getName(), legacy.getDescription(), legacy.isCompleted()));
                }
                saved = PROJECTS.getForStudent(studentId);
            }
            legacyProjectsImported = true;
        }
        data.getProjects().clear();
        data.getProjects().addAll(saved);
    }

    private static void reloadStudentProjects(SPEEDData data, long studentId) throws SQLException {
        data.getProjects().clear();
        data.getProjects().addAll(PROJECTS.getForStudent(studentId));
    }

    private static void loadStudentAssessments(SPEEDData data, long studentId) throws SQLException, InvalidMarksException {
        List<Assessment> saved = ASSESSMENTS.getForStudent(studentId);
        if (!legacyAssessmentsImported) {
            if (saved.isEmpty()) {
                for (Assessment legacy : LEGACY_ASSESSMENTS) {
                    Assessment copy = new Assessment(legacy.getName(), legacy.getMaxMarks());
                    copy.setMarks(legacy.getMarks());
                    ASSESSMENTS.add(studentId, copy);
                }
                saved = ASSESSMENTS.getForStudent(studentId);
            }
            legacyAssessmentsImported = true;
        }
        data.getAssessments().clear();
        data.getAssessments().addAll(saved);
    }

    private static void reloadStudentAssessments(SPEEDData data, long studentId) throws SQLException, InvalidMarksException {
        data.getAssessments().clear();
        data.getAssessments().addAll(ASSESSMENTS.getForStudent(studentId));
    }

    private static void loadStudentGoals(SPEEDData data, long studentId) throws SQLException {
        List<Goal> saved = GOALS.getForStudent(studentId);
        if (!legacyGoalsImported) {
            if (saved.isEmpty()) {
                for (Goal legacy : LEGACY_GOALS) {
                    GOALS.add(studentId, new Goal(0, legacy.getTitle(), legacy.isCompleted()));
                }
                saved = GOALS.getForStudent(studentId);
            }
            legacyGoalsImported = true;
        }
        data.getGoals().clear();
        data.getGoals().addAll(saved);
    }

    private static void reloadStudentGoals(SPEEDData data, long studentId) throws SQLException {
        data.getGoals().clear();
        data.getGoals().addAll(GOALS.getForStudent(studentId));
    }

    private static void manageProjects(SPEEDData data, Session session) {
        long studentId = selectStudentId(session);
        if (studentId <= 0) return;
        try {
            loadStudentProjects(data, studentId);
            System.out.println("\n===== PROJECTS =====");
            for (int i = 0; i < data.getProjects().size(); i++) {
                Project project = data.getProjects().get(i);
                System.out.println((i + 1) + ". [id " + project.getProjectId() + "] " + project.getProjectStatus());
            }
            System.out.println("A. Add   D. Mark done   U. Update   X. Delete   Enter. Back");
            String action = readLine("Action: ").trim();
            if (action.equalsIgnoreCase("A")) {
                PROJECTS.add(studentId, new Project(readLine("Project name: "), readLine("Description: ")));
            } else if (action.equalsIgnoreCase("D") || action.equalsIgnoreCase("U") || action.equalsIgnoreCase("X")) {
                int index = readInt("Project number: ") - 1;
                if (!valid(index, data.getProjects().size())) {
                    System.out.println("Invalid project number.");
                    return;
                }
                Project project = data.getProjects().get(index);
                if (action.equalsIgnoreCase("X")) {
                    if (!PROJECTS.delete(studentId, project.getProjectId())) {
                        System.out.println("Project not found for this student.");
                        return;
                    }
                } else {
                    if (action.equalsIgnoreCase("D")) project.completeProject();
                    else {
                        project = new Project(project.getProjectId(), readLine("Project name: "),
                                readLine("Description: "), project.isCompleted());
                    }
                    if (!PROJECTS.update(studentId, project)) {
                        System.out.println("Project not found for this student.");
                        return;
                    }
                }
            } else return;
            reloadStudentProjects(data, studentId);
            save(data);
            System.out.println("Project saved.");
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private static void manageAssessments(SPEEDData data, Session session) {
        long studentId = selectStudentId(session);
        if (studentId <= 0) return;
        try {
            loadStudentAssessments(data, studentId);
            System.out.println("\n===== ASSESSMENTS =====");
            for (int i = 0; i < data.getAssessments().size(); i++) {
                Assessment assessment = data.getAssessments().get(i);
                System.out.printf("%d. [id %d] %s: %d/%d (%.1f%%)\n", i + 1, assessment.getAssessmentId(),
                        assessment.getName(), assessment.getMarks(), assessment.getMaxMarks(), assessment.getPercentage());
            }
            System.out.println("A. Add   U. Update   D. Delete   Enter. Back");
            String action = readLine("Action: ").trim();
            if (action.equalsIgnoreCase("A")) {
                Assessment assessment = new Assessment(readLine("Name: "), readInt("Maximum marks: "));
                assessment.setMarks(readInt("Marks scored: "));
                ASSESSMENTS.add(studentId, assessment);
            } else if (action.equalsIgnoreCase("U") || action.equalsIgnoreCase("D")) {
                int index = readInt("Assessment number: ") - 1;
                if (!valid(index, data.getAssessments().size())) {
                    System.out.println("Invalid assessment number.");
                    return;
                }
                Assessment current = data.getAssessments().get(index);
                if (action.equalsIgnoreCase("D")) {
                    if (!ASSESSMENTS.delete(studentId, current.getAssessmentId())) {
                        System.out.println("Assessment not found for this student.");
                        return;
                    }
                } else {
                    Assessment updated = new Assessment(current.getAssessmentId(), readLine("Name: "),
                            readInt("Maximum marks: "), 0);
                    updated.setMarks(readInt("Marks scored: "));
                    if (!ASSESSMENTS.update(studentId, updated)) {
                        System.out.println("Assessment not found for this student.");
                        return;
                    }
                }
            } else return;
            reloadStudentAssessments(data, studentId);
            save(data);
            System.out.println("Assessment saved.");
        } catch (SQLException | InvalidMarksException e) {
            showDatabaseError(e);
        }
    }

    private static void showProgress(SPEEDData data, Session session) {
        if (session.getRole() == Role.STUDENT) {
            try { loadStudentAcademicData(data, session.getStudentId()); loadStudentProjects(data, session.getStudentId()); }
            catch (SQLException | InvalidTaskException e) { showDatabaseError(e); return; }
        }
        System.out.println("\n===== PROGRESS ====="); for(Subject s:data.getSubjects()) System.out.printf("%-16s %.1f%%\n",s.getName(),PROGRESS.subjectProgress(s));
        System.out.printf("Task completion  %.1f%%\n",PROGRESS.taskCompletion(data.getTasks())); for(Project p:data.getProjects()) System.out.printf("%-16s %.1f%%\n",p.getName(),PROGRESS.projectProgress(p));
        System.out.printf("Overall          %.1f%%\n",PROGRESS.overallProgress(data));
    }

    private static void manageGoals(SPEEDData data, Session session) {
        long studentId = selectStudentId(session);
        if (studentId <= 0) return;
        try {
            loadStudentGoals(data, studentId);
            System.out.println("\n===== GOALS =====");
            for (int i = 0; i < data.getGoals().size(); i++) {
                Goal goal = data.getGoals().get(i);
                System.out.println((i + 1) + ". [id " + goal.getGoalId() + "] " + goal.getTitle()
                        + (goal.isCompleted() ? " - Complete" : " - In progress"));
            }
            System.out.println("A. Add   D. Mark done   U. Update   X. Delete   Enter. Back");
            String action = readLine("Action: ").trim();
            if (action.equalsIgnoreCase("A")) {
                GOALS.add(studentId, new Goal(readLine("Goal: ")));
            } else if (action.equalsIgnoreCase("D") || action.equalsIgnoreCase("U") || action.equalsIgnoreCase("X")) {
                int index = readInt("Goal number: ") - 1;
                if (!valid(index, data.getGoals().size())) {
                    System.out.println("Invalid goal number.");
                    return;
                }
                Goal current = data.getGoals().get(index);
                if (action.equalsIgnoreCase("X")) {
                    if (!GOALS.delete(studentId, current.getGoalId())) {
                        System.out.println("Goal not found for this student.");
                        return;
                    }
                } else {
                    Goal updated = action.equalsIgnoreCase("D")
                            ? new Goal(current.getGoalId(), current.getTitle(), true)
                            : new Goal(current.getGoalId(), readLine("New goal title: "), current.isCompleted());
                    if (!GOALS.update(studentId, updated)) {
                        System.out.println("Goal not found for this student.");
                        return;
                    }
                }
            } else return;
            reloadStudentGoals(data, studentId);
            save(data);
            System.out.println("Goal saved.");
        } catch (SQLException | IllegalArgumentException e) {
            showDatabaseError(e);
        }
    }

    private static void showReport(SPEEDData data) {
        int studentCount;
        try {
            studentCount = STUDENTS.getStudentCount();
        } catch (SQLException e) {
            showDatabaseError(e);
            studentCount = -1;
        }
        String students = studentCount < 0 ? "Unavailable" : String.valueOf(studentCount);
        System.out.println("\n===== SPEED REPORT =====\nStudents: "+students+" | Subjects: "+data.getSubjects().size()+"\nTasks: "+data.getTasks().size()+" | Projects: "+data.getProjects().size()+"\nAssessments: "+data.getAssessments().size()+" | Goals: "+data.getGoals().size());
    }

    private static void showRecommendations(SPEEDData data, Session session) {
        if (session.getRole() == Role.STUDENT) {
            try { loadStudentAcademicData(data, session.getStudentId()); loadStudentProjects(data, session.getStudentId()); }
            catch (SQLException | InvalidTaskException e) { showDatabaseError(e); return; }
        }
        double overall=PROGRESS.overallProgress(data); System.out.printf("\nOverall progress: %.1f%%\n",overall); System.out.println(new StudyRecommendation(overall).generateRecommendation());
        for(Subject s:data.getSubjects()) if(PROGRESS.subjectProgress(s)<40) System.out.println(s.getName()+": Give this subject additional study time.");
    }

    private static void save(SPEEDData data) { STORAGE.saveData(data,PROGRESS.overallProgress(data)); }
    private static boolean valid(int i,int size) { return i>=0&&i<size; }
    private static String readLine(String prompt) { System.out.print(prompt); return INPUT.hasNextLine()?INPUT.nextLine():"0"; }
    private static int readInt(String prompt) { while(true) { try { return Integer.parseInt(readLine(prompt).trim()); } catch(NumberFormatException e) { System.out.println("Enter a whole number."); } } }
}
