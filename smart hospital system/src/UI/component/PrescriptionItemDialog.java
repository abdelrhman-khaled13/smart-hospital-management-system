package UI.component;

import domain.pharmacy.PrescribedQuantity;
import domain.pharmacy.Prescription;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public final class PrescriptionItemDialog {
    private PrescriptionItemDialog() {}

    public static Prescription.Item show(Component parent, List<MedicationOption> medications, String instructions) {
        JComboBox<Object> medicine = new JComboBox<>(medications.toArray());
        medicine.setEditable(true);
        medicine.setSelectedItem("");
        JComboBox<String> schedule = new JComboBox<>(new String[]{"Fixed schedule", "Other schedule"});
        JTextField units = new JTextField(12), doses = new JTextField(12), unitName = new JTextField(16);
        JTextField days = new JTextField(8), dosage = new JTextField(20), frequency = new JTextField(20);
        JTextField quantity = new JTextField(8), notes = new JTextField(instructions == null ? "" : instructions, 20);
        JLabel calculated = new JLabel("—");

        JPanel fixed = new JPanel(new GridLayout(0, 2, 8, 8));
        fixed.add(new JLabel("Stock unit (e.g. tablets)")); fixed.add(unitName);
        fixed.add(new JLabel("Stock units per dose")); fixed.add(units);
        fixed.add(new JLabel("Doses per day")); fixed.add(doses);
        fixed.add(new JLabel("Calculated quantity")); fixed.add(calculated);
        JPanel other = new JPanel(new GridLayout(0, 2, 8, 8));
        other.add(new JLabel("Dosage as prescribed")); other.add(dosage);
        other.add(new JLabel("Frequency as prescribed")); other.add(frequency);
        other.add(new JLabel("Prescribed stock quantity")); other.add(quantity);
        CardLayout cards = new CardLayout();
        JPanel scheduleFields = new JPanel(cards);
        scheduleFields.add(fixed, "fixed"); scheduleFields.add(other, "other");
        schedule.addActionListener(e -> cards.show(scheduleFields, schedule.getSelectedIndex() == 0 ? "fixed" : "other"));

        Runnable update = () -> {
            try {
                int count = PrescribedQuantity.forFixedSchedule(number(units), number(doses), number(days));
                calculated.setText(String.valueOf(count));
            } catch (IllegalArgumentException | ArithmeticException ex) {
                calculated.setText("—");
            }
        };
        DocumentListener listener = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { update.run(); }
            public void removeUpdate(DocumentEvent e) { update.run(); }
            public void changedUpdate(DocumentEvent e) { update.run(); }
        };
        units.getDocument().addDocumentListener(listener);
        doses.getDocument().addDocumentListener(listener);
        days.getDocument().addDocumentListener(listener);

        JPanel form = new JPanel(new GridLayout(0, 1, 8, 8));
        JPanel common = new JPanel(new GridLayout(0, 2, 8, 8));
        common.add(new JLabel("Medication name or ID")); common.add(medicine);
        common.add(new JLabel("Schedule")); common.add(schedule);
        common.add(new JLabel("Duration (days)")); common.add(days);
        form.add(common); form.add(scheduleFields);
        JPanel extra = new JPanel(new GridLayout(0, 2, 8, 8));
        extra.add(new JLabel("Instructions")); extra.add(notes);
        form.add(extra);

        while (JOptionPane.showConfirmDialog(parent, form, "Prescription item",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            Object selected = medicine.getEditor().getItem();
            String id = selected instanceof MedicationOption option ? option.id()
                    : selected == null ? "" : selected.toString().trim();
            try {
                int duration = number(days);
                if (id.isBlank() || "FREE_TEXT".equalsIgnoreCase(id) || duration <= 0)
                    throw new IllegalArgumentException();
                if (schedule.getSelectedIndex() == 0) {
                    int perDose = number(units), perDay = number(doses);
                    int count = PrescribedQuantity.forFixedSchedule(perDose, perDay, duration);
                    String unit = unitName.getText().trim();
                    if (unit.isEmpty()) throw new IllegalArgumentException();
                    return new Prescription.Item(id, perDose + " " + unit + " per dose",
                            perDay + (perDay == 1 ? " time per day" : " times per day"), duration, count, notes.getText().trim());
                }
                int count = number(quantity);
                if (dosage.getText().isBlank() || frequency.getText().isBlank() || count <= 0)
                    throw new IllegalArgumentException();
                return new Prescription.Item(id, dosage.getText().trim(), frequency.getText().trim(),
                        duration, count, notes.getText().trim());
            } catch (IllegalArgumentException | ArithmeticException ex) {
                JOptionPane.showMessageDialog(parent, "Enter the medication, duration and all schedule fields. "
                        + "Quantities must be positive whole stock units and within range.",
                        "Check item", JOptionPane.WARNING_MESSAGE);
            }
        }
        return null;
    }

    private static int number(JTextField field) {
        int value = Integer.parseInt(field.getText().trim());
        if (value <= 0) throw new IllegalArgumentException("Enter a positive number.");
        return value;
    }
}
