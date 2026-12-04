package speed.backend.student;

import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
public class StudentProfileService {
    private final StudentProfileRepository repository;

    public StudentProfileService(StudentProfileRepository repository) {
        this.repository = repository;
    }

    public Optional<StudentProfileResponse> findById(long studentId) {
        return repository.findById(studentId);
    }
}
