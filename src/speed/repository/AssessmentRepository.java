package speed.repository;

import speed.exception.InvalidMarksException;
import speed.model.Assessment;
import speed.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** JDBC persistence for assessments owned by a student. */
public class AssessmentRepository {
    public long insert(long studentId, Assessment assessment) throws SQLException {
        String sql = "INSERT INTO assessments (student_id, name, marks, max_marks) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, studentId);
            statement.setString(2, assessment.getName());
            statement.setInt(3, assessment.getMarks());
            statement.setInt(4, assessment.getMaxMarks());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Assessment insert returned no generated assessment_id.");
                long assessmentId = keys.getLong(1);
                assessment.setAssessmentId(assessmentId);
                return assessmentId;
            }
        }
    }

    public List<Assessment> findAllByStudentId(long studentId) throws SQLException, InvalidMarksException {
        String sql = "SELECT assessment_id, name, marks, max_marks FROM assessments WHERE student_id = ? ORDER BY assessment_id";
        List<Assessment> assessments = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, studentId);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) assessments.add(new Assessment(results.getLong("assessment_id"),
                        results.getString("name"), results.getInt("max_marks"), results.getInt("marks")));
            }
        }
        return assessments;
    }

    public boolean update(long studentId, Assessment assessment) throws SQLException {
        String sql = "UPDATE assessments SET name = ?, marks = ?, max_marks = ? WHERE assessment_id = ? AND student_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, assessment.getName());
            statement.setInt(2, assessment.getMarks());
            statement.setInt(3, assessment.getMaxMarks());
            statement.setLong(4, assessment.getAssessmentId());
            statement.setLong(5, studentId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(long studentId, long assessmentId) throws SQLException {
        String sql = "DELETE FROM assessments WHERE assessment_id = ? AND student_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, assessmentId);
            statement.setLong(2, studentId);
            return statement.executeUpdate() > 0;
        }
    }
}
