package speed.app;

import java.util.Scanner;
import speed.exception.InvalidMarksException;
import speed.exception.InvalidTaskException;
import speed.model.Assessment;
import speed.model.Goal;
import speed.model.Project;
import speed.model.SPEEDData;
import speed.model.Student;
import speed.model.StudyRecommendation;
import speed.model.Subject;
import speed.model.Task;
import speed.repository.SPEEDFileStorage;
import speed.service.ProgressService;

/** Console entry point for the S.P.E.E.D. application. */
public class Main {
    private static final Scanner INPUT = new Scanner(System.in);
    private static final SPEEDFileStorage STORAGE = new SPEEDFileStorage();
    private static final ProgressService PROGRESS = new ProgressService();

    public static void main(String[] args) {
        SPEEDData data = STORAGE.loadData();
        System.out.println("S.P.E.E.D. Console Application");
        if (STORAGE.hasSavedData()) System.out.println("Loaded saved data.");
        boolean running = true;
        while (running) {
            System.out.println("\n===== SPEED =====\n1. Student Profile\n2. Subjects\n3. Tasks\n4. Projects\n5. Assessments\n6. Progress\n7. Goals\n8. Reports\n9. Recommendations\n0. Exit");
            switch (readInt("Choose an option: ")) {
                case 1: showStudents(data); break;
                case 2: manageSubjects(data); break;
                case 3: manageTasks(data); break;
                case 4: manageProjects(data); break;
                case 5: manageAssessments(data); break;
                case 6: showProgress(data); break;
                case 7: manageGoals(data); break;
                case 8: showReport(data); break;
                case 9: showRecommendations(data); break;
                case 0: save(data); System.out.println("Saved. Goodbye!"); running = false; break;
                default: System.out.println("Choose a number from 0 to 9.");
            }
        }
    }

    private static void showStudents(SPEEDData data) {
        System.out.println("\n===== STUDENT PROFILES =====");
        if (data.getStudents().isEmpty()) System.out.println("No student profiles saved yet.");
        for (Student student : data.getStudents()) System.out.println(student.getProfile() + " | " + student.getEmail());
    }

    private static void manageSubjects(SPEEDData data) {
        System.out.println("\n===== SUBJECTS =====");
        for (int i=0;i<data.getSubjects().size();i++) { Subject s=data.getSubjects().get(i); System.out.printf("%d. %s | topics %d/%d | %.1f%%\n",i+1,s.getSubjectInfo(),s.getCompletedTopics(),s.getTotalTopics(),PROGRESS.subjectProgress(s)); }
        System.out.println("A. Add subject   U. Update topic progress   Enter. Back");
        String action=readLine("Action: ").trim();
        if(action.equalsIgnoreCase("A")) { Subject s=new Subject(readLine("Name: "),readLine("Code: "),readInt("Credits: ")); data.addSubject(s); save(data); }
        else if(action.equalsIgnoreCase("U")) { int i=readInt("Subject number: ")-1; if(valid(i,data.getSubjects().size())) { int total=readInt("Total topics: "),done=readInt("Completed topics: "); try { data.getSubjects().get(i).setTopicProgress(done,total); save(data); } catch(IllegalArgumentException e) { System.out.println(e.getMessage()); } } else System.out.println("Invalid subject number."); }
    }

    private static void manageTasks(SPEEDData data) {
        System.out.println("\n===== TASKS =====");
        for(int i=0;i<data.getTasks().size();i++) System.out.println((i+1)+". "+data.getTasks().get(i).getTaskStatus());
        System.out.println("A. Add task   D. Mark task done   Enter. Back"); String action=readLine("Action: ").trim();
        if(action.equalsIgnoreCase("A")) { try { data.addTask(new Task(readLine("Task title: "))); save(data); } catch(InvalidTaskException e) { System.out.println(e.getMessage()); } }
        else if(action.equalsIgnoreCase("D")) { int i=readInt("Task number: ")-1; if(valid(i,data.getTasks().size())) { data.getTasks().get(i).completeTask(); save(data); } else System.out.println("Invalid task number."); }
    }

