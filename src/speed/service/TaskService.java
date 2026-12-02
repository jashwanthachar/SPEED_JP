package speed.service;

import java.util.List;
import java.sql.SQLException;
import speed.exception.InvalidTaskException;
import speed.repository.TaskRepository;
import speed.model.Task;



/** Provides operations on the tasks held by SPEEDData. */
public class TaskService {
    private final TaskRepository tasks;

    public TaskService() {
        this(new TaskRepository());
    }

    public TaskService(TaskRepository tasks) {
        this.tasks = tasks;
    }

    public long add(long studentId, Task task) throws SQLException {
        return tasks.insert(studentId, task);
    }

    public List<Task> getForStudent(long studentId) throws SQLException, InvalidTaskException {
        return tasks.findAllByStudentId(studentId);
    }

    public boolean update(long studentId, Task task) throws SQLException {
        return tasks.update(studentId, task);
    }

    public boolean delete(long studentId, long taskId) throws SQLException {
        return tasks.delete(studentId, taskId);
    }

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
