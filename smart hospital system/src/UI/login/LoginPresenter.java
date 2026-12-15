package com.careflow.ui.screen.login;

import com.careflow.common.Result;
import com.careflow.domain.people.UserAccount;
import com.careflow.security.AuthService;

/**
 */
public class LoginPresenter {
    private final LoginView view;
    private final AuthService authService;
    private Runnable onLoginSuccess; //      (  )

    public LoginPresenter(LoginView view, AuthService authService) {
        this.view = view;
        this.authService = authService;
    }

    public void setOnLoginSuccess(Runnable onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;
    }

    public void onLogin() {
        String username = view.getUsername();
        String password = view.getPassword();

        Result<UserAccount> result = authService.login(username, password);

        if (result.isSuccess()) {
            UserAccount user = result.getData();
            view.showSuccess("Welcome, " + user.getUsername());
            view.clearForm();

            if (onLoginSuccess != null) {
                onLoginSuccess.run();
            }
        } else {
            view.showError(result.getMessage());
        }
    }
}
