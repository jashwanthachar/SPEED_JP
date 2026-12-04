package speed.backend.student;

public record StudentWriteRequest(String name, String email, String branch, Integer academicYear) {
}
