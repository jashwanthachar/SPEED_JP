package speed.repository;

import speed.exception.InvalidMarksException;
import speed.exception.InvalidStudentException;
import speed.exception.InvalidTaskException;
import speed.model.*;


import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class SPEEDFileStorage {

    private final String filePath = "data/speed-data.txt";

    public boolean hasSavedData() {
        return new File(filePath).isFile();
    }

    public void saveData(SPEEDData data, double progress) {
        File directory = new File("data");
        if (!directory.exists() && !directory.mkdirs()) {
            System.out.println("Error creating data directory.");
            return;
        }

        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write("===== STUDENTS =====\n");
            for (Student student : data.getStudents()) {
                writer.write(student.getName() + " | " + student.getEmail() + " | " +
                        student.getCourse() + " | " + student.getYear() + "\n");
            }

            writer.write("\n===== SUBJECTS =====\n");
            for (Subject subject : data.getSubjects()) {
                writer.write(subject.getName() + " | " + subject.getCode() + " | " +
                        subject.getCredits() + " | " + subject.getCompletedTopics() + " | " + subject.getTotalTopics() + "\n");
            }

            writer.write("\n===== TASKS =====\n");
            for (Task task : data.getTasks()) {
                writer.write(task.getTitle() + " | " + task.isCompleted() + "\n");
            }

            writer.write("\n===== PROJECTS =====\n");
            for (Project project : data.getProjects()) writer.write(project.getName() + " | " + project.getDescription() + " | " + project.isCompleted() + "\n");
            writer.write("\n===== ASSESSMENTS =====\n");
            for (Assessment assessment : data.getAssessments()) writer.write(assessment.getName() + " | " + assessment.getMarks() + " | " + assessment.getMaxMarks() + "\n");
            writer.write("\n===== GOALS =====\n");
            for (Goal goal : data.getGoals()) writer.write(goal.getTitle() + " | " + goal.isCompleted() + "\n");
            writer.write("\n===== PROGRESS =====\n");
            writer.write("Progress: " + progress + "%\n");
            System.out.println("SPEED data saved successfully.");
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    public SPEEDData loadData() {
        SPEEDData data = new SPEEDData();
        if (!hasSavedData()) {
            return data;
        }

        String section = "";
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (line.startsWith("=====")) {
                    section = line;
                    continue;
                }
                String[] fields = line.split("\\s*\\|\\s*");
                switch (section) {
                    case "===== STUDENTS =====":
                        if (fields.length == 4) {
                            data.addStudent(new Student(fields[0], fields[1], fields[2], Integer.parseInt(fields[3])));
                        }
                        break;
                    case "===== SUBJECTS =====":
                        if (fields.length >= 3) {
                            Subject subject = new Subject(fields[0], fields[1], Integer.parseInt(fields[2]));
                            if (fields.length >= 5) subject.setTopicProgress(Integer.parseInt(fields[3]), Integer.parseInt(fields[4]));
                            data.addSubject(subject);
                        }
                        break;
                    case "===== TASKS =====":
                        if (fields.length == 2) {
                            Task task = new Task(fields[0]);
                            if (Boolean.parseBoolean(fields[1])) task.completeTask();
                            data.addTask(task);
                        }
                        break;
                    case "===== PROJECTS =====":
                        if (fields.length >= 3) {
                            Project project = new Project(fields[0], fields[1]);
                            if (Boolean.parseBoolean(fields[2])) project.completeProject();
                            data.addProject(project);
                        }
                        break;
                    case "===== ASSESSMENTS =====":
                        if (fields.length == 3) {
                            Assessment assessment = new Assessment(fields[0], Integer.parseInt(fields[2]));
                            assessment.setMarks(Integer.parseInt(fields[1]));
                            data.addAssessment(assessment);
                        }
                        break;
                    case "===== GOALS =====":
                        if (fields.length >= 2) {
                            Goal goal = new Goal(fields[0]);
                            if (Boolean.parseBoolean(fields[1])) goal.complete();
                            data.addGoal(goal);
                        }
                        break;
                    case "===== PROGRESS =====":
                        break;
                    default:
                        break;
                }
            }
        } catch (IOException | NumberFormatException | InvalidStudentException | InvalidTaskException | InvalidMarksException e) {
            System.out.println("Error loading saved data: " + e.getMessage());
        }
        return data;
    }

    public double loadProgress() {
        if (!hasSavedData()) return 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("Progress:")) {
                    return Double.parseDouble(line.substring("Progress:".length()).replace("%", "").trim());
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading progress: " + e.getMessage());
        }
        return 0;
    }

    public void displaySavedData() {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            System.out.println("\n===== SAVED SPEED DATA =====");
            while ((line = reader.readLine()) != null) System.out.println(line);
        } catch (IOException e) {
            System.out.println("Error reading data: " + e.getMessage());
        }
    }
}
