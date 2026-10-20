package speed.service;

import java.util.List;
import speed.model.Task;



/** Provides operations on the tasks held by SPEEDData. */
public class TaskService {
    public int countCompleted(List<Task> tasks) {
        int completed = 0;
        for (Task task : tasks) {
            if (task.isCompleted()) completed++;
        }
        return completed;
    }

    public double completionPercentage(List<Task> tasks) {
        if (tasks.isEmpty()) return 0;
        return (double) countCompleted(tasks) / tasks.size() * 100;
    }
}
