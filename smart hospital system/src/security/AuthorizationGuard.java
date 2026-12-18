package security;

public class AuthorizationGuard {

    private volatile Role currentRole;

    public AuthorizationGuard() {
    }

    public AuthorizationGuard(Role initialRole) {
        this.currentRole = initialRole;
    }

    public void setCurrentRole(Role role) {
        this.currentRole = role;
    }

    public Role currentRole() {
        return currentRole;
    }

    public boolean allows(Permission permission) {
        Role role = currentRole;
        return role != null && role.can(permission);
    }

    public void require(Permission permission) {
        if (permission == null) {
            throw new IllegalArgumentException("Permission is required");
        }
        Role role = currentRole;
        if (role == null || !role.can(permission)) {
            String roleName = role == null ? "anonymous user" : role.displayName();
            throw new SecurityException(roleName + " is not allowed to " + permission.name());
        }
    }
}
