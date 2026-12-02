package speed.model;

/** A study goal that can be marked complete. */
public class Goal {
    private long goalId;
    private final String title;
    private boolean completed;
    public Goal(String title) {
        this(0, title, false);
    }
    public Goal(long goalId, String title, boolean completed) {
        if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("Goal cannot be empty.");
        this.goalId = goalId;
        this.title = title.trim();
        this.completed = completed;
    }
    public long getGoalId() { return goalId; }
    public void setGoalId(long goalId) { this.goalId = goalId; }
    public String getTitle() { return title; }
    public boolean isCompleted() { return completed; }
    public void complete() { completed = true; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
