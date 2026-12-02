package speed.model;

import speed.exception.InvalidStudentException;


public class Student extends User {

    private String branch;
    private int year;
    private long studentId;

    private static final String[] SUPPORTED_BRANCHES = {"AIDS", "CSE", "ISE", "ECE", "EEE", "MECH"};

    public Student(String name, String email, String branch, int year)
            throws InvalidStudentException {
        this(0, name, email, branch, year);
    }

    public Student(long studentId, String name, String email, String branch, int year)
            throws InvalidStudentException {
        super(validateName(name), email);
        if (!isSupportedBranch(branch)) {
            throw new InvalidStudentException("Branch must be one of: AIDS, CSE, ISE, ECE, EEE, MECH.");
        }
        if (year < 1 || year > 4) {
            throw new InvalidStudentException("Academic year must be between 1 and 4.");
        }
        this.branch = branch.trim().toUpperCase();
        this.year = year;
        this.studentId = studentId;
    }

    private static boolean isSupportedBranch(String branch) {
        if (branch == null) return false;
        String normalizedBranch = branch.trim().toUpperCase();
        for (String supportedBranch : SUPPORTED_BRANCHES) {
            if (supportedBranch.equals(normalizedBranch)) return true;
        }
        return false;
    }

    private static String validateName(String name) throws InvalidStudentException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidStudentException("Student name cannot be empty.");
        }
        return name;
    }

    public String getCourse() {
        return getBranch();
    }

    public String getBranch() {
        return branch;
    }

    public int getYear() {
        return year;
    }

    public long getStudentId() {
        return studentId;
    }

    public void setStudentId(long studentId) {
        this.studentId = studentId;
    }

    public void introduce() {
        System.out.println("Hello, my name is " + getName());
    }

    public void study(int hours) {
        System.out.println(getName() + " studied for " + hours + " hours");
    }

    public String getProfile() {
        return getName() + " - " + branch + " - Year " + year;
    }
}
