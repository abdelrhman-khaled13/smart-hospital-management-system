package domain.people;

import data.Entity;
import security.Role;

public final class UserAccount implements Entity {
    private String id;
    private String username;
    private String displayName;
    private String phone;
    private Role role;
    private boolean active = true;
    private String passwordHash;

    public UserAccount() { }
    public UserAccount(String id, String username, String displayName, String phone, Role role) {
        this.id = id; this.username = username; this.displayName = displayName; this.phone = phone; this.role = role;
    }
    @Override public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
}
