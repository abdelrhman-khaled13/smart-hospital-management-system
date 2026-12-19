package UI.dashboard;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class DashboardPanel extends JPanel implements DashboardView, UI.mainframe.Navigator.ScreenLifecycle {
    private final JLabel users = new JLabel("Users: 0");
    private final JLabel patients = new JLabel("Patients: 0");
    private final JLabel appointments = new JLabel("Today's Appointments: 0");
    private final JLabel waiting = new JLabel("Waiting Queue: 0");
    private final JLabel completed = new JLabel("Completed: 0");
    private final JButton refresh = new JButton("Refresh");
    private DashboardPresenter presenter;

    public DashboardPanel() {
        setLayout(new BorderLayout(10,10));
        JPanel cards = new JPanel(new GridLayout(0,3,10,10));
        cards.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        for (JLabel lbl : new JLabel[]{patients, appointments, waiting, completed, users}) {
            lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200,200,200)),
                    BorderFactory.createEmptyBorder(20,20,20,20)));
            lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 16f));
            cards.add(lbl);
        }
        add(cards, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(refresh);
        add(bottom, BorderLayout.SOUTH);
        refresh.addActionListener(e -> { if (presenter != null) presenter.load(); });
    }

    public void setPresenter(DashboardPresenter presenter) { this.presenter = presenter; }

    @Override public void onShow() { if (presenter != null) presenter.activate(); }
    @Override public void onHide() { if (presenter != null) presenter.dispose(); }

    @Override
    public void showCounters(Map<String, Integer> counters) {
        users.setText("Users: " + counters.getOrDefault("users", 0));
        patients.setText("Patients: " + counters.getOrDefault("patients", 0));
        appointments.setText("Today's Appointments: " + counters.getOrDefault("appointmentsToday", 0));
        waiting.setText("Waiting Queue: " + counters.getOrDefault("waiting", 0));
        completed.setText("Completed: " + counters.getOrDefault("completed", 0));
    }

    @Override
    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
