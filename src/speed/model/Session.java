package speed.model;

/** Authenticated identity for the current console run. */
public final class Session {
    private final String email;
    private final Role role;
    private final Long studentId;

    public Session(String email, Role role, Long studentId) {
        this.email = email;
        this.role = role;
        this.studentId = studentId;
    }

    public String getEmail() { return email; }
    public Role getRole() { return role; }
    public Long getStudentId() { return studentId; }
}
