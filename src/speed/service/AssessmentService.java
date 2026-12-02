package speed.service;

import speed.exception.InvalidMarksException;
import speed.model.Assessment;
import speed.repository.AssessmentRepository;

import java.sql.SQLException;
import java.util.List;

/** Coordinates assessment persistence for a specific student. */
public class AssessmentService {
    private final AssessmentRepository assessments;

    public AssessmentService() { this(new AssessmentRepository()); }

    public AssessmentService(AssessmentRepository assessments) { this.assessments = assessments; }

    public long add(long studentId, Assessment assessment) throws SQLException { return assessments.insert(studentId, assessment); }
    public List<Assessment> getForStudent(long studentId) throws SQLException, InvalidMarksException { return assessments.findAllByStudentId(studentId); }
    public boolean update(long studentId, Assessment assessment) throws SQLException { return assessments.update(studentId, assessment); }
    public boolean delete(long studentId, long assessmentId) throws SQLException { return assessments.delete(studentId, assessmentId); }
}
