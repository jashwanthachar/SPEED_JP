package speed.service;

import speed.exception.InvalidStudentException;
import speed.model.Student;
import speed.repository.StudentRepository;

import java.sql.SQLException;
import java.util.List;

/** Coordinates student registration and lookup through MySQL persistence. */
public class StudentService {
    private final StudentRepository students;

    public StudentService() {
        this(new StudentRepository());
    }

    public StudentService(StudentRepository students) {
        this.students = students;
    }

    public void register(Student student) throws SQLException {
        students.insertStudent(student);
    }

    public Student findByEmail(String email) throws SQLException, InvalidStudentException {
        return students.findStudentByEmail(email);
    }

    public List<Student> getAllStudents() throws SQLException, InvalidStudentException {
        return students.getAllStudents();
    }

    public boolean update(Student student) throws SQLException {
        return students.updateStudent(student);
    }

    public boolean deleteByEmail(String email) throws SQLException {
        return students.deleteStudentByEmail(email);
    }

    public int getStudentCount() throws SQLException {
        return students.countStudents();
    }
}
