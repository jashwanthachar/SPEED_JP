package speed.app;

import speed.exception.InvalidStudentException;
import speed.model.Student;
import speed.repository.StudentRepository;
import speed.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;

/** Explicit, opt-in smoke test for the MySQL connection and student CRUD mapping. */
public final class DatabaseConnectionTest {
    private DatabaseConnectionTest() {
    }

    public static void main(String[] args) throws SQLException, InvalidStudentException {
        try (Connection ignored = DatabaseConnection.getConnection()) {
            System.out.println("Database connection succeeded.");
        }

        StudentRepository repository = new StudentRepository();
        String email = "speed-db-test-" + UUID.randomUUID() + "@example.invalid";
        Student student = new Student("SPEED Database Test", email, "CSE", 1);
        try {
            long id = repository.insertStudent(student);
            Student loaded = repository.findStudentByEmail(email);
            if (loaded == null || loaded.getStudentId() != id || !email.equals(loaded.getEmail())) {
                throw new SQLException("Inserted test student could not be read back correctly.");
            }
            System.out.println("Student insert/read succeeded (student_id " + id + ").");
        } finally {
            repository.deleteStudentByEmail(email);
        }
    }
}
