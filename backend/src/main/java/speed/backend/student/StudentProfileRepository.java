package speed.backend.student;

import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class StudentProfileRepository {
    private static final String FIND_BY_ID_SQL = """
            SELECT student_id, name, branch, academic_year
            FROM students
            WHERE student_id = ?
            """;

    private final JdbcTemplate jdbcTemplate;

    public StudentProfileRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<StudentProfileResponse> findById(long studentId) {
        return jdbcTemplate.query(FIND_BY_ID_SQL,
                resultSet -> resultSet.next()
                        ? Optional.of(new StudentProfileResponse(
                                resultSet.getLong("student_id"),
                                resultSet.getString("name"),
                                resultSet.getString("branch"),
                                resultSet.getInt("academic_year")))
                        : Optional.empty(),
                studentId);
    }
}
