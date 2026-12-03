package speed.repository;

import speed.model.Role;
import speed.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** JDBC persistence for login accounts. */
public class UserRepository {
    public void initializeSchema() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            String studentIdType = getStudentIdType(connection);
            String sql = "CREATE TABLE IF NOT EXISTS users ("
                    + "user_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, "
                    + "email VARCHAR(254) NOT NULL UNIQUE, password_hash VARCHAR(512) NOT NULL, "
                    + "role ENUM('STUDENT','ADMIN','MENTOR') NOT NULL, "
                    + "student_id " + studentIdType + " NULL, "
                    + "CONSTRAINT fk_users_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE SET NULL)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.executeUpdate();
            }
        }
    }

    private static String getStudentIdType(Connection connection) throws SQLException {
        String sql = "SHOW COLUMNS FROM students LIKE 'student_id'";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet definition = statement.executeQuery()) {
            if (!definition.next()) throw new SQLException("Could not find students.student_id metadata.");
            String columnType = definition.getString("Type").toUpperCase(java.util.Locale.ROOT);
            if (!columnType.matches("^(TINYINT|SMALLINT|MEDIUMINT|INT|INTEGER|BIGINT)(\\([0-9]+\\))?( UNSIGNED)?$"))
                throw new SQLException("Unsupported students.student_id type: " + columnType);
            return columnType;
        }
    }

    public void create(String email, String passwordHash, Role role, Long studentId) throws SQLException {
        String sql = "INSERT INTO users (email, password_hash, role, student_id) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setString(2, passwordHash);
            statement.setString(3, role.name());
            if (studentId == null) statement.setNull(4, java.sql.Types.BIGINT);
            else statement.setLong(4, studentId);
            statement.executeUpdate();
        }
    }

    public Account findByEmail(String email) throws SQLException {
        String sql = "SELECT email, password_hash, role, student_id FROM users WHERE email = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                long id = result.getLong("student_id");
                Long studentId = result.wasNull() ? null : id;
                return new Account(result.getString("email"), result.getString("password_hash"),
                        Role.valueOf(result.getString("role")), studentId);
            }
        }
    }

    public static Account account(String email, String hash, Role role, Long studentId) {
        return new Account(email, hash, role, studentId);
    }

    public static final class Account {
        public final String email;
        public final String passwordHash;
        public final Role role;
        public final Long studentId;
        Account(String email, String passwordHash, Role role, Long studentId) {
            this.email = email; this.passwordHash = passwordHash; this.role = role; this.studentId = studentId;
        }
    }
}
