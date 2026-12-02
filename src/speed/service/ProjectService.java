package speed.service;

import speed.model.Project;
import speed.repository.ProjectRepository;

import java.sql.SQLException;
import java.util.List;

/** Coordinates project persistence for a specific student. */
public class ProjectService {
    private final ProjectRepository projects;

    public ProjectService() { this(new ProjectRepository()); }

    public ProjectService(ProjectRepository projects) { this.projects = projects; }

    public long add(long studentId, Project project) throws SQLException { return projects.insert(studentId, project); }
    public List<Project> getForStudent(long studentId) throws SQLException { return projects.findAllByStudentId(studentId); }
    public boolean update(long studentId, Project project) throws SQLException { return projects.update(studentId, project); }
    public boolean delete(long studentId, long projectId) throws SQLException { return projects.delete(studentId, projectId); }
}
