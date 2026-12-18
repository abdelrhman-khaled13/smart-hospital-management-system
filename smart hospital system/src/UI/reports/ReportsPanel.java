package UI.reports;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class ReportsPanel extends JPanel implements ReportsView {
    private ReportsPresenter presenter;

    private final JLabel patientsValue = new JLabel("0");
    private final JLabel appointmentsValue = new JLabel("0");
    private final JLabel completedValue = new JLabel("0");
    private final JLabel revenueValue = new JLabel("EGP 0");

    private final JTextField filterField = new JTextField(16);
    private final JTextArea reportArea = new JTextArea(12, 40);
    private final JLabel statusLabel = new JLabel(" ");

    public ReportsPanel() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }

    public void setPresenter(ReportsPresenter presenter) {
        this.presenter = presenter;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Hospital Reports");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton generateBtn = new JButton("Generate Report");
        generateBtn.addActionListener(e -> {
            if (presenter != null) {
                presenter.onGenerateReport(filterField.getText().trim());
            }
        });
        controls.add(new JLabel("Date / Filter:"));
        controls.add(filterField);
        controls.add(generateBtn);

        header.add(title, BorderLayout.WEST);
        header.add(controls, BorderLayout.EAST);
        return header;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(12, 12));

        JPanel metrics = new JPanel(new GridLayout(1, 4, 12, 0));
        metrics.add(createMetricCard("Patients", patientsValue));
        metrics.add(createMetricCard("Appointments", appointmentsValue));
        metrics.add(createMetricCard("Completed Visits", completedValue));
        metrics.add(createMetricCard("Revenue", revenueValue));

        reportArea.setEditable(false);
        JPanel outputPanel = new JPanel(new BorderLayout());
        outputPanel.setBorder(BorderFactory.createTitledBorder("Summary Output"));
        outputPanel.add(new JScrollPane(reportArea), BorderLayout.CENTER);

        center.add(metrics, BorderLayout.NORTH);
        center.add(outputPanel, BorderLayout.CENTER);
        return center;
    }

    private JPanel createMetricCard(String label, JLabel valueLabel) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(""),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 16f));
        card.add(new JLabel(label));
        card.add(valueLabel);
        return card;
    }

    @Override
    public void setMetrics(
            String patientsCount,
            String appointmentsCount,
            String completedConsultations,
            String revenueTotal) {
        patientsValue.setText(patientsCount);
        appointmentsValue.setText(appointmentsCount);
        completedValue.setText(completedConsultations);
        revenueValue.setText(revenueTotal);
    }

    @Override
    public void setReportOutput(String reportText) {
        reportArea.setText(reportText == null ? "" : reportText);
    }

    @Override
    public void setStatusMessage(String message, boolean isError) {
        statusLabel.setText(message);
    }
}
