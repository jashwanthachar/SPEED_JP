package speed.model;

import speed.exception.InvalidTaskException;


public class Task {

    private long taskId;
    private String title;
    private boolean completed;

    public Task(String title) throws InvalidTaskException {
        this(0, title, false);
    }

    public Task(long taskId, String title, boolean completed) throws InvalidTaskException {
        this.taskId = taskId;
        setTitle(title);
        this.completed = completed;
    }

    public long getTaskId() { return taskId; }

    public void setTaskId(long taskId) { this.taskId = taskId; }

    public String getTitle() {
        return title;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public void setTitle(String title) throws InvalidTaskException {
        if (title == null || title.trim().isEmpty()) {
            throw new InvalidTaskException("Task title cannot be empty.");
        }
        this.title = title;
    }

    public void completeTask() {
        completed = true;
    }

    public String getTaskStatus() {
        if (completed) {
            return title + " - Completed";
        } else {
            return title + " - Pending";
        }
    }

    // Method for polymorphism
    public String calculatePriority() {
        return "MEDIUM";
    }

    // Method overloading
    public String calculatePriority(int daysLeft) {
        if (daysLeft <= 1) {
            return "HIGH";
        } else if (daysLeft <= 3) {
            return "MEDIUM";
        } else {
            return "LOW";
        }
    }
}
