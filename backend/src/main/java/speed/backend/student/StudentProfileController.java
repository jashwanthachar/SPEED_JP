package speed.backend.student;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentProfileController {
    private final StudentProfileService service;

    public StudentProfileController(StudentProfileService service) {
        this.service = service;
    }

    @GetMapping("/{studentId}")
    public ResponseEntity<StudentProfileResponse> getStudent(@PathVariable long studentId) {
        return service.findById(studentId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<StudentProfileResponse> getStudents() {
        return service.findAll();
    }

    @PostMapping
    public ResponseEntity<StudentProfileResponse> createStudent(@RequestBody StudentWriteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{studentId}")
    public ResponseEntity<StudentProfileResponse> updateStudent(@PathVariable long studentId,
            @RequestBody StudentWriteRequest request) {
        return service.update(studentId, request)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{studentId}")
    public ResponseEntity<Void> deleteStudent(@PathVariable long studentId) {
        return service.delete(studentId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @ExceptionHandler(InvalidStudentRequestException.class)
    public ResponseEntity<String> handleInvalidRequest(InvalidStudentRequestException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }

    @ExceptionHandler(DuplicateStudentEmailException.class)
    public ResponseEntity<String> handleDuplicateEmail(DuplicateStudentEmailException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler(StudentDeletionConflictException.class)
    public ResponseEntity<String> handleDeletionConflict(StudentDeletionConflictException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }
}
