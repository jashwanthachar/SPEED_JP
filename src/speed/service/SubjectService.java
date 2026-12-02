package speed.service;

import speed.model.Subject;
import speed.repository.SubjectRepository;

import java.sql.SQLException;
import java.util.List;

/** Coordinates subject persistence for a specific student. */
public class SubjectService {
    private final SubjectRepository subjects;

    public SubjectService() {
        this(new SubjectRepository());
    }

    public SubjectService(SubjectRepository subjects) {
        this.subjects = subjects;
    }

    public long add(long studentId, Subject subject) throws SQLException {
        return subjects.insert(studentId, subject);
    }

    public List<Subject> getForStudent(long studentId) throws SQLException {
        return subjects.findAllByStudentId(studentId);
    }

    public boolean update(long studentId, Subject subject) throws SQLException {
        return subjects.update(studentId, subject);
    }

    public boolean delete(long studentId, long subjectId) throws SQLException {
        return subjects.delete(studentId, subjectId);
    }
}
