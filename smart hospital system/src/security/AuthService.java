package security;

import common.ErrorCode;
import common.Result;
import domain.people.UserAccount;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class AuthService {
    private UserAccount[] accounts = new UserAccount[0];
    private final AuthorizationGuard guard;
    private UserAccount currentUser;

    public AuthService(AuthorizationGuard guard) {
        if (guard == null) throw new IllegalArgumentException("Authorization guard is required");
        this.guard = guard;
    }

    public synchronized Result registerAccount(UserAccount account, String password) {
        guard.require(Permission.USER_MANAGE);
        return addAccount(account, password);
    }

    public synchronized Result bootstrapFirstAccount(UserAccount account, String password) {
        if (accounts.length != 0) return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, "Initial account setup is already complete.");
        return addAccount(account, password);
    }

    private Result addAccount(UserAccount account, String password) {
        if (account == null || account.getId() == null || account.getId().isBlank()
                || account.getUsername() == null || account.getUsername().isBlank()
                || account.getRole() == null || password == null || password.length() < 8) {
            return Result.fail(ErrorCode.VALIDATION_FAILED, "Provide an account, role, and password of at least 8 characters.");
        }
        if (findByUsername(account.getUsername()) != null) {
            return Result.fail(ErrorCode.DUPLICATE_ENTRY, "That username is already registered.");
        }
        for (UserAccount existing : accounts) {
            if (account.getId().equals(existing.getId())) return Result.fail(ErrorCode.DUPLICATE_ENTRY, "That account id is already registered.");
        }
        account.setPasswordHash(hash(password));
        accounts = append(accounts, account);
        return Result.ok(account);
    }

    public synchronized Result login(String username, String password) {
        if (username == null || password == null) {
            return Result.fail(ErrorCode.UNAUTHORIZED, "Invalid username or password.");
        }
        UserAccount account = findByUsername(username);
        if (account == null || !account.isActive() || !constantTimeEquals(account.getPasswordHash(), hash(password))) {
            guard.setCurrentRole(null);
            currentUser = null;
            return Result.fail(ErrorCode.UNAUTHORIZED, "Invalid username or password.");
        }
        guard.setCurrentRole(account.getRole());
        currentUser = account;
        return Result.ok(account);
    }

    public synchronized Result logout() {
        guard.setCurrentRole(null);
        currentUser = null;
        return Result.ok();
    }

    public synchronized UserAccount currentUser() { return currentUser; }

    public synchronized UserAccount[] accounts() {
        guard.require(Permission.USER_MANAGE);
        return accounts.clone();
    }

    private UserAccount findByUsername(String username) {
        for (UserAccount account : accounts) {
            if (account.getUsername().equalsIgnoreCase(username.trim())) return account;
        }
        return null;
    }

    private static UserAccount[] append(UserAccount[] source, UserAccount item) {
        UserAccount[] updated = new UserAccount[source.length + 1];
        System.arraycopy(source, 0, updated, 0, source.length);
        updated[source.length] = item;
        return updated;
    }

    private static String hash(String value) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder output = new StringBuilder(bytes.length * 2);
            for (byte current : bytes) output.append(String.format("%02x", current & 0xff));
            return output.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable", ex);
        }
    }

    private static boolean constantTimeEquals(String expected, String actual) {
        return expected != null && MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), actual.getBytes(StandardCharsets.UTF_8));
    }
}
