package domain.people;

import data.Entity;
import security.Role;

/**
 * Login account for a system user.
 * Password is stored as hash + salt (not plain text).
 */
public class UserAccount implements Entity {
    private String id;
    private String username;
    private String passwordHash;
    private String salt;
    private Role role;
    private boolean active;
    private String linkedPersonId; // optional link to Doctor/Receptionist/etc.

    public UserAccount() {
        this.active = true;
    }

    public UserAccount(String id, String username, String passwordHash, String salt, Role role) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.role = role;
        this.active = true;
    }

    @Override
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public String getLinkedPersonId() { return linkedPersonId; }
    public void setLinkedPersonId(String linkedPersonId) { this.linkedPersonId = linkedPersonId; }
}
