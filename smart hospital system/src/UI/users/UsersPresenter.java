package UI.users;

import common.Result;
import common.StorageException;
import domain.people.AccountFactory;
import domain.people.UserAccount;
import security.AuthService;
import security.AuthorizationGuard;
import security.Permission;
import security.Role;
import java.util.ArrayList;
import java.util.List;

public class UsersPresenter {
    private final UsersView view;
    private final AuthService authService;

    // BONUS: Simple Factory
    private final AccountFactory factory = new AccountFactory();

    private final AuthorizationGuard guard;

    public UsersPresenter(UsersView view, AuthService authService) {
        this(view, authService, null);
    }

    public UsersPresenter(UsersView view, AuthService authService, AuthorizationGuard guard) {
        this.view = view;
        this.authService = authService;
        this.guard = guard;
    }

    public void onCreateUser() {
        try {
            if (guard != null) guard.require(Permission.USER_MANAGE);
            // 1) read data from the screen
            String username = view.getUsername();
            String password = view.getPassword();
            String roleText = view.getSelectedRole();

            // 2) convert text to a named role value
            Role role = Role.valueOf(roleText);

            // 3) create a new account using Factory
            String id = String.format("USR-%04d", authService.accounts().length + 1);
            UserAccount account = factory.createAccount(id, username, "", "", role);

            Result result = authService.registerAccount(account, password);
            if (result.isSuccess()) {
                view.showMessage("User created: " + ((UserAccount) result.getData()).getUsername());
                refresh();
            } else {
                view.showError(result.getMessage());
            }
        } catch (IllegalArgumentException ex) {
            view.showError("Invalid input. Please check the selected role.");
        } catch (SecurityException ex) {
            view.showError(ex.getMessage());
        } catch (StorageException ex) {
            view.showError(message(ex, "Could not create the user."));
        }
    }

    public void refresh() {
        try {
            if (guard != null) guard.require(Permission.USER_MANAGE);
            List<UserAccount> users = new ArrayList<>(java.util.Arrays.asList(authService.accounts()));
            view.showUsers(users);
        } catch (SecurityException ex) {
            view.showError(ex.getMessage());
        }
    }

    private static String message(Exception exception, String fallback) {
        return exception.getMessage() == null ? fallback : exception.getMessage();
    }
}
