package security;

import domain.people.UserAccount;

/**
 * Holds the currently logged-in user.
 * Beginner note: this is a simple shared object created by AppContext (no Singleton pattern).
 */
public class SessionContext {
    private UserAccount currentUser;

    public UserAccount getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(UserAccount currentUser) {
        this.currentUser = currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public Role getCurrentRole() {
        return currentUser == null ? null : currentUser.getRole();
    }

    public void clear() {
        currentUser = null;
    }
}
