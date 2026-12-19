package UI.billing;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import service.dto.InvoiceSnapshot;
import javax.swing.JComboBox;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class BillingPanel extends JPanel implements BillingView, UI.mainframe.Navigator.ScreenLifecycle {
    private static final String[] ITEM_COLUMNS = {
        "Description", "Qty", "Unit Price", "Amount"
    };

    private record InvoiceChoice(String id, String patient, String visit, String status, String balance) {
        @Override public String toString() {
            return id + "  |  " + patient + "  |  " + visit + "  |  " + status + "  |  " + balance;
        }
    }
    private final JComboBox<InvoiceChoice> invoiceChoices = new JComboBox<>();
    private String displayedInvoiceId;
    private BillingPresenter presenter;
    private final DefaultTableModel itemsModel = new DefaultTableModel(ITEM_COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable itemsTable = new JTable(itemsModel);

    private final JLabel invoiceTitle = new JLabel("Invoice —");
    private final JLabel patientLabel = new JLabel("No invoice selected");
    private final JLabel invoiceStatusLabel = new JLabel("—");

    private final JLabel subtotalValue = new JLabel("EGP 0");
    private final JLabel discountValue = new JLabel("EGP 0");
    private final JLabel totalValue = new JLabel("EGP 0");
    private final JLabel paidValue = new JLabel("EGP 0");
    private final JLabel remainingValue = new JLabel("EGP 0");

    private final JTextField paymentField = new JTextField(10);
    private final JTextField appointmentIdField = new JTextField(10);
    private final JTextField invoiceIdField = new JTextField(10);
    private final JTextArea historyArea = new JTextArea(6, 20);
    private final JLabel statusLabel = new JLabel(" ");

    public BillingPanel() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildItemsPanel(), BorderLayout.CENTER);
        add(buildSummaryPanel(), BorderLayout.EAST);
        add(statusLabel, BorderLayout.SOUTH);
    }

    @Override public void onShow() { if (presenter != null) presenter.reloadCurrent(); }

    public void setPresenter(BillingPresenter presenter) {
        this.presenter = presenter;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        invoiceTitle.setFont(invoiceTitle.getFont().deriveFont(Font.BOLD, 18f));
        left.add(invoiceTitle);
        left.add(patientLabel);

        header.add(left, BorderLayout.NORTH);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton createInvoiceButton = new JButton("Create from Visit");
        createInvoiceButton.addActionListener(e -> {
            if (presenter != null) presenter.onCreateInvoice(appointmentIdField.getText());
        });
        JButton loadInvoiceButton = new JButton("Load Invoice");
        loadInvoiceButton.addActionListener(e -> {
            if (presenter != null) presenter.onLoadInvoice(invoiceIdField.getText());
        });
        actions.add(new JLabel("Completed visit:"));
        actions.add(appointmentIdField);
        actions.add(createInvoiceButton);
        actions.add(new JLabel("Invoice:"));
        actions.add(invoiceIdField);
        actions.add(loadInvoiceButton);
        JButton sync = new JButton("Sync Medicines");
        sync.addActionListener(e -> {
            if (presenter == null) return;
            int choice = javax.swing.JOptionPane.showConfirmDialog(this,
                    "Include any missing dispensed medicines? Check existing items first to avoid duplicate manual charges. "
                            + "Earlier dispenses without a saved price use the current inventory price.",
                    "Sync medicine charges", javax.swing.JOptionPane.OK_CANCEL_OPTION);
            if (choice == javax.swing.JOptionPane.OK_OPTION) presenter.onSyncMedicines();
        });
        actions.add(sync);
        actions.add(invoiceStatusLabel);
        header.add(actions, BorderLayout.CENTER);
        JPanel finder = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        finder.add(new JLabel("Find invoice:"));
        finder.add(invoiceChoices);
        JButton open = new JButton("Open Selected");
        open.addActionListener(e -> {
            InvoiceChoice choice = (InvoiceChoice) invoiceChoices.getSelectedItem();
            if (presenter != null && choice != null) presenter.onLoadInvoice(choice.id());
        });
        JButton refresh = new JButton("Refresh List");
        refresh.addActionListener(e -> { if (presenter != null) presenter.loadInvoices(); });
        finder.add(open); finder.add(refresh);
        header.add(finder, BorderLayout.SOUTH);
        return header;
    }

    private JPanel buildItemsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Invoice Items"));
        panel.add(new JScrollPane(itemsTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildSummaryPanel() {
        JPanel summary = new JPanel();
        summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
        summary.setBorder(BorderFactory.createTitledBorder("Payment Summary"));

        JPanel totals = new JPanel(new GridLayout(5, 2, 8, 6));
        totals.add(new JLabel("Subtotal:"));
        totals.add(subtotalValue);
        totals.add(new JLabel("Discount:"));
        totals.add(discountValue);
        totals.add(new JLabel("Total:"));
        totals.add(totalValue);
        totals.add(new JLabel("Paid:"));
        totals.add(paidValue);
        totals.add(new JLabel("Remaining:"));
        totals.add(remainingValue);

        JPanel payRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton payButton = new JButton("Process Payment");
        payButton.addActionListener(e -> {
            if (presenter != null) {
                presenter.onProcessPayment(paymentField.getText());
            }
        });
        payRow.add(new JLabel("Amount:"));
        payRow.add(paymentField);
        payRow.add(payButton);

        historyArea.setEditable(false);

        summary.add(totals);
        summary.add(Box.createVerticalStrut(10));
        summary.add(payRow);
        summary.add(Box.createVerticalStrut(10));
        summary.add(new JLabel("Payment History:"));
        summary.add(new JScrollPane(historyArea));
        return summary;
    }

    @Override public void setInvoiceChoices(List<InvoiceSnapshot> invoices) {
        InvoiceChoice selected = (InvoiceChoice) invoiceChoices.getSelectedItem();
        String selectedId = displayedInvoiceId != null ? displayedInvoiceId : selected == null ? null : selected.id();
        invoiceChoices.removeAllItems();
        for (InvoiceSnapshot invoice : invoices) {
            InvoiceChoice choice = new InvoiceChoice(invoice.id(), invoice.patientId(), invoice.appointmentId(),
                    invoice.status().name().replace('_', ' '), invoice.remaining().toString());
            invoiceChoices.addItem(choice);
            if (choice.id().equals(selectedId)) invoiceChoices.setSelectedItem(choice);
        }
    }

    @Override
    public void setInvoiceHeader(String invoiceId, String patientInfo, String status) {
        displayedInvoiceId = invoiceId;
        invoiceIdField.setText(invoiceId);
        invoiceTitle.setText("Invoice " + invoiceId);
        patientLabel.setText(patientInfo);
        invoiceStatusLabel.setText(status);
    }

    @Override
    public void setInvoiceItems(Object[][] rows) {
        itemsModel.setRowCount(0);
        if (rows == null) return;
        for (Object[] row : rows) {
            itemsModel.addRow(row);
        }
    }

    @Override
    public void setPaymentSummary(
            String subtotal,
            String discount,
            String total,
            String paid,
            String remaining) {
        subtotalValue.setText(subtotal);
        discountValue.setText(discount);
        totalValue.setText(total);
        paidValue.setText(paid);
        remainingValue.setText(remaining);
    }

    @Override
    public void setPaymentHistory(String historyText) {
        historyArea.setText(historyText == null ? "" : historyText);
    }

    @Override
    public void setStatusMessage(String message, boolean isError) {
        statusLabel.setText(message);
    }

    @Override
    public void clearPaymentInput() {
        paymentField.setText("");
    }
}
