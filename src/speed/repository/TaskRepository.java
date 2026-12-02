package speed.repository;

import speed.exception.InvalidTaskException;
import speed.model.Task;
import speed.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** JDBC persistence for tasks owned by a student. */
public class TaskRepository {
    public long insert(long studentId, Task task) throws SQLException {
        String sql = "INSERT INTO tasks (student_id, title, completed) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, studentId);
            statement.setString(2, task.getTitle());
            statement.setBoolean(3, task.isCompleted());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Task insert returned no generated task_id.");
                long taskId = keys.getLong(1);
                task.setTaskId(taskId);
                return taskId;
            }
        }
    }

    public List<Task> findAllByStudentId(long studentId) throws SQLException, InvalidTaskException {
        String sql = "SELECT task_id, title, completed FROM tasks WHERE student_id = ? ORDER BY task_id";
        List<Task> tasks = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, studentId);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) tasks.add(new Task(results.getLong("task_id"),
                        results.getString("title"), results.getBoolean("completed")));
            }
        }
        return tasks;
    }

    public boolean update(long studentId, Task task) throws SQLException {
        String sql = "UPDATE tasks SET title = ?, completed = ? WHERE task_id = ? AND student_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, task.getTitle());
            statement.setBoolean(2, task.isCompleted());
            statement.setLong(3, task.getTaskId());
            statement.setLong(4, studentId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(long studentId, long taskId) throws SQLException {
        String sql = "DELETE FROM tasks WHERE task_id = ? AND student_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, taskId);
            statement.setLong(2, studentId);
            return statement.executeUpdate() > 0;
        }
    }
}
