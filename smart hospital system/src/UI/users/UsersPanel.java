package UI.users;

import domain.people.UserAccount;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import UI.component.ReadOnlyTableModel;
import java.awt.*;
import java.util.List;

public class UsersPanel extends JPanel implements UsersView {
    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);
    private final JComboBox<String> roleBox = new JComboBox<>(new String[]{"ADMINISTRATOR","RECEPTIONIST","DOCTOR","PHARMACIST","ACCOUNTANT"});
    private final JButton createButton = new JButton("Create User");
    private final DefaultTableModel model = new ReadOnlyTableModel(new Object[]{"ID","Username","Role","Active"});
    private final JTable table = new JTable(model);
    private final JLabel status = new JLabel(" ");
    private UsersPresenter presenter;

    public UsersPanel() {
        setLayout(new BorderLayout(10,10));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Username:")); form.add(usernameField);
        form.add(new JLabel("Password:")); form.add(passwordField);
        form.add(new JLabel("Role:")); form.add(roleBox);
        form.add(createButton);
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        createButton.addActionListener(e -> { if (presenter != null) presenter.onCreateUser(); });
    }

    public void setPresenter(UsersPresenter presenter) { this.presenter = presenter; }

    @Override public String getUsername() { return usernameField.getText().trim(); }
    @Override public String getPassword() { return new String(passwordField.getPassword()); }
    @Override public String getSelectedRole() { return (String) roleBox.getSelectedItem(); }

    @Override
    public void showUsers(List<UserAccount> users) {
        model.setRowCount(0);
        for (UserAccount u : users) {
            model.addRow(new Object[]{u.getId(), u.getUsername(), u.getRole(), u.isActive()});
        }
    }

    @Override public void showMessage(String message) { status.setForeground(new Color(0,128,0)); status.setText(message); }
    @Override public void showError(String message) { status.setForeground(Color.RED); status.setText(message); }
}
