package security;

import common.ErrorCode;
import common.Result;
import common.StorageException;
import domain.people.UserAccount;
import service.UserAccountRepository;

import java.util.List;

public final class AuthService {
    private final UserAccountRepository accounts;
    private final AuthorizationGuard guard;
    private UserAccount currentUser;

    public AuthService(AuthorizationGuard guard, UserAccountRepository accounts) {
        if (guard == null || accounts == null) {
            throw new IllegalArgumentException("Authorization guard and user repository are required.");
        }
        this.guard = guard;
        this.accounts = accounts;
    }

    public Result registerAccount(UserAccount account, String password) throws StorageException {
        guard.require(Permission.USER_MANAGE);
        return addAccount(account, password);
    }

    public Result bootstrapFirstAccount(UserAccount account, String password) throws StorageException {
        if (!accounts.findAll().isEmpty()) return Result.ok();
        return addAccount(account, password);
    }

    private Result addAccount(UserAccount account, String password) throws StorageException {
        if (account == null || account.getId() == null || account.getId().isBlank()
                || account.getUsername() == null || account.getUsername().isBlank()
                || account.getRole() == null || password == null || password.length() < 8) {
            return Result.fail(ErrorCode.VALIDATION_FAILED,
                    "Provide an account, role, and password of at least 8 characters.");
        }
        List<UserAccount> existingAccounts = accounts.findAll();
        for (UserAccount existing : existingAccounts) {
            if (existing.getUsername().equalsIgnoreCase(account.getUsername().trim())) {
                return Result.fail(ErrorCode.DUPLICATE_ENTRY, "That username is already registered.");
            }
            if (account.getId().equals(existing.getId())) {
                return Result.fail(ErrorCode.DUPLICATE_ENTRY, "That account id is already registered.");
            }
        }
        account.setUsername(account.getUsername().trim());
        account.setPasswordHash(PasswordHasher.hash(password));
        account.setPermissions(account.getRole().permissions());
        accounts.save(account);
        return Result.ok(account);
    }

    public Result login(String username, String password) {
        if (username == null || password == null) {
            return Result.fail(ErrorCode.UNAUTHORIZED, "Invalid username or password.");
        }
        UserAccount account = findByUsername(username);
        if (account == null || !account.isActive()
                || !PasswordHasher.verify(password, account.getPasswordHash())) {
            guard.setCurrentUser(null);
            currentUser = null;
            return Result.fail(ErrorCode.UNAUTHORIZED, "Invalid username or password.");
        }
        guard.setCurrentUser(account);
        currentUser = account;
        return Result.ok(account);
    }

    public Result logout() {
        guard.setCurrentUser(null);
        currentUser = null;
        return Result.ok();
    }

    public UserAccount currentUser() {
        return currentUser;
    }

    public UserAccount[] accounts() {
        guard.require(Permission.USER_MANAGE);
        return accounts.findAll().toArray(new UserAccount[0]);
    }

    private UserAccount findByUsername(String username) {
        String normalized = username.trim();
        for (UserAccount account : accounts.findAll()) {
            if (account.getUsername().equalsIgnoreCase(normalized)) return account;
        }
        return null;
    }
}
