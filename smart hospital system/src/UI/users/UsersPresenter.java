package com.careflow.ui.screen.users;

import com.careflow.common.Result;
import com.careflow.domain.people.AccountFactory;
import com.careflow.domain.people.UserAccount;
import com.careflow.security.AuthService;
import com.careflow.security.Role;
import java.util.ArrayList;
import java.util.List;

public class UsersPresenter {
    private final UsersView view;
    private final AuthService authService;

    // BONUS: Simple Factory
    private final AccountFactory factory = new AccountFactory();

    // Simple local list for displaying created users on the screen.
    private final List<UserAccount> users = new ArrayList<UserAccount>();
    private int counter = 1;

    public UsersPresenter(UsersView view, AuthService authService) {
        this.view = view;
        this.authService = authService;
    }

    public void onCreateUser() {
        try {
            // 1) read data from the screen
            String username = view.getUsername();
            String password = view.getPassword();
            String roleText = view.getSelectedRole();

            // 2) convert text to Role enum
            Role role = Role.valueOf(roleText);

            // 3) create a new account using Factory
            String id = "U" + counter;
            UserAccount account = factory.createAccount(id, username, "", "", role);

            // 4) ask AuthService to hash password and save account
            Result<UserAccount> result = authService.registerAccount(account, password);

            if (result.isSuccess()) {
                counter = counter + 1;
                users.add(result.getData());
                view.showMessage("User created: " + result.getData().getUsername());
                view.showUsers(users);
            } else {
                view.showError(result.getMessage());
            }

        } catch (IllegalArgumentException ex) {
            view.showError("Invalid input. Please check the selected role.");
        }
    }

    public void refresh() {
        view.showUsers(users);
    }
}
