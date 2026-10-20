package speed.service;

import speed.model.Student;
import speed.repository.StudentRepository;



/** Coordinates student registration and lookup. */
public class StudentService {
    private final StudentRepository students;

    public StudentService() {
        students = new StudentRepository();
    }

    public void register(Student student) {
        students.save(student);
    }

    public Student findByEmail(String email) {
        return students.findByEmail(email);
    }

    public int getStudentCount() {
        return students.count();
    }
}

