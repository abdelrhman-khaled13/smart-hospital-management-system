package UI.consultation;

import java.awt.BorderLayout;
import UI.component.MedicationOption;
import UI.component.PrescriptionItemDialog;
import UI.component.ReadOnlyTableModel;
import domain.pharmacy.Prescription;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JTable;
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
    private final JTextArea allergiesArea = new JTextArea(3, 24);
    private final JTextArea historyArea = new JTextArea(6, 20);

    private final JTextField bpField = new JTextField();
    private final JTextField hrField = new JTextField();
    private final JTextField tempField = new JTextField();
    private final JTextField o2Field = new JTextField();

    private final JTextField diagnosisField = new JTextField();
    private final JTextArea notesArea = new JTextArea(4, 30);
    private final List<Prescription.Item> prescriptionItems = new ArrayList<>();
    private final ReadOnlyTableModel prescriptionModel = new ReadOnlyTableModel(
            new Object[]{"Medication", "Dosage", "Frequency", "Days", "Quantity", "Instructions"});
    private final JTable prescriptionTable = new JTable(prescriptionModel);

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
                        prescriptionItems.toArray(new Prescription.Item[0]));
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

        allergiesArea.setEditable(false);
        allergiesArea.setLineWrap(true);
        allergiesArea.setWrapStyleWord(true);
        summary.add(new JLabel("Allergies:"));
        summary.add(new JScrollPane(allergiesArea));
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
        JPanel prescription = new JPanel(new BorderLayout(6, 6));
        prescription.setBorder(BorderFactory.createTitledBorder("Prescription items (optional)"));
        prescription.add(new JScrollPane(prescriptionTable), BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add Item");
        add.addActionListener(e -> addPrescriptionItem());
        JButton remove = new JButton("Remove Selected");
        remove.addActionListener(e -> {
            int row = prescriptionTable.getSelectedRow();
            if (row >= 0) {
                int index = prescriptionTable.convertRowIndexToModel(row);
                prescriptionItems.remove(index);
                prescriptionModel.removeRow(index);
            }
        });
        actions.add(add); actions.add(remove);
        prescription.add(actions, BorderLayout.SOUTH);
        clinical.add(prescription);

        workspace.add(vitals);
        workspace.add(Box.createVerticalStrut(12));
        workspace.add(clinical);
        return workspace;
    }

    private void addPrescriptionItem() {
        if (presenter == null) return;
        List<MedicationOption> options = presenter.medications();
        Prescription.Item item = PrescriptionItemDialog.show(this, options, "");
        if (item == null) return;
        for (Prescription.Item existing : prescriptionItems) {
            if (existing.medicationId().equalsIgnoreCase(item.medicationId())) {
                setStatusMessage("This medication is already on the prescription.", true);
                return;
            }
        }
        String label = item.medicationId();
        for (MedicationOption option : options) if (option.id().equals(item.medicationId())) label = option.toString();
        prescriptionItems.add(item);
        prescriptionModel.addRow(new Object[]{label, item.dosage(), item.frequency(), item.durationDays(),
                item.quantity(), item.instructions()});
    }

    @Override
    public void setPatientSummary(String patientName, String details, String allergies, String history) {
        patientHeader.setText("Patient: " + patientName);
        patientDetails.setText(details);
        allergiesArea.setText(allergies == null || allergies.isBlank() ? "Not recorded" : allergies);
        allergiesArea.setCaretPosition(0);
        historyArea.setText(history == null ? "" : history);
        historyArea.setCaretPosition(0);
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
        prescriptionItems.clear(); prescriptionModel.setRowCount(0);
    }

    @Override public void showPrescriptionReceipt(String id, String consultationId, Prescription.Item[] items) {
        StringBuilder text = new StringBuilder("Prescription ID: ").append(id).append("\nConsultation ID: ").append(consultationId);
        for (Prescription.Item item : items) {
            text.append("\n").append(item.medicationId()).append(" | ").append(item.dosage())
                    .append(" | ").append(item.frequency()).append(" | ").append(item.durationDays())
                    .append(" days | quantity ").append(item.quantity());
        }
        javax.swing.JOptionPane.showMessageDialog(this, text.toString(), "Prescription saved",
                javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void setCompleteEnabled(boolean enabled) {
        completeButton.setEnabled(enabled);
    }
}