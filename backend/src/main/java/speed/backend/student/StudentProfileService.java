package speed.backend.student;

import java.util.Optional;
import java.util.List;
import java.util.Locale;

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

    public List<StudentProfileResponse> findAll() {
        return repository.findAll();
    }

    public StudentProfileResponse create(StudentWriteRequest request) {
        ValidatedStudent student = validate(request);
        if (repository.existsByEmail(student.email())) {
            throw new DuplicateStudentEmailException();
        }
        long studentId = repository.insert(student.name(), student.email(), student.branch(), student.academicYear());
        return new StudentProfileResponse(studentId, student.name(), student.branch(), student.academicYear());
    }

    public Optional<StudentProfileResponse> update(long studentId, StudentWriteRequest request) {
        ValidatedStudent student = validate(request);
        if (repository.findById(studentId).isEmpty()) {
            return Optional.empty();
        }
        if (repository.existsByEmailForOtherStudent(student.email(), studentId)) {
            throw new DuplicateStudentEmailException();
        }
        repository.update(studentId, student.name(), student.email(), student.branch(), student.academicYear());
        return Optional.of(new StudentProfileResponse(studentId, student.name(), student.branch(),
                student.academicYear()));
    }

    public boolean delete(long studentId) {
        return repository.deleteById(studentId);
    }

    private static ValidatedStudent validate(StudentWriteRequest request) {
        if (request == null || request.name() == null || request.name().isBlank()) {
            throw new InvalidStudentRequestException("name is required.");
        }
        if (request.email() == null || request.email().isBlank()) {
            throw new InvalidStudentRequestException("email is required.");
        }
        if (request.branch() == null || request.branch().isBlank()) {
            throw new InvalidStudentRequestException("branch is required.");
        }
        if (request.academicYear() == null) {
            throw new InvalidStudentRequestException("academicYear is required.");
        }

        String branch = request.branch().trim().toUpperCase(Locale.ROOT);
        if (!List.of("AIDS", "CSE", "ISE", "ECE", "EEE", "MECH").contains(branch)) {
            throw new InvalidStudentRequestException("branch must be one of: AIDS, CSE, ISE, ECE, EEE, MECH.");
        }
        if (request.academicYear() < 1 || request.academicYear() > 4) {
            throw new InvalidStudentRequestException("academicYear must be between 1 and 4.");
        }

        return new ValidatedStudent(request.name().trim(), request.email().trim(), branch, request.academicYear());
    }

    private record ValidatedStudent(String name, String email, String branch, int academicYear) {
    }
}
