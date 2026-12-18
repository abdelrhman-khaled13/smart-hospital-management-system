package security;

import common.Result;
import domain.people.UserAccount;

/**
 * Authentication service contract (owned by P2).
 */
public interface AuthService {
    Result<UserAccount> login(String username, String password);
    Result<UserAccount> registerAccount(UserAccount account, String plainPassword);
    String hashPassword(String plainPassword, String salt);
    String generateSalt();
}
