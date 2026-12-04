package speed.backend.task;

import org.springframework.http.HttpStatus;

public class TaskApiException extends RuntimeException {
    private final HttpStatus status;

    private TaskApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public static TaskApiException badRequest() {
        return new TaskApiException(HttpStatus.BAD_REQUEST, "A non-empty task title is required.");
    }

    public static TaskApiException invalidUpdate() {
        return new TaskApiException(HttpStatus.BAD_REQUEST, "Task title and completed are required.");
    }

    public static TaskApiException studentNotFound() {
        return new TaskApiException(HttpStatus.NOT_FOUND, "Student was not found.");
    }

    public static TaskApiException taskNotFound() {
        return new TaskApiException(HttpStatus.NOT_FOUND, "Task was not found for this student.");
    }

    public static TaskApiException conflict() {
        return new TaskApiException(HttpStatus.CONFLICT, "The task conflicts with existing data.");
    }

    public static TaskApiException internalError() {
        return new TaskApiException(HttpStatus.INTERNAL_SERVER_ERROR, "The task request could not be completed.");
    }
}
