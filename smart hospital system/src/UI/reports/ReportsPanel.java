package UI.reports;

import UI.component.ReadOnlyTableModel;
import service.dto.Report;
import service.dto.ReportType;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.*;
import javax.swing.table.TableColumn;

public class ReportsPanel extends JPanel implements ReportsView, UI.mainframe.Navigator.ScreenLifecycle {
    private record Choice(ReportType type, String label) {
        @Override public String toString() { return label; }
    }
    private final Choice[] choices = {
        new Choice(ReportType.FINANCIAL_SUMMARY, "Financial summary"),
        new Choice(ReportType.UNPAID_BALANCES, "Unpaid balances"),
        new Choice(ReportType.APPOINTMENTS_BY_DOCTOR, "Appointments by doctor"),
        new Choice(ReportType.APPOINTMENTS_BY_DEPARTMENT, "Appointments by department"),
        new Choice(ReportType.CANCELLATIONS_AND_NO_SHOWS, "Cancellations and no-shows"),
        new Choice(ReportType.LOW_STOCK, "Low stock"),
        new Choice(ReportType.DISPENSING_SUMMARY, "Dispensing summary")
    };
    private ReportsPresenter presenter;
    private final JComboBox<Choice> type = new JComboBox<>(choices);
    private final JTextField from = new JTextField(10), to = new JTextField(10);
    private final JLabel patients = new JLabel("—"), appointments = new JLabel("—"),
            completed = new JLabel("—"), revenue = new JLabel("—");
    private final JLabel title = new JLabel("Choose a report");
    private final JLabel period = new JLabel(" ");
    private final JLabel status = new JLabel(" ");
    private final JPanel totals = new JPanel(new GridLayout(0, 4, 8, 8));
    private final JTable table = new JTable(new ReadOnlyTableModel(new Object[0]));

    public ReportsPanel() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel("Hospital Reports");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 20f));
        top.add(heading);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Report")); controls.add(type);
        controls.add(new JLabel("From (yyyy-MM-dd)")); controls.add(from);
        controls.add(new JLabel("To (yyyy-MM-dd)")); controls.add(to);
        JButton generate = new JButton("Generate");
        generate.addActionListener(e -> generate());
        controls.add(generate);
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> generate());
        controls.add(refresh);
        top.add(controls);
        type.addActionListener(e -> {
            boolean dated = selectedType() != ReportType.LOW_STOCK;
            from.setEnabled(dated); to.setEnabled(dated);
        });
        add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        JPanel metrics = new JPanel(new GridLayout(1, 4, 8, 8));
        metrics.add(card("All patients", patients)); metrics.add(card("Today's appointments", appointments));
        metrics.add(card("Today's completed visits", completed)); metrics.add(card("Today's receipts", revenue));
        center.add(metrics, BorderLayout.NORTH);
        JPanel output = new JPanel(new BorderLayout(8, 8));
        JPanel headingPanel = new JPanel(new GridLayout(2, 1));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 17f));
        headingPanel.add(title); headingPanel.add(period);
        output.add(headingPanel, BorderLayout.NORTH);
        table.setAutoCreateRowSorter(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setFillsViewportHeight(true);
        output.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout(8, 8));
        footer.setBorder(BorderFactory.createTitledBorder("Totals"));
        footer.add(totals, BorderLayout.CENTER);
        output.add(footer, BorderLayout.SOUTH);
        center.add(output, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
    }

    public void setPresenter(ReportsPresenter presenter) { this.presenter = presenter; }
    @Override public void onShow() { if (presenter != null) generate(); }

    private ReportType selectedType() { return ((Choice) type.getSelectedItem()).type(); }
    private void generate() {
        if (presenter != null) presenter.onGenerateReport(selectedType(),
                from.isEnabled() ? from.getText() : "", to.isEnabled() ? to.getText() : "");
    }

    private JPanel card(String label, JLabel value) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 4));
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEtchedBorder(),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        value.setFont(value.getFont().deriveFont(Font.BOLD, 16f));
        card.add(new JLabel(label)); card.add(value);
        return card;
    }

    @Override public void setMetrics(String p, String a, String c, String r) {
        patients.setText(p); appointments.setText(a); completed.setText(c); revenue.setText(r);
    }

    @Override public void showReport(Report report) {
        title.setText(report.title());
        String range = "Low Stock".equals(report.title()) ? "Current inventory"
                : report.from() == null && report.to() == null ? "All dates"
                : (report.from() == null ? "Beginning" : report.from()) + " to "
                + (report.to() == null ? "No end date" : report.to());
        period.setText(range + "  •  " + report.rows().length + " row(s)");
        String[] columns = report.columns();
        ReadOnlyTableModel model = new ReadOnlyTableModel(columns);
        for (String[] row : report.rows()) {
            Object[] formatted = row.clone();
            for (int i = 0; i < formatted.length && i < columns.length; i++) {
                if ("Status".equalsIgnoreCase(columns[i]) && formatted[i] != null)
                    formatted[i] = formatted[i].toString().replace('_', ' ');
            }
            model.addRow(formatted);
        }
        table.setModel(model);
        for (int i = 0; i < columns.length; i++) {
            TableColumn column = table.getColumnModel().getColumn(i);
            int width = Math.max(110, columns[i].length() * 9 + 24);
            for (int row = 0; row < model.getRowCount(); row++)
                width = Math.max(width, Math.min(300, String.valueOf(model.getValueAt(row, i)).length() * 8 + 20));
            column.setPreferredWidth(width);
        }
        totals.removeAll();
        for (String[] pair : report.totals()) {
            JPanel card = new JPanel(new GridLayout(2, 1));
            card.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            card.add(new JLabel(pair[0]));
            JLabel value = new JLabel(pair[1]);
            value.setFont(value.getFont().deriveFont(Font.BOLD, 15f));
            card.add(value); totals.add(card);
        }
        totals.revalidate(); totals.repaint();
    }

    @Override public void setStatusMessage(String message, boolean error) {
        status.setForeground(error ? java.awt.Color.RED : UIManager.getColor("Label.foreground"));
        status.setText(message);
    }
}
