package speed.repository;

import speed.model.Student;


import java.util.HashMap;
import java.util.Map;

/** Stores students by email and provides basic lookup operations. */
public class StudentRepository {
    private final Map<String, Student> studentsByEmail = new HashMap<>();

    public void save(Student student) {
        studentsByEmail.put(student.getEmail(), student);
    }

    public Student findByEmail(String email) {
        return studentsByEmail.get(email);
    }

    public int count() {
        return studentsByEmail.size();
    }
}