    private static void manageProjects(SPEEDData data) {
        System.out.println("\n===== PROJECTS ====="); for(int i=0;i<data.getProjects().size();i++) System.out.println((i+1)+". "+data.getProjects().get(i).getProjectStatus());
        System.out.println("A. Add project   D. Mark project done   Enter. Back"); String action=readLine("Action: ").trim();
        if(action.equalsIgnoreCase("A")) { data.addProject(new Project(readLine("Project name: "),readLine("Description: "))); save(data); }
        else if(action.equalsIgnoreCase("D")) { int i=readInt("Project number: ")-1; if(valid(i,data.getProjects().size())) { data.getProjects().get(i).completeProject(); save(data); } else System.out.println("Invalid project number."); }
    }

    private static void manageAssessments(SPEEDData data) {
        System.out.println("\n===== ASSESSMENTS ====="); for(Assessment a:data.getAssessments()) System.out.printf("%s: %d/%d (%.1f%%)\n",a.getName(),a.getMarks(),a.getMaxMarks(),a.getPercentage());
        if(readLine("A. Add assessment   Enter. Back: ").trim().equalsIgnoreCase("A")) try { Assessment a=new Assessment(readLine("Name: "),readInt("Maximum marks: ")); a.setMarks(readInt("Marks scored: ")); data.addAssessment(a); save(data); } catch(InvalidMarksException e) { System.out.println(e.getMessage()); }
    }

    private static void showProgress(SPEEDData data) {
        System.out.println("\n===== PROGRESS ====="); for(Subject s:data.getSubjects()) System.out.printf("%-16s %.1f%%\n",s.getName(),PROGRESS.subjectProgress(s));
        System.out.printf("Task completion  %.1f%%\n",PROGRESS.taskCompletion(data.getTasks())); for(Project p:data.getProjects()) System.out.printf("%-16s %.1f%%\n",p.getName(),PROGRESS.projectProgress(p));
        System.out.printf("Overall          %.1f%%\n",PROGRESS.overallProgress(data));
    }

    private static void manageGoals(SPEEDData data) {
        System.out.println("\n===== GOALS ====="); for(int i=0;i<data.getGoals().size();i++) { Goal g=data.getGoals().get(i); System.out.println((i+1)+". "+g.getTitle()+(g.isCompleted()?" - Complete":" - In progress")); }
        System.out.println("A. Add goal   D. Mark goal done   Enter. Back"); String action=readLine("Action: ").trim();
        if(action.equalsIgnoreCase("A")) { try { data.addGoal(new Goal(readLine("Goal: "))); save(data); } catch(IllegalArgumentException e) { System.out.println(e.getMessage()); } }
        else if(action.equalsIgnoreCase("D")) { int i=readInt("Goal number: ")-1; if(valid(i,data.getGoals().size())) { data.getGoals().get(i).complete(); save(data); } else System.out.println("Invalid goal number."); }
    }

    private static void showReport(SPEEDData data) {
        System.out.println("\n===== SPEED REPORT =====\nStudents: "+data.getStudents().size()+" | Subjects: "+data.getSubjects().size()+"\nTasks: "+data.getTasks().size()+" | Projects: "+data.getProjects().size()+"\nAssessments: "+data.getAssessments().size()+" | Goals: "+data.getGoals().size()); showProgress(data);
    }

    private static void showRecommendations(SPEEDData data) {
        double overall=PROGRESS.overallProgress(data); System.out.printf("\nOverall progress: %.1f%%\n",overall); System.out.println(new StudyRecommendation(overall).generateRecommendation());
        for(Subject s:data.getSubjects()) if(PROGRESS.subjectProgress(s)<40) System.out.println(s.getName()+": Give this subject additional study time.");
    }

    private static void save(SPEEDData data) { STORAGE.saveData(data,PROGRESS.overallProgress(data)); }
    private static boolean valid(int i,int size) { return i>=0&&i<size; }
    private static String readLine(String prompt) { System.out.print(prompt); return INPUT.hasNextLine()?INPUT.nextLine():"0"; }
    private static int readInt(String prompt) { while(true) { try { return Integer.parseInt(readLine(prompt).trim()); } catch(NumberFormatException e) { System.out.println("Enter a whole number."); } } }
}
