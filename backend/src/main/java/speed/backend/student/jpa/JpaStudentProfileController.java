package speed.backend.student.jpa;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import speed.backend.student.StudentProfileResponse;

@RestController
@RequestMapping("/api/jpa/students")
public class JpaStudentProfileController {
    private final JpaStudentProfileService service;

    public JpaStudentProfileController(JpaStudentProfileService service) {
        this.service = service;
    }

    @GetMapping("/{studentId}")
    public ResponseEntity<StudentProfileResponse> getStudent(@PathVariable long studentId) {
        return service.findById(studentId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
