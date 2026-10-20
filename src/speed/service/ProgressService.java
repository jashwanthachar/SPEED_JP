package speed.service;

import java.util.List;
import speed.model.Project;
import speed.model.SPEEDData;
import speed.model.StudentProgress;
import speed.model.Subject;
import speed.model.Task;



/** Calculates subject, task, project, and overall progress percentages. */
public class ProgressService {
    public double calculate(int completedTasks, int totalTasks) { return new StudentProgress(completedTasks, totalTasks).calculateProgress(); }
    public double subjectProgress(Subject subject) { return subject.getTotalTopics() == 0 ? 0 : calculate(subject.getCompletedTopics(), subject.getTotalTopics()); }
    public double taskCompletion(List<Task> tasks) {
        if (tasks.isEmpty()) return 0; int done = 0;
        for (Task task : tasks) if (task.isCompleted()) done++;
        return calculate(done, tasks.size());
    }
    public double projectProgress(Project project) { return project.getProgressPercentage(); }
    public double overallProgress(SPEEDData data) {
        double sum = 0; int count = 0;
        for (Subject subject : data.getSubjects()) { sum += subjectProgress(subject); count++; }
        if (!data.getTasks().isEmpty()) { sum += taskCompletion(data.getTasks()); count++; }
        for (Project project : data.getProjects()) { sum += projectProgress(project); count++; }
        return count == 0 ? 0 : sum / count;
    }
}
