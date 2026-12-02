package speed.repository;

import speed.exception.InvalidStudentException;
import speed.model.Student;
import speed.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Provides the existing in-memory student operations and JDBC persistence. */
public class StudentRepository {
    private final Map<String, Student> studentsByEmail = new HashMap<>();

    private static final String SELECT_COLUMNS = "student_id, name, email, branch, academic_year";

    /** Existing in-memory operation retained for current callers. */
    public void save(Student student) {
        studentsByEmail.put(student.getEmail(), student);
    }

    /** Existing in-memory lookup retained for current callers. */
    public Student findByEmail(String email) {
        return studentsByEmail.get(email);
    }

    /** Existing in-memory count retained for current callers. */
    public int count() {
        return studentsByEmail.size();
    }

    public long insertStudent(Student student) throws SQLException {
        String sql = "INSERT INTO students (name, email, branch, academic_year) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindStudent(statement, student);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Insert succeeded but no student_id was returned.");
                long id = keys.getLong(1);
                student.setStudentId(id);
                return id;
            }
        }
    }

    public Student findStudentByEmail(String email) throws SQLException, InvalidStudentException {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM students WHERE email = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet results = statement.executeQuery()) {
                return results.next() ? mapStudent(results) : null;
            }
        }
    }

    public List<Student> getAllStudents() throws SQLException, InvalidStudentException {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM students ORDER BY student_id";
        List<Student> students = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) students.add(mapStudent(results));
        }
        return students;
    }

    public int countStudents() throws SQLException {
        String sql = "SELECT COUNT(*) FROM students";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            return results.next() ? results.getInt(1) : 0;
        }
    }

    public boolean updateStudent(Student student) throws SQLException {
        String where = student.getStudentId() > 0 ? "student_id = ?" : "email = ?";
        String sql = "UPDATE students SET name = ?, email = ?, branch = ?, academic_year = ? WHERE " + where;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindStudent(statement, student);
            if (student.getStudentId() > 0) statement.setLong(5, student.getStudentId());
            else statement.setString(5, student.getEmail());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteStudentByEmail(String email) throws SQLException {
        String sql = "DELETE FROM students WHERE email = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            return statement.executeUpdate() > 0;
        }
    }

    private static void bindStudent(PreparedStatement statement, Student student) throws SQLException {
        statement.setString(1, student.getName());
        statement.setString(2, student.getEmail());
        statement.setString(3, student.getBranch());
        statement.setInt(4, student.getYear());
    }

    private static Student mapStudent(ResultSet result) throws SQLException, InvalidStudentException {
        return new Student(result.getLong("student_id"), result.getString("name"),
                result.getString("email"), result.getString("branch"),
                result.getInt("academic_year"));
    }
}
