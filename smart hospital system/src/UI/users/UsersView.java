package com.careflow.ui.screen.users;

import com.careflow.domain.people.UserAccount;
import java.util.List;

public interface UsersView {
    String getUsername();
    String getPassword();
    String getSelectedRole();
    void showUsers(List<UserAccount> users);
    void showMessage(String message);
    void showError(String message);
}
