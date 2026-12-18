package UI.screen.login;

import javax.swing.*;
import java.awt.*;

/**
 * Simple login screen panel.
 * Beginner note: Panel is UI only. Presenter handles logic.
 */
public class LoginPanel extends JPanel implements LoginView {
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JButton loginButton = new JButton("Login");
    private final JLabel messageLabel = new JLabel(" ");

    private LoginPresenter presenter;

    public LoginPanel() {
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5,5,5,5);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("CareFlow Login");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));

        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        add(title, c);

        c.gridy++;
        JLabel demoHint = new JLabel("Demo sign-in: admin / Admin123!");
        demoHint.setForeground(new Color(90, 100, 112));
        add(demoHint, c);

        c.gridwidth = 1; c.gridy++;
        add(new JLabel("Username:"), c);
        c.gridx = 1;
        add(usernameField, c);

        c.gridx = 0; c.gridy++;
        add(new JLabel("Password:"), c);
        c.gridx = 1;
        add(passwordField, c);

        c.gridx = 0; c.gridy++; c.gridwidth = 2;
        add(loginButton, c);

        c.gridy++;
        messageLabel.setForeground(Color.RED);
        add(messageLabel, c);

        loginButton.addActionListener(e -> {
            if (presenter != null) presenter.onLogin();
        });
    }

    public void setPresenter(LoginPresenter presenter) { this.presenter = presenter; }

    @Override
    public String getUsername() { return usernameField.getText().trim(); }

    @Override
    public String getPassword() { return new String(passwordField.getPassword()); }

    @Override
    public void showError(String message) {
        messageLabel.setForeground(Color.RED);
        messageLabel.setText(message);
    }

    @Override
    public void showSuccess(String message) {
        messageLabel.setForeground(new Color(0, 128, 0));
        messageLabel.setText(message);
    }

    @Override
    public void clearForm() {
        usernameField.setText("");
        passwordField.setText("");
    }
}
