package UI.pharmacy;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import UI.component.PrescriptionItemDialog;
import UI.component.ReadOnlyTableModel;
import domain.pharmacy.Prescription;
import service.dto.PrescriptionSummary;
import service.dto.PrescriptionDetails;
import service.dto.PrescriptionItemView;
import javax.swing.JComboBox;
import javax.swing.JTabbedPane;
import javax.swing.JOptionPane;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class PharmacyPanel extends JPanel implements PharmacyView {
    private static final String[] COLUMNS = {
        "ID", "Medication", "Category", "Stock", "Reorder Level", "Unit Price (EGP)", "Status"
    };

    private PharmacyPresenter presenter;
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable inventoryTable = new JTable(tableModel);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);

    private final JTextField searchField = new JTextField(18);
    private final JTextField prescriptionIdField = new JTextField(12);
    private final JTextField medNameField = new JTextField(14);
    private final JTextField stockQtyField = new JTextField(6);
    private final JTextField newName = new JTextField(12);
    private final JTextField newCategory = new JTextField(10);
    private final JTextField newStock = new JTextField(4);
    private final JTextField newReorder = new JTextField(4);
    private final JTextField newPrice = new JTextField(7);
    private final JComboBox<PrescriptionSummary> pending = new JComboBox<>();
    private final ReadOnlyTableModel rxModel = new ReadOnlyTableModel(
            new Object[]{"Item ID", "Medication", "Dosage", "Frequency", "Days", "Prescribed", "Dispensed", "Remaining", "Instructions"});
    private final JTable rxTable = new JTable(rxModel);
    private PrescriptionDetails currentPrescription;
    private final JLabel rxDetails = new JLabel("Select a pending prescription or enter an Rx ID.");
    private final JLabel statusLabel = new JLabel(" ");

    public PharmacyPanel() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        inventoryTable.setRowSorter(sorter);
        JPanel inventory = new JPanel(new BorderLayout(8, 8));
        inventory.add(buildHeader(), BorderLayout.NORTH);
        inventory.add(new JScrollPane(inventoryTable), BorderLayout.CENTER);
        inventory.add(buildBottomBar(), BorderLayout.SOUTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Inventory", inventory);
        tabs.addTab("Prescriptions", buildPrescriptions());
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 1 && presenter != null) presenter.loadPrescriptions();
        });
        add(tabs, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }

    public void setPresenter(PharmacyPresenter presenter) {
        this.presenter = presenter;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Pharmacy & Inventory");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton filterBtn = new JButton("Search");
        filterBtn.addActionListener(e -> {
            String query = searchField.getText().trim();
            sorter.setRowFilter(query.isEmpty() ? null : RowFilter.regexFilter("(?i)" + query));
        });
        searchPanel.add(new JLabel("Medication:"));
        searchPanel.add(searchField);
        searchPanel.add(filterBtn);

        header.add(title, BorderLayout.WEST);
        header.add(searchPanel, BorderLayout.EAST);
        return header;
    }

    private JPanel buildBottomBar() {
        JPanel wrapper = new JPanel(new BorderLayout(8, 8));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton addStockBtn = new JButton("+ Add Stock");
        addStockBtn.addActionListener(e -> {
            if (presenter != null) {
                presenter.onAddStock(medNameField.getText(), stockQtyField.getText());
            }
        });

        controls.add(new JLabel("  Med:"));
        controls.add(medNameField);
        controls.add(new JLabel("Qty:"));
        controls.add(stockQtyField);
        controls.add(addStockBtn);

        JPanel medication = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        medication.setBorder(BorderFactory.createTitledBorder("Add Medication"));
        medication.add(new JLabel("Name:")); medication.add(newName);
        medication.add(new JLabel("Category:")); medication.add(newCategory);
        medication.add(new JLabel("Stock:")); medication.add(newStock);
        medication.add(new JLabel("Reorder:")); medication.add(newReorder);
        medication.add(new JLabel("Price EGP:")); medication.add(newPrice);
        JButton addMedication = new JButton("Add Medication");
        addMedication.addActionListener(e -> {
            if (presenter != null) presenter.onAddMedication(newName.getText(), newCategory.getText(),
                    newStock.getText(), newReorder.getText(), newPrice.getText());
        });
        medication.add(addMedication);
        JPanel forms = new JPanel();
        forms.setLayout(new javax.swing.BoxLayout(forms, javax.swing.BoxLayout.Y_AXIS));
        forms.add(medication); forms.add(controls);
        wrapper.add(forms, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildPrescriptions() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton view = new JButton("View Rx");
        view.addActionListener(e -> {
            if (presenter != null) presenter.onViewPrescription(prescriptionIdField.getText());
        });
        pending.addActionListener(e -> {
            PrescriptionSummary selected = (PrescriptionSummary) pending.getSelectedItem();
            if (selected != null) prescriptionIdField.setText(selected.id());
        });
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> { if (presenter != null) presenter.loadPrescriptions(); });
        controls.add(new JLabel("Pending:")); controls.add(pending);
        controls.add(new JLabel("Rx ID:")); controls.add(prescriptionIdField); controls.add(view); controls.add(refresh);
        JPanel header = new JPanel(new BorderLayout());
        header.add(controls, BorderLayout.NORTH);
        header.add(rxDetails, BorderLayout.SOUTH);
        panel.add(header, BorderLayout.NORTH);
        panel.add(new JScrollPane(rxTable), BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton dispense = new JButton("Dispense Remaining");
        dispense.addActionListener(e -> dispenseRemaining());
        JButton partial = new JButton("Dispense Selected Amount");
        partial.addActionListener(e -> dispenseSelected());
        JButton link = new JButton("Link and Dispense Selected Text");
        link.addActionListener(e -> linkLegacyItem());
        actions.add(dispense); actions.add(partial); actions.add(link);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private boolean hasViewedPrescription() {
        if (presenter != null && currentPrescription != null
                && currentPrescription.summary().id().equals(prescriptionIdField.getText().trim())) return true;
        setStatusMessage("View the Rx ID before dispensing.", true);
        return false;
    }

    private void dispenseRemaining() {
        if (!hasViewedPrescription()) return;
        StringBuilder message = new StringBuilder("Dispense these remaining prescribed quantities?");
        boolean any = false;
        for (PrescriptionItemView item : currentPrescription.items()) {
            if (item.remaining() == 0) continue;
            if (item.isLegacy()) {
                setStatusMessage("Link unlinked items before dispensing.", true);
                return;
            }
            any = true;
            message.append("\n").append(item.medicationName()).append("  ·  ").append(item.remaining());
        }
        if (!any) { setStatusMessage("Nothing remains to dispense.", true); return; }
        if (JOptionPane.showConfirmDialog(this, message.toString(), "Confirm dispensing", JOptionPane.OK_CANCEL_OPTION)
                == JOptionPane.OK_OPTION) presenter.onDispense(currentPrescription.summary().id());
    }

    private void dispenseSelected() {
        if (!hasViewedPrescription()) return;
        int row = rxTable.getSelectedRow();
        if (row < 0) { setStatusMessage("Select a prescription item first.", true); return; }
        PrescriptionItemView item = currentPrescription.items().get(rxTable.convertRowIndexToModel(row));
        if (item.isLegacy() || item.remaining() <= 0) {
            setStatusMessage("Select a linked item with a remaining quantity.", true); return;
        }
        String input = JOptionPane.showInputDialog(this, "Quantity to dispense for " + item.medicationName()
                + " (maximum " + item.remaining() + ")", String.valueOf(item.remaining()));
        if (input == null) return;
        try {
            int quantity = Integer.parseInt(input.trim());
            if (quantity <= 0 || quantity > item.remaining()) throw new IllegalArgumentException();
            presenter.onDispensePart(currentPrescription.summary().id(), item, quantity);
        } catch (IllegalArgumentException ex) {
            setStatusMessage("Enter a whole quantity from 1 to " + item.remaining() + ".", true);
        }
    }

    private void linkLegacyItem() {
        int row = rxTable.getSelectedRow();
        if (presenter == null || currentPrescription == null || row < 0
                || !currentPrescription.summary().id().equals(prescriptionIdField.getText().trim())) {
            setStatusMessage("View a prescription and select an unlinked item.", true);
            return;
        }
        PrescriptionItemView item = currentPrescription.items().get(rxTable.convertRowIndexToModel(row));
        if (!item.isLegacy()) { setStatusMessage("This item is already linked.", true); return; }
        Prescription.Item replacement = PrescriptionItemDialog.show(this, presenter.medications(), item.instructions());
        if (replacement == null) return;
        String message = "Confirm the medication and prescribed details against the original order before dispensing.\n"
                + replacement.medicationId() + " | " + replacement.dosage() + " | " + replacement.frequency()
                + " | " + replacement.durationDays() + " days | quantity " + replacement.quantity();
        if (JOptionPane.showConfirmDialog(this, message, "Link and dispense", JOptionPane.OK_CANCEL_OPTION)
                == JOptionPane.OK_OPTION)
            presenter.onResolveLegacy(currentPrescription.summary().id(), item, replacement);
    }

    @Override public void setPendingPrescriptions(List<PrescriptionSummary> prescriptions) {
        pending.removeAllItems();
        for (PrescriptionSummary summary : prescriptions) pending.addItem(summary);
    }

    @Override public void clearPrescription() {
        currentPrescription = null;
        rxDetails.setText("Select a pending prescription or enter an Rx ID.");
        rxModel.setRowCount(0);
    }

    @Override public void showPrescription(PrescriptionDetails details) {
        currentPrescription = details;
        PrescriptionSummary summary = details.summary();
        rxDetails.setText("Rx " + summary.id() + " | Consultation " + summary.consultationId()
                + " | Appointment " + summary.appointmentId() + " | Patient " + summary.patientId()
                + " | " + summary.status());
        prescriptionIdField.setText(details.summary().id());
        rxModel.setRowCount(0);
        for (PrescriptionItemView item : details.items()) {
            rxModel.addRow(new Object[]{item.id(), item.medicationName() + " (" + item.medicationId() + ")",
                    item.dosage(), item.frequency(), item.durationDays(), item.quantity(),
                    item.dispensed(), item.remaining(), item.instructions()});
        }
        setStatusMessage(details.summary().id() + " | " + details.summary().patientId()
                + " | " + details.summary().status(), false);
    }

    @Override
    public void setInventoryRows(Object[][] rows) {
        tableModel.setRowCount(0);
        if (rows == null) return;
        for (Object[] row : rows) {
            tableModel.addRow(row);
        }
    }

    @Override
    public void setStatusMessage(String message, boolean isError) {
        statusLabel.setText(message);
    }

    @Override
    public void clearSelection() {
        prescriptionIdField.setText("");
        newName.setText(""); newCategory.setText(""); newStock.setText("");
        newReorder.setText(""); newPrice.setText("");
        medNameField.setText("");
        stockQtyField.setText("");
    }
}
