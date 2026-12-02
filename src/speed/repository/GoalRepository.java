package speed.repository;

import speed.model.Goal;
import speed.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** JDBC persistence for goals owned by a student. */
public class GoalRepository {
    public long insert(long studentId, Goal goal) throws SQLException {
        String sql = "INSERT INTO goals (student_id, title, completed) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, studentId);
            statement.setString(2, goal.getTitle());
            statement.setBoolean(3, goal.isCompleted());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Goal insert returned no generated goal_id.");
                long goalId = keys.getLong(1);
                goal.setGoalId(goalId);
                return goalId;
            }
        }
    }

    public List<Goal> findAllByStudentId(long studentId) throws SQLException {
        String sql = "SELECT goal_id, title, completed FROM goals WHERE student_id = ? ORDER BY goal_id";
        List<Goal> goals = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, studentId);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) goals.add(new Goal(results.getLong("goal_id"),
                        results.getString("title"), results.getBoolean("completed")));
            }
        }
        return goals;
    }

    public boolean update(long studentId, Goal goal) throws SQLException {
        String sql = "UPDATE goals SET title = ?, completed = ? WHERE goal_id = ? AND student_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, goal.getTitle());
            statement.setBoolean(2, goal.isCompleted());
            statement.setLong(3, goal.getGoalId());
            statement.setLong(4, studentId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(long studentId, long goalId) throws SQLException {
        String sql = "DELETE FROM goals WHERE goal_id = ? AND student_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, goalId);
            statement.setLong(2, studentId);
            return statement.executeUpdate() > 0;
        }
    }
}
