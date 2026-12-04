package speed.backend.task;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students/{studentId}/tasks")
public class TaskManagementController {
    private final TaskManagementService service;

    public TaskManagementController(TaskManagementService service) {
        this.service = service;
    }

    @GetMapping
    public List<TaskResponse> getTasks(@PathVariable long studentId) {
        return service.findAllByStudentId(studentId);
    }

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@PathVariable long studentId,
            @RequestBody CreateTaskRequest request) {
        TaskResponse task = service.create(studentId, request);
        return ResponseEntity.created(URI.create("/api/students/" + studentId + "/tasks/" + task.taskId()))
                .body(task);
    }

    @PutMapping("/{taskId}")
    public TaskResponse updateTask(@PathVariable long studentId, @PathVariable long taskId,
            @RequestBody UpdateTaskRequest request) {
        return service.update(studentId, taskId, request);
    }

    @PatchMapping("/{taskId}/complete")
    public TaskResponse completeTask(@PathVariable long studentId, @PathVariable long taskId) {
        return service.complete(studentId, taskId);
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable long studentId, @PathVariable long taskId) {
        service.delete(studentId, taskId);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(TaskApiException.class)
    public ResponseEntity<String> handleTaskError(TaskApiException exception) {
        return ResponseEntity.status(exception.getStatus()).body(exception.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleInvalidJson(HttpMessageNotReadableException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("A valid task request body is required.");
    }
}
