package speed.service;

import speed.model.Role;
import speed.model.Session;
import speed.repository.UserRepository;
import speed.util.PasswordHasher;
import java.sql.SQLException;

/** Registration and login operations. */
public class AuthenticationService {
    private final UserRepository users;

    public AuthenticationService() { this(new UserRepository()); }
    public AuthenticationService(UserRepository users) { this.users = users; }

    public void initialize() throws SQLException { users.initializeSchema(); }

    public void register(String email, char[] password, Role role, Long studentId) throws SQLException {
        String normalized = normalizeEmail(email);
        validatePassword(password);
        if (role == Role.STUDENT && studentId == null) throw new IllegalArgumentException("Student accounts must be linked to a student profile.");
        if (role != Role.STUDENT && studentId != null) throw new IllegalArgumentException("Only student accounts can be linked to a student profile.");
        users.create(normalized, PasswordHasher.hash(password), role, studentId);
    }

    public Session login(String email, char[] password) throws SQLException {
        UserRepository.Account account = users.findByEmail(normalizeEmail(email));
        return authenticate(account, password);
    }

    public static Session authenticate(UserRepository.Account account, char[] password) {
        if (account == null || !PasswordHasher.verify(password, account.passwordHash)) return null;
        return new Session(account.email, account.role, account.studentId);
    }

    private static String normalizeEmail(String email) {
        if (email == null || !email.matches("(?i)^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$"))
            throw new IllegalArgumentException("Enter a valid email address.");
        return email.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private static void validatePassword(char[] password) {
        if (password == null || password.length < 8) throw new IllegalArgumentException("Password must be at least 8 characters.");
    }
}
