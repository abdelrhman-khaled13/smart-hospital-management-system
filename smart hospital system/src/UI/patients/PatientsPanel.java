package UI.screen.patients;

import domain.people.Patient;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PatientsPanel extends JPanel implements PatientsView {
    private final JTextField nameField = new JTextField(15);
    private final JTextField phoneField = new JTextField(12);
    private final JTextField addressField = new JTextField(15);
    private final JTextField dobField = new JTextField(10); // yyyy-MM-dd
    private final JTextField emergencyField = new JTextField(12);
    private final JTextField searchField = new JTextField(12);
    private final JButton saveButton = new JButton("Register Patient");
    private final JButton searchButton = new JButton("Search");
    private final JButton refreshButton = new JButton("Refresh");
    private final JLabel status = new JLabel(" ");

    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"ID","Name","Phone","DOB","Address","Status"}, 0);
    private final JTable table = new JTable(model);
    private PatientsPresenter presenter;
    private final PatientTableAdapter adapter = new PatientTableAdapter();

    public PatientsPanel() {
        setLayout(new BorderLayout(10,10));

        JPanel form = new JPanel(new GridLayout(3,4,6,6));
        form.setBorder(BorderFactory.createTitledBorder("Patient Form"));
        form.add(new JLabel("Name:")); form.add(nameField);
        form.add(new JLabel("Phone:")); form.add(phoneField);
        form.add(new JLabel("Address:")); form.add(addressField);
        form.add(new JLabel("DOB (yyyy-MM-dd):")); form.add(dobField);
        form.add(new JLabel("Emergency Contact:")); form.add(emergencyField);
        form.add(saveButton);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);
        top.add(searchPanel, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        saveButton.addActionListener(e -> { if (presenter != null) presenter.onRegister(); });
        searchButton.addActionListener(e -> { if (presenter != null) presenter.onSearch(); });
        refreshButton.addActionListener(e -> { if (presenter != null) presenter.loadPatients(); });
    }

    public void setPresenter(PatientsPresenter presenter) { this.presenter = presenter; }

    @Override public String getPatientName() { return nameField.getText().trim(); }
    @Override public String getPhone() { return phoneField.getText().trim(); }
    @Override public String getAddress() { return addressField.getText().trim(); }
    @Override public String getDobText() { return dobField.getText().trim(); }
    @Override public String getEmergencyContact() { return emergencyField.getText().trim(); }
    @Override public String getSearchKeyword() { return searchField.getText().trim(); }

    @Override
    public void showPatients(List patients) {
        model.setRowCount(0);
        for (Object value : patients) {
            Patient p = (Patient) value;
            model.addRow(adapter.toRow(p));
        }
    }

    @Override public void showMessage(String message) { status.setForeground(new Color(0,128,0)); status.setText(message); }
    @Override public void showError(String message) { status.setForeground(Color.RED); status.setText(message); }

    @Override
    public void clearForm() {
        nameField.setText(""); phoneField.setText(""); addressField.setText(""); dobField.setText(""); emergencyField.setText("");
    }
}
