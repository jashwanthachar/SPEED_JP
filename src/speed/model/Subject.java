package speed.model;

public class Subject {

    private long subjectId;
    private String name;
    private String code;
    private int credits;
    private int completedTopics;
    private int totalTopics;

    public Subject(String name, String code, int credits) {
        this(0, name, code, credits);
    }

    public Subject(long subjectId, String name, String code, int credits) {
        this.subjectId = subjectId;
        this.name = name;
        this.code = code;
        this.credits = credits;
        this.completedTopics = 0;
        this.totalTopics = 0;
    }

    public long getSubjectId() { return subjectId; }

    public void setSubjectId(long subjectId) { this.subjectId = subjectId; }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public int getCredits() {
        return credits;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setCredits(int credits) {
        if (credits > 0) {
            this.credits = credits;
        this.completedTopics = 0;
        this.totalTopics = 0;
        } else {
            System.out.println("Credits must be greater than 0");
        }
    }

    public int getCompletedTopics() { return completedTopics; }
    public int getTotalTopics() { return totalTopics; }
    public void setTopicProgress(int completedTopics, int totalTopics) {
        if (totalTopics < 0 || completedTopics < 0 || completedTopics > totalTopics) throw new IllegalArgumentException("Topic progress must satisfy 0 <= completed <= total.");
        this.completedTopics = completedTopics; this.totalTopics = totalTopics;
    }
    public String getSubjectInfo() {
        return name + " (" + code + ") - " + credits + " credits";
    }
}
