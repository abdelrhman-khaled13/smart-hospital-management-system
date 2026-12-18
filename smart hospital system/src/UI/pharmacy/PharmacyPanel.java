package UI.pharmacy;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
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
        "Medication", "Category", "Stock", "Reorder Level", "Unit Price (EGP)", "Status"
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
    private final JLabel statusLabel = new JLabel(" ");

    public PharmacyPanel() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        inventoryTable.setRowSorter(sorter);
        add(buildHeader(), BorderLayout.NORTH);
        add(new JScrollPane(inventoryTable), BorderLayout.CENTER);
        add(buildBottomBar(), BorderLayout.SOUTH);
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
        JButton dispenseBtn = new JButton("Dispense Rx");
        dispenseBtn.addActionListener(e -> {
            if (presenter != null) {
                presenter.onDispense(prescriptionIdField.getText());
            }
        });

        JButton addStockBtn = new JButton("+ Add Stock");
        addStockBtn.addActionListener(e -> {
            if (presenter != null) {
                presenter.onAddStock(medNameField.getText(), stockQtyField.getText());
            }
        });

        controls.add(new JLabel("Rx ID:"));
        controls.add(prescriptionIdField);
        controls.add(dispenseBtn);
        controls.add(new JLabel("  Med:"));
        controls.add(medNameField);
        controls.add(new JLabel("Qty:"));
        controls.add(stockQtyField);
        controls.add(addStockBtn);

        wrapper.add(controls, BorderLayout.CENTER);
        wrapper.add(statusLabel, BorderLayout.SOUTH);
        return wrapper;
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
        medNameField.setText("");
        stockQtyField.setText("");
    }
}
