package speed.backend.student;

public class DuplicateStudentEmailException extends RuntimeException {
    public DuplicateStudentEmailException() {
        super("A student with this email already exists.");
    }
}
