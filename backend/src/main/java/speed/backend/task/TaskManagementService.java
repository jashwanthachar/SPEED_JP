package speed.backend.task;

import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import speed.backend.student.StudentProfileRepository;
import speed.exception.InvalidTaskException;
import speed.model.Task;

/** Adapts the existing console task service for the Spring REST API. */
@Service
public class TaskManagementService {
    private final StudentProfileRepository students;
    private final speed.service.TaskService tasks = new speed.service.TaskService();

    public TaskManagementService(StudentProfileRepository students) {
        this.students = students;
    }

    public List<TaskResponse> findAllByStudentId(long studentId) {
        requireStudent(studentId);
        try {
            return tasks.getForStudent(studentId).stream().map(TaskManagementService::toResponse).toList();
        } catch (SQLException | InvalidTaskException exception) {
            throw translate(exception);
        }
    }

    public TaskResponse create(long studentId, CreateTaskRequest request) {
        requireStudent(studentId);
        if (request == null || request.title() == null || request.title().isBlank()) {
            throw TaskApiException.badRequest();
        }
        try {
            Task task = new Task(request.title());
            tasks.add(studentId, task);
            return toResponse(task);
        } catch (InvalidTaskException exception) {
            throw TaskApiException.badRequest();
        } catch (SQLException exception) {
            throw translate(exception);
        }
    }

    public TaskResponse update(long studentId, long taskId, UpdateTaskRequest request) {
        requireStudent(studentId);
        if (request == null || request.title() == null || request.title().isBlank() || request.completed() == null) {
            throw TaskApiException.invalidUpdate();
        }
        Task task = findOwnedTask(studentId, taskId);
        try {
            task.setTitle(request.title());
            task.setCompleted(request.completed());
            if (!tasks.update(studentId, task)) {
                findOwnedTask(studentId, taskId);
            }
            return toResponse(task);
        } catch (InvalidTaskException exception) {
            throw TaskApiException.badRequest();
        } catch (SQLException exception) {
            throw translate(exception);
        }
    }

    public TaskResponse complete(long studentId, long taskId) {
        requireStudent(studentId);
        Task task = findOwnedTask(studentId, taskId);
        task.completeTask();
        try {
            if (!tasks.update(studentId, task)) {
                findOwnedTask(studentId, taskId);
            }
            return toResponse(task);
        } catch (SQLException exception) {
            throw translate(exception);
        }
    }

    public void delete(long studentId, long taskId) {
        requireStudent(studentId);
        findOwnedTask(studentId, taskId);
        try {
            if (!tasks.delete(studentId, taskId)) {
                throw TaskApiException.taskNotFound();
            }
        } catch (SQLException exception) {
            throw translate(exception);
        }
    }

    private void requireStudent(long studentId) {
        try {
            if (students.findById(studentId).isEmpty()) {
                throw TaskApiException.studentNotFound();
            }
        } catch (DataAccessException exception) {
            throw TaskApiException.internalError();
        }
    }

    private Task findOwnedTask(long studentId, long taskId) {
        try {
            return tasks.getForStudent(studentId).stream()
                    .filter(task -> task.getTaskId() == taskId)
                    .findFirst()
                    .orElseThrow(TaskApiException::taskNotFound);
        } catch (SQLException | InvalidTaskException exception) {
            throw translate(exception);
        }
    }

    private static TaskResponse toResponse(Task task) {
        return new TaskResponse(task.getTaskId(), task.getTitle(), task.isCompleted());
    }

    private static TaskApiException translate(Exception exception) {
        if (exception instanceof SQLException sqlException && sqlException.getSQLState() != null
                && sqlException.getSQLState().startsWith("23")) {
            return TaskApiException.conflict();
        }
        return TaskApiException.internalError();
    }
}
