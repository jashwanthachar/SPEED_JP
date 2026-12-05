package speed.backend.analytics;

import java.util.List;

public record AnalyticsOverview(
        long totalStudents,
        long totalTasks,
        long completedTasks,
        long pendingTasks,
        double completionPercentage,
        List<DistributionEntry> branchDistribution,
        List<DistributionEntry> academicYearDistribution,
        List<StudentTaskProgress> studentTaskProgress) {

    public record DistributionEntry(String label, long studentCount) { }

    public record StudentTaskProgress(long studentId, String studentName, long totalTasks,
            long completedTasks, long pendingTasks) { }
}
