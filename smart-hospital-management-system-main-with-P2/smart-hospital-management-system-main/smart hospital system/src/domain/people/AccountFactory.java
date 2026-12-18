package domain.people;

import security.Role;

/**
 * BONUS PATTERN (Simple Factory).
 *
 */
public class AccountFactory {

    public UserAccount createAccount(String id, String username, String passwordHash, String salt, Role role) {
        UserAccount account = new UserAccount();

        account.setId(id);
        account.setUsername(username);
        account.setPasswordHash(passwordHash);
        account.setSalt(salt);

        if (role == null) {
            account.setRole(Role.RECEPTIONIST);
        } else {
            account.setRole(role);
        }

        account.setActive(true);

        return account;
    }
}
