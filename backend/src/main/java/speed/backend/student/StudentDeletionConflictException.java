package speed.backend.student;

public class StudentDeletionConflictException extends RuntimeException {
    public StudentDeletionConflictException() {
        super("This student has dependent records and cannot be deleted.");
    }

    public StudentDeletionConflictException(Throwable cause) {
        super("This student has dependent records and cannot be deleted.", cause);
    }
}
