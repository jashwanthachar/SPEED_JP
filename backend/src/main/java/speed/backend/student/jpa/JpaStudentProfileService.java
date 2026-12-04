package speed.backend.student.jpa;

import java.util.Optional;

import org.springframework.stereotype.Service;
import speed.backend.student.StudentProfileResponse;

@Service
public class JpaStudentProfileService {
    private final StudentJpaRepository repository;

    public JpaStudentProfileService(StudentJpaRepository repository) {
        this.repository = repository;
    }

    public Optional<StudentProfileResponse> findById(long studentId) {
        return repository.findById(studentId)
                .map(student -> new StudentProfileResponse(
                        student.getStudentId(),
                        student.getName(),
                        student.getBranch(),
                        student.getAcademicYear()));
    }
}
