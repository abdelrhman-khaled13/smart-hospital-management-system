package com.careflow.ui.screen.login;

public interface LoginView {
    String getUsername();
    String getPassword();
    void showError(String message);
    void showSuccess(String message);
    void clearForm();
}
