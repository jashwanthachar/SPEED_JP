package speed.app;

import speed.model.Subject;
import speed.model.Task;
import speed.model.Project;
import speed.model.Assessment;
import speed.model.Goal;
import speed.service.ProjectService;
import speed.service.AssessmentService;
import speed.service.GoalService;
import speed.service.SubjectService;
import speed.service.TaskService;
import speed.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

/** Explicit CRUD smoke test; pass an existing students.student_id as the argument. */
public final class SubjectTaskPersistenceTest {
    private SubjectTaskPersistenceTest() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("Usage: SubjectTaskPersistenceTest <student_id>");
        long studentId = Long.parseLong(args[0]);
        printTableMetadata();

        SubjectService subjects = new SubjectService();
        TaskService tasks = new TaskService();
        ProjectService projects = new ProjectService();
        AssessmentService assessments = new AssessmentService();
        GoalService goals = new GoalService();
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        Subject subject = new Subject("CRUD test " + suffix, "T" + suffix, 2);
        Task task = new Task("CRUD test " + suffix);
        long subjectId = 0;
        long taskId = 0;
        long projectId = 0;
        long assessmentId = 0;
        long goalId = 0;
        try {
            subjectId = subjects.add(studentId, subject);
            final long insertedSubjectId = subjectId;
            List<Subject> subjectRows = subjects.getForStudent(studentId);
            Subject loadedSubject = subjectRows.stream().filter(s -> s.getSubjectId() == insertedSubjectId).findFirst()
                    .orElseThrow(() -> new SQLException("Subject insert/read failed."));
            loadedSubject.setName("Updated subject " + suffix);
            if (!subjects.update(studentId, loadedSubject)) throw new SQLException("Subject update failed.");
            if (subjects.getForStudent(studentId).stream().noneMatch(s -> s.getSubjectId() == insertedSubjectId
                    && s.getName().equals("Updated subject " + suffix))) throw new SQLException("Updated subject was not readable.");

            taskId = tasks.add(studentId, task);
            final long insertedTaskId = taskId;
            List<Task> taskRows = tasks.getForStudent(studentId);
            Task loadedTask = taskRows.stream().filter(t -> t.getTaskId() == insertedTaskId).findFirst()
                    .orElseThrow(() -> new SQLException("Task insert/read failed."));
            loadedTask.setTitle("Updated task " + suffix);
            loadedTask.completeTask();
            if (!tasks.update(studentId, loadedTask)) throw new SQLException("Task update failed.");
            if (tasks.getForStudent(studentId).stream().noneMatch(t -> t.getTaskId() == insertedTaskId
                    && t.getTitle().equals("Updated task " + suffix) && t.isCompleted()))
                throw new SQLException("Updated task was not readable.");
            if (!subjects.delete(studentId, subjectId)) throw new SQLException("Subject delete failed.");
            subjectId = 0;
            if (subjects.getForStudent(studentId).stream().anyMatch(s -> s.getSubjectId() == insertedSubjectId))
                throw new SQLException("Deleted subject is still readable.");
            if (!tasks.delete(studentId, taskId)) throw new SQLException("Task delete failed.");
            taskId = 0;
            if (tasks.getForStudent(studentId).stream().anyMatch(t -> t.getTaskId() == insertedTaskId))
                throw new SQLException("Deleted task is still readable.");

            Project project = new Project("CRUD test project " + suffix, "Temporary test project");
            projectId = projects.add(studentId, project);
            final long insertedProjectId = projectId;
            Project loadedProject = projects.getForStudent(studentId).stream()
                    .filter(p -> p.getProjectId() == insertedProjectId).findFirst()
                    .orElseThrow(() -> new SQLException("Project insert/read failed."));
            loadedProject.setName("Updated project " + suffix);
            if (!projects.update(studentId, loadedProject)) throw new SQLException("Project update failed.");
            if (projects.getForStudent(studentId).stream().noneMatch(p -> p.getProjectId() == insertedProjectId
                    && p.getName().equals("Updated project " + suffix))) throw new SQLException("Updated project was not readable.");
            if (!projects.delete(studentId, projectId)) throw new SQLException("Project delete failed.");
            projectId = 0;
            if (projects.getForStudent(studentId).stream().anyMatch(p -> p.getProjectId() == insertedProjectId))
                throw new SQLException("Deleted project is still readable.");

            Assessment assessment = new Assessment("CRUD test assessment " + suffix, 10);
            assessment.setMarks(3);
            assessmentId = assessments.add(studentId, assessment);
            final long insertedAssessmentId = assessmentId;
            Assessment loadedAssessment = assessments.getForStudent(studentId).stream()
                    .filter(a -> a.getAssessmentId() == insertedAssessmentId).findFirst()
                    .orElseThrow(() -> new SQLException("Assessment insert/read failed."));
            loadedAssessment.setMarks(5);
            if (!assessments.update(studentId, loadedAssessment)) throw new SQLException("Assessment update failed.");
            if (assessments.getForStudent(studentId).stream().noneMatch(a -> a.getAssessmentId() == insertedAssessmentId
                    && a.getMarks() == 5)) throw new SQLException("Updated assessment was not readable.");
            if (!assessments.delete(studentId, assessmentId)) throw new SQLException("Assessment delete failed.");
            assessmentId = 0;
            if (assessments.getForStudent(studentId).stream().anyMatch(a -> a.getAssessmentId() == insertedAssessmentId))
                throw new SQLException("Deleted assessment is still readable.");

            goalId = goals.add(studentId, new Goal("CRUD test goal " + suffix));
            final long insertedGoalId = goalId;
            Goal loadedGoal = goals.getForStudent(studentId).stream().filter(g -> g.getGoalId() == insertedGoalId)
                    .findFirst().orElseThrow(() -> new SQLException("Goal insert/read failed."));
            Goal updatedGoal = new Goal(loadedGoal.getGoalId(), "Updated goal " + suffix, true);
            if (!goals.update(studentId, updatedGoal)) throw new SQLException("Goal update failed.");
            if (goals.getForStudent(studentId).stream().noneMatch(g -> g.getGoalId() == insertedGoalId
                    && g.getTitle().equals("Updated goal " + suffix) && g.isCompleted()))
                throw new SQLException("Updated goal was not readable.");
            if (!goals.delete(studentId, goalId)) throw new SQLException("Goal delete failed.");
            goalId = 0;
            if (goals.getForStudent(studentId).stream().anyMatch(g -> g.getGoalId() == insertedGoalId))
                throw new SQLException("Deleted goal is still readable.");
            System.out.println("Subject, task, project, assessment, and goal CRUD checks passed.");
        } finally {
            SQLException cleanupFailure = null;
            if (subjectId > 0) {
                try { subjects.delete(studentId, subjectId); }
                catch (SQLException e) { cleanupFailure = e; }
            }
            if (taskId > 0) {
                try { tasks.delete(studentId, taskId); }
                catch (SQLException e) { cleanupFailure = recordCleanupFailure(cleanupFailure, e); }
            }
            if (projectId > 0) {
                try { projects.delete(studentId, projectId); }
                catch (SQLException e) { cleanupFailure = recordCleanupFailure(cleanupFailure, e); }
            }
            if (assessmentId > 0) {
                try { assessments.delete(studentId, assessmentId); }
                catch (SQLException e) { cleanupFailure = recordCleanupFailure(cleanupFailure, e); }
            }
            if (goalId > 0) {
                try { goals.delete(studentId, goalId); }
                catch (SQLException e) { cleanupFailure = recordCleanupFailure(cleanupFailure, e); }
            }
            if (cleanupFailure != null) throw cleanupFailure;
        }
    }

    private static SQLException recordCleanupFailure(SQLException first, SQLException next) {
        if (first == null) return next;
        first.addSuppressed(next);
        return first;
    }

    private static void printTableMetadata() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();
            for (String table : new String[]{"subjects", "tasks", "projects", "assessments", "goals"}) {
                System.out.println(table + " columns:");
                try (ResultSet columns = metadata.getColumns(connection.getCatalog(), null, table, null)) {
                    while (columns.next()) System.out.println("  " + columns.getString("COLUMN_NAME"));
                }
                System.out.println(table + " foreign keys:");
                try (ResultSet keys = metadata.getImportedKeys(connection.getCatalog(), null, table)) {
                    while (keys.next()) System.out.println("  " + keys.getString("FKCOLUMN_NAME") + " -> "
                            + keys.getString("PKTABLE_NAME") + "." + keys.getString("PKCOLUMN_NAME"));
                }
            }
        }
    }
}
