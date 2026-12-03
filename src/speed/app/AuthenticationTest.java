package speed.app;

import speed.model.Role;
import speed.model.Session;
import speed.repository.UserRepository;
import speed.service.AuthenticationService;
import speed.util.PasswordHasher;

/** Small offline test for successful, incorrect-password, and unknown-email login. */
public final class AuthenticationTest {
    private AuthenticationTest() { }

    public static void main(String[] args) {
        char[] correct = "test-password-123".toCharArray();
        String hash = PasswordHasher.hash(correct);
        UserRepository.Account account = UserRepository.account("test@example.invalid", hash, Role.STUDENT, 7L);
        Session valid = AuthenticationService.authenticate(account, "test-password-123".toCharArray());
        if (valid == null || valid.getRole() != Role.STUDENT || valid.getStudentId() != 7L)
            throw new AssertionError("Valid login failed.");
        if (AuthenticationService.authenticate(account, "wrong-password".toCharArray()) != null)
            throw new AssertionError("Invalid password was accepted.");
        if (AuthenticationService.authenticate(null, correct) != null)
            throw new AssertionError("Unknown email was accepted.");
        java.util.Arrays.fill(correct, '\0');
        System.out.println("Authentication tests passed: valid login, invalid password, unknown email.");
    }
}
