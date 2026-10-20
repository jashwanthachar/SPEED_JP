package speed.model;

/** A study goal that can be marked complete. */
public class Goal {
    private final String title;
    private boolean completed;
    public Goal(String title) {
        if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("Goal cannot be empty.");
        this.title = title.trim();
    }
    public String getTitle() { return title; }
    public boolean isCompleted() { return completed; }
    public void complete() { completed = true; }
}
