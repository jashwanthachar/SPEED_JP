package speed.repository;

import speed.model.Subject;
import speed.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** JDBC persistence for subjects owned by a student. */
public class SubjectRepository {
    public long insert(long studentId, Subject subject) throws SQLException {
        String sql = "INSERT INTO subjects (student_id, name, code, credits, completed_topics, total_topics) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, studentId);
            statement.setString(2, subject.getName());
            statement.setString(3, subject.getCode());
            statement.setInt(4, subject.getCredits());
            statement.setInt(5, subject.getCompletedTopics());
            statement.setInt(6, subject.getTotalTopics());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Subject insert returned no generated subject_id.");
                long subjectId = keys.getLong(1);
                subject.setSubjectId(subjectId);
                return subjectId;
            }
        }
    }

    public List<Subject> findAllByStudentId(long studentId) throws SQLException {
        String sql = "SELECT subject_id, name, code, credits, completed_topics, total_topics FROM subjects WHERE student_id = ? ORDER BY subject_id";
        List<Subject> subjects = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, studentId);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    Subject subject = new Subject(results.getLong("subject_id"), results.getString("name"),
                            results.getString("code"), results.getInt("credits"));
                    subject.setTopicProgress(results.getInt("completed_topics"), results.getInt("total_topics"));
                    subjects.add(subject);
                }
            }
        }
        return subjects;
    }

    public boolean update(long studentId, Subject subject) throws SQLException {
        String sql = "UPDATE subjects SET name = ?, code = ?, credits = ?, completed_topics = ?, total_topics = ? WHERE subject_id = ? AND student_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, subject.getName());
            statement.setString(2, subject.getCode());
            statement.setInt(3, subject.getCredits());
            statement.setInt(4, subject.getCompletedTopics());
            statement.setInt(5, subject.getTotalTopics());
            statement.setLong(6, subject.getSubjectId());
            statement.setLong(7, studentId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(long studentId, long subjectId) throws SQLException {
        String sql = "DELETE FROM subjects WHERE subject_id = ? AND student_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, subjectId);
            statement.setLong(2, studentId);
            return statement.executeUpdate() > 0;
        }
    }
}
