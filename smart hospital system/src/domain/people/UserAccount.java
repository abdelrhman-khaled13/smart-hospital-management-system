package domain.people;

import data.Entity;
import security.Permission;
import security.Role;

public final class UserAccount implements Entity {
    private String id;
    private String username;
    private String displayName;
    private String phone;
    private Role role;
    private boolean active = true;
    private String passwordHash;
    private Permission[] permissions = new Permission[0];

    public UserAccount() { }
    public UserAccount(String id, String username, String displayName, String phone, Role role) {
        this.id = id; this.username = username; this.displayName = displayName; this.phone = phone;
        setRole(role);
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
    public void setRole(Role role) {
        this.role = role;
        this.permissions = role == null ? new Permission[0] : role.permissions();
    }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public Permission[] getPermissions() { return permissions.clone(); }
    public void setPermissions(Permission[] permissions) {
        if (permissions == null) throw new IllegalArgumentException("Permissions are required.");
        for (Permission permission : permissions) {
            if (permission == null) throw new IllegalArgumentException("Permission entries cannot be null.");
        }
        this.permissions = permissions.clone();
    }
    public boolean hasPermission(Permission permission) {
        if (permission == null) return false;
        for (Permission granted : permissions) {
            if (granted.equals(permission)) return true;
        }
        return false;
    }
}
