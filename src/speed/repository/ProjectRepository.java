package speed.repository;

import speed.model.Project;
import speed.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** JDBC persistence for projects owned by a student. */
public class ProjectRepository {
    public long insert(long studentId, Project project) throws SQLException {
        String sql = "INSERT INTO projects (student_id, name, description, completed) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, studentId);
            statement.setString(2, project.getName());
            statement.setString(3, project.getDescription());
            statement.setBoolean(4, project.isCompleted());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Project insert returned no generated project_id.");
                long projectId = keys.getLong(1);
                project.setProjectId(projectId);
                return projectId;
            }
        }
    }

    public List<Project> findAllByStudentId(long studentId) throws SQLException {
        String sql = "SELECT project_id, name, description, completed FROM projects WHERE student_id = ? ORDER BY project_id";
        List<Project> projects = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, studentId);
            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) projects.add(new Project(results.getLong("project_id"),
                        results.getString("name"), results.getString("description"), results.getBoolean("completed")));
            }
        }
        return projects;
    }

    public boolean update(long studentId, Project project) throws SQLException {
        String sql = "UPDATE projects SET name = ?, description = ?, completed = ? WHERE project_id = ? AND student_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, project.getName());
            statement.setString(2, project.getDescription());
            statement.setBoolean(3, project.isCompleted());
            statement.setLong(4, project.getProjectId());
            statement.setLong(5, studentId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(long studentId, long projectId) throws SQLException {
        String sql = "DELETE FROM projects WHERE project_id = ? AND student_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, projectId);
            statement.setLong(2, studentId);
            return statement.executeUpdate() > 0;
        }
    }
}
