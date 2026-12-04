package speed.backend.student;

public class InvalidStudentRequestException extends RuntimeException {
    public InvalidStudentRequestException(String message) {
        super(message);
    }
}
