package UI.login;

import common.Result;
import domain.people.UserAccount;
import security.AuthService;

public class LoginPresenter {
    @FunctionalInterface
    public interface LoginSuccessAction {
        void run();
    }

    private final LoginView view;
    private final AuthService authService;
    private LoginSuccessAction onLoginSuccess;

    public LoginPresenter(LoginView view, AuthService authService) {
        this.view = view;
        this.authService = authService;
    }

    public void setOnLoginSuccess(LoginSuccessAction onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;
    }

    public void onLogin() {
        String username = view.getUsername();
        String password = view.getPassword();
        Result result = authService.login(username, password);
        if (!result.isSuccess()) {
            view.showError(result.getMessage());
            return;
        }
        UserAccount user = (UserAccount) result.getData();
        view.showSuccess("Welcome, " + user.getUsername());
        view.clearForm();
        if (onLoginSuccess != null) onLoginSuccess.run();
    }
}
