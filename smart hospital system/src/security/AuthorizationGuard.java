package security;

public class AuthorizationGuard {

    private Role currentRole;
    private domain.people.UserAccount currentUser;

    public AuthorizationGuard() {
    }

    public AuthorizationGuard(Role initialRole) {
        this.currentRole = initialRole;
    }

    public void setCurrentRole(Role role) {
        this.currentRole = role;
        this.currentUser = null;
    }

    public void setCurrentUser(domain.people.UserAccount user) {
        this.currentUser = user;
        this.currentRole = user == null ? null : user.getRole();
    }

    public Role currentRole() {
        return currentRole;
    }

    public boolean allows(Permission permission) {
        if (currentUser != null) return currentUser.hasPermission(permission);
        return currentRole != null && currentRole.can(permission);
    }

    public void require(Permission permission) {
        if (permission == null) {
            throw new IllegalArgumentException("Permission is required");
        }
        Role role = currentRole;
        if (!allows(permission)) {
            String roleName = role == null ? "anonymous user" : role.displayName();
            throw new SecurityException(roleName + " is not allowed to " + permission.name());
        }
    }
}
