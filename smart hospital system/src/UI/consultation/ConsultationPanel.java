package UI.consultation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class ConsultationPanel extends JPanel implements ConsultationView {
    private ConsultationPresenter presenter;

    private final JLabel patientHeader = new JLabel("No patient selected");
    private final JLabel patientDetails = new JLabel("");
    private final JLabel allergiesLabel = new JLabel("Allergies: —");
    private final JTextArea historyArea = new JTextArea(6, 20);

    private final JTextField bpField = new JTextField();
    private final JTextField hrField = new JTextField();
    private final JTextField tempField = new JTextField();
    private final JTextField o2Field = new JTextField();

    private final JTextField diagnosisField = new JTextField();
    private final JTextArea notesArea = new JTextArea(4, 30);
    private final JTextArea prescriptionArea = new JTextArea(3, 30);

    private final JButton completeButton = new JButton("Complete Visit");
    private final JLabel statusLabel = new JLabel(" ");

    public ConsultationPanel() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildSummaryPanel(), BorderLayout.WEST);
        add(buildWorkspacePanel(), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        completeButton.setEnabled(false);
        completeButton.addActionListener(e -> {
            if (presenter != null) {
                presenter.onCompleteVisit(
                        bpField.getText().trim(),
                        hrField.getText().trim(),
                        tempField.getText().trim(),
                        o2Field.getText().trim(),
                        diagnosisField.getText().trim(),
                        notesArea.getText().trim(),
                        prescriptionArea.getText().trim());
            }
        });
    }

    public void setPresenter(ConsultationPresenter presenter) {
        this.presenter = presenter;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        patientHeader.setFont(patientHeader.getFont().deriveFont(Font.BOLD, 18f));
        info.add(patientHeader);
        info.add(patientDetails);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(completeButton);

        header.add(info, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private JPanel buildSummaryPanel() {
        JPanel summary = new JPanel();
        summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
        summary.setBorder(BorderFactory.createTitledBorder("Patient Summary"));

        historyArea.setEditable(false);
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);

        summary.add(allergiesLabel);
        summary.add(Box.createVerticalStrut(8));
        summary.add(new JLabel("Previous Visits:"));
        summary.add(new JScrollPane(historyArea));
        return summary;
    }

    private JPanel buildWorkspacePanel() {
        JPanel workspace = new JPanel();
        workspace.setLayout(new BoxLayout(workspace, BoxLayout.Y_AXIS));

        JPanel vitals = new JPanel(new GridLayout(2, 4, 8, 8));
        vitals.setBorder(BorderFactory.createTitledBorder("Vital Signs"));
        vitals.add(new JLabel("Blood Pressure"));
        vitals.add(new JLabel("Heart Rate (bpm)"));
        vitals.add(new JLabel("Temperature (°C)"));
        vitals.add(new JLabel("Oxygen (%)"));
        vitals.add(bpField);
        vitals.add(hrField);
        vitals.add(tempField);
        vitals.add(o2Field);

        JPanel clinical = new JPanel();
        clinical.setLayout(new BoxLayout(clinical, BoxLayout.Y_AXIS));
        clinical.setBorder(BorderFactory.createTitledBorder("Diagnosis & Notes"));
        clinical.add(new JLabel("Diagnosis:"));
        clinical.add(diagnosisField);
        clinical.add(Box.createVerticalStrut(8));
        clinical.add(new JLabel("Clinical Notes:"));
        clinical.add(new JScrollPane(notesArea));
        clinical.add(Box.createVerticalStrut(8));
        clinical.add(new JLabel("Prescription (optional):"));
        clinical.add(new JScrollPane(prescriptionArea));

        workspace.add(vitals);
        workspace.add(Box.createVerticalStrut(12));
        workspace.add(clinical);
        return workspace;
    }

    @Override
    public void setPatientSummary(String patientName, String details, String allergies, String history) {
        patientHeader.setText("Patient: " + patientName);
        patientDetails.setText(details);
        allergiesLabel.setText("Allergies: " + (allergies == null || allergies.isBlank() ? "None" : allergies));
        historyArea.setText(history == null ? "" : history);
    }

    @Override
    public void setStatusMessage(String message, boolean isError) {
        statusLabel.setText(message);
    }

    @Override
    public void clearForm() {
        bpField.setText("");
        hrField.setText("");
        tempField.setText("");
        o2Field.setText("");
        diagnosisField.setText("");
        notesArea.setText("");
        prescriptionArea.setText("");
    }

    @Override
    public void setCompleteEnabled(boolean enabled) {
        completeButton.setEnabled(enabled);
    }
}