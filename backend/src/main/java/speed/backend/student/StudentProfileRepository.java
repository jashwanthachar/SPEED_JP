package speed.backend.student;

import java.util.Optional;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class StudentProfileRepository {
    private static final String FIND_BY_ID_SQL = """
            SELECT student_id, name, branch, academic_year
            FROM students
            WHERE student_id = ?
            """;
    private static final String FIND_ALL_SQL = """
            SELECT student_id, name, branch, academic_year
            FROM students
            ORDER BY student_id
            """;
    private static final String EMAIL_EXISTS_SQL = "SELECT COUNT(*) FROM students WHERE email = ?";
    private static final String EMAIL_EXISTS_FOR_OTHER_STUDENT_SQL =
            "SELECT COUNT(*) FROM students WHERE email = ? AND student_id <> ?";
    private static final String INSERT_SQL = """
            INSERT INTO students (name, email, branch, academic_year)
            VALUES (?, ?, ?, ?)
            """;
    private static final String UPDATE_SQL = """
            UPDATE students
            SET name = ?, email = ?, branch = ?, academic_year = ?
            WHERE student_id = ?
            """;
    private static final String DELETE_SQL = "DELETE FROM students WHERE student_id = ?";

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

    public List<StudentProfileResponse> findAll() {
        return jdbcTemplate.query(FIND_ALL_SQL, (resultSet, rowNumber) -> new StudentProfileResponse(
                resultSet.getLong("student_id"),
                resultSet.getString("name"),
                resultSet.getString("branch"),
                resultSet.getInt("academic_year")));
    }

    public boolean existsByEmail(String email) {
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(EMAIL_EXISTS_SQL, Boolean.class, email));
    }

    public boolean existsByEmailForOtherStudent(String email, long studentId) {
        Integer count = jdbcTemplate.queryForObject(EMAIL_EXISTS_FOR_OTHER_STUDENT_SQL, Integer.class,
                email, studentId);
        return count != null && count > 0;
    }

    public long insert(String name, String email, String branch, int academicYear) {
        Long studentId = jdbcTemplate.execute((org.springframework.jdbc.core.ConnectionCallback<Long>) connection -> {
            try (var statement = connection.prepareStatement(INSERT_SQL,
                    java.sql.Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, name);
                statement.setString(2, email);
                statement.setString(3, branch);
                statement.setInt(4, academicYear);
                statement.executeUpdate();
                try (var keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new java.sql.SQLException("Insert succeeded but no student_id was returned.");
                    }
                    return keys.getLong(1);
                }
            }
        });
        if (studentId == null) {
            throw new IllegalStateException("Insert completed without returning a student_id.");
        }
        return studentId;
    }

    public boolean update(long studentId, String name, String email, String branch, int academicYear) {
        return jdbcTemplate.update(UPDATE_SQL, name, email, branch, academicYear, studentId) > 0;
    }

    @Transactional
    public boolean deleteById(long studentId) {
        if (findById(studentId).isEmpty()) {
            return false;
        }
        if (hasReferencingRows(studentId)) {
            throw new StudentDeletionConflictException();
        }
        try {
            return jdbcTemplate.update(DELETE_SQL, studentId) > 0;
        } catch (DataIntegrityViolationException exception) {
            throw new StudentDeletionConflictException(exception);
        }
    }

    private boolean hasReferencingRows(long studentId) {
        return Boolean.TRUE.equals(jdbcTemplate.execute(
                (org.springframework.jdbc.core.ConnectionCallback<Boolean>) connection -> {
                    String schema = connection.getCatalog();
                    try (var keys = connection.getMetaData().getExportedKeys(schema, null, "students")) {
                        while (keys.next()) {
                            if (!"student_id".equalsIgnoreCase(keys.getString("PKCOLUMN_NAME"))) {
                                continue;
                            }
                            String table = quoteIdentifier(keys.getString("FKTABLE_NAME"));
                            String column = quoteIdentifier(keys.getString("FKCOLUMN_NAME"));
                            String sql = "SELECT 1 FROM " + table + " WHERE " + column + " = ? LIMIT 1";
                            try (var statement = connection.prepareStatement(sql)) {
                                statement.setLong(1, studentId);
                                try (var results = statement.executeQuery()) {
                                    if (results.next()) {
                                        return true;
                                    }
                                }
                            }
                        }
                    }
                    return false;
                }));
    }

    private static String quoteIdentifier(String identifier) {
        return "`" + identifier.replace("`", "``") + "`";
    }
}
