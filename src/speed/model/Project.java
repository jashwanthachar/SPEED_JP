package speed.model;

public class Project {

    private long projectId;
    private String name;
    private String description;
    private boolean completed;

    public Project(String name, String description) {
        this(0, name, description, false);
    }

    public Project(long projectId, String name, String description, boolean completed) {
        this.projectId = projectId;
        this.name = name;
        this.description = description;
        this.completed = completed;
    }

    public long getProjectId() { return projectId; }
    public void setProjectId(long projectId) { this.projectId = projectId; }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void completeProject() {
        completed = true;
    }

    public void setCompleted(boolean completed) { this.completed = completed; }

    public double getProgressPercentage() { return completed ? 100.0 : 0.0; }

    public String getProjectStatus() {
        if (completed) {
            return name + " - Completed";
        } else {
            return name + " - In Progress";
        }
    }
}
