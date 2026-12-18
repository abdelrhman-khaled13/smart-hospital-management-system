package domain.people;

import security.Role;

public final class AccountFactory {
    public UserAccount createAccount(String id, String username, String displayName, String phone, Role role) {
        if (username == null || username.isBlank() || role == null) {
            throw new IllegalArgumentException("Username and role are required.");
        }
        return new UserAccount(id, username.trim(), displayName, phone, role);
    }
}
