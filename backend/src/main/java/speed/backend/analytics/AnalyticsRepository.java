package speed.backend.analytics;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AnalyticsRepository {
    private final JdbcTemplate jdbc;

    public AnalyticsRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public AnalyticsOverview loadOverview() {
        Totals totals = jdbc.queryForObject("""
                SELECT (SELECT COUNT(*) FROM students) AS total_students,
                       COUNT(*) AS total_tasks,
                       COALESCE(SUM(CASE WHEN completed = 1 THEN 1 ELSE 0 END), 0) AS completed_tasks
                FROM tasks
                """, (rs, row) -> new Totals(rs.getLong("total_students"), rs.getLong("total_tasks"),
                rs.getLong("completed_tasks")));

        List<AnalyticsOverview.DistributionEntry> branches = jdbc.query("""
                SELECT COALESCE(NULLIF(TRIM(branch), ''), 'Unspecified') AS label, COUNT(*) AS student_count
                FROM students GROUP BY COALESCE(NULLIF(TRIM(branch), ''), 'Unspecified') ORDER BY label
                """, (rs, row) -> new AnalyticsOverview.DistributionEntry(rs.getString("label"),
                rs.getLong("student_count")));

        List<AnalyticsOverview.DistributionEntry> years = jdbc.query("""
                SELECT COALESCE(CAST(academic_year AS CHAR), 'Unspecified') AS label, COUNT(*) AS student_count
                FROM students GROUP BY academic_year ORDER BY academic_year
                """, (rs, row) -> new AnalyticsOverview.DistributionEntry(rs.getString("label"),
                rs.getLong("student_count")));

        List<AnalyticsOverview.StudentTaskProgress> progress = jdbc.query("""
                SELECT s.student_id, s.name, COUNT(t.task_id) AS total_tasks,
                       COALESCE(SUM(CASE WHEN t.completed = 1 THEN 1 ELSE 0 END), 0) AS completed_tasks
                FROM students s LEFT JOIN tasks t ON t.student_id = s.student_id
                GROUP BY s.student_id, s.name ORDER BY s.student_id
                """, (rs, row) -> {
                    long total = rs.getLong("total_tasks");
                    long completed = rs.getLong("completed_tasks");
                    return new AnalyticsOverview.StudentTaskProgress(rs.getLong("student_id"), rs.getString("name"),
                            total, completed, total - completed);
                });

        long totalTasks = totals.totalTasks();
        long completedTasks = totals.completedTasks();
        double percentage = totalTasks == 0 ? 0.0 : completedTasks * 100.0 / totalTasks;
        return new AnalyticsOverview(totals.totalStudents(), totalTasks, completedTasks,
                totalTasks - completedTasks, percentage, branches, years, progress);
    }

    private record Totals(long totalStudents, long totalTasks, long completedTasks) { }
}
