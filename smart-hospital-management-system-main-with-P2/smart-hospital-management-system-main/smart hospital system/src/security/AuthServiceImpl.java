package security;

import common.ErrorCode;
import common.Result;
import domain.people.UserAccount;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * Simple AuthService implementation for P2 work.
 * Uses salted SHA-256 (beginner-friendly, no external library).
 * Note: in full project this would use Store<UserAccount> and UnitOfWork via P3/P1 wiring.
 */
public class AuthServiceImpl implements AuthService {

    // Temporary in-memory list for P2 demo/testing. Replace with Store<UserAccount> in full integration.
    private final List<UserAccount> users = new ArrayList<UserAccount>();
    private final SessionContext sessionContext;

    public AuthServiceImpl(SessionContext sessionContext) {
        this.sessionContext = sessionContext;
    }

    public List<UserAccount> getUsers() { return users; }

    @Override
    public Result<UserAccount> login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            return Result.fail(ErrorCode.VALIDATION_ERROR, "Username is required.");
        }
        if (password == null || password.trim().isEmpty()) {
            return Result.fail(ErrorCode.VALIDATION_ERROR, "Password is required.");
        }

        for (UserAccount user : users) {
            if (user.getUsername() != null && user.getUsername().equalsIgnoreCase(username.trim())) {
                if (!user.isActive()) {
                    return Result.fail(ErrorCode.UNAUTHORIZED, "This account is deactivated.");
                }
                String hash = hashPassword(password, user.getSalt());
                if (hash.equals(user.getPasswordHash())) {
                    sessionContext.setCurrentUser(user);
                    return Result.ok(user);
                }
                return Result.fail(ErrorCode.UNAUTHORIZED, "Wrong username or password.");
            }
        }
        return Result.fail(ErrorCode.UNAUTHORIZED, "Wrong username or password.");
    }

    @Override
    public Result<UserAccount> registerAccount(UserAccount account, String plainPassword) {
        if (account == null) return Result.fail(ErrorCode.VALIDATION_ERROR, "Account is required.");
        if (account.getUsername() == null || account.getUsername().trim().isEmpty()) {
            return Result.fail(ErrorCode.VALIDATION_ERROR, "Username is required.");
        }
        if (plainPassword == null || plainPassword.length() < 6) {
            return Result.fail(ErrorCode.VALIDATION_ERROR, "Password must be at least 6 characters.");
        }
        for (UserAccount existing : users) {
            if (existing.getUsername().equalsIgnoreCase(account.getUsername().trim())) {
                return Result.fail(ErrorCode.DUPLICATE, "Username already exists.");
            }
        }
        String salt = generateSalt();
        account.setSalt(salt);
        account.setPasswordHash(hashPassword(plainPassword, salt));
        account.setActive(true);
        users.add(account);
        return Result.ok(account);
    }

    @Override
    public String hashPassword(String plainPassword, String salt) {
        try {
            String textToHash = salt + ":" + plainPassword;

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = digest.digest(textToHash.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexText = new StringBuilder();
            for (int i = 0; i < hashedBytes.length; i++) {
                byte b = hashedBytes[i];
                String hex = String.format("%02x", b);
                hexText.append(hex);
            }

            return hexText.toString();
        } catch (Exception e) {
            throw new RuntimeException("Could not hash password", e);
        }
    }

    @Override
    public String generateSalt() {
        byte[] bytes = new byte[16];
        SecureRandom random = new SecureRandom();
        random.nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }
}
