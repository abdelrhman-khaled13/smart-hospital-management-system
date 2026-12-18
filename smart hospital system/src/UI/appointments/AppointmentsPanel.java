package UI.screen.appointments;

import domain.scheduling.Appointment;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AppointmentsPanel extends JPanel implements AppointmentsView {
    private final JTextField patientId = new JTextField(8);
    private final JTextField doctorId = new JTextField(8);
    private final JTextField date = new JTextField(10); // yyyy-MM-dd
    private final JTextField start = new JTextField(5); // HH:mm
    private final JTextField end = new JTextField(5);
    private final JButton book = new JButton("Book");
    private final JButton refresh = new JButton("Refresh");
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"ID","Patient","Doctor","Date","Start","End","Status"},0);
    private final JLabel status = new JLabel(" ");
    private AppointmentsPresenter presenter;

    public AppointmentsPanel() {
        setLayout(new BorderLayout(8,8));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Patient ID")); form.add(patientId);
        form.add(new JLabel("Doctor ID")); form.add(doctorId);
        form.add(new JLabel("Date")); form.add(date);
        form.add(new JLabel("Start")); form.add(start);
        form.add(new JLabel("End")); form.add(end);
        form.add(book); form.add(refresh);
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        book.addActionListener(e -> { if (presenter != null) presenter.onBook(); });
        refresh.addActionListener(e -> { if (presenter != null) presenter.load(); });
    }

    public void setPresenter(AppointmentsPresenter presenter) { this.presenter = presenter; }
    @Override public String getPatientId() { return patientId.getText().trim(); }
    @Override public String getDoctorId() { return doctorId.getText().trim(); }
    @Override public String getDate() { return date.getText().trim(); }
    @Override public String getStart() { return start.getText().trim(); }
    @Override public String getEnd() { return end.getText().trim(); }

    @Override public void showAppointments(List appointments) {
        model.setRowCount(0);
        for (Object value : appointments) {
            Appointment a = (Appointment) value;
            model.addRow(new Object[]{a.getId(), a.getPatientId(), a.getDoctorId(),
                    a.getSlot().getDate(), a.getSlot().getStartTime(), a.getSlot().getEndTime(), a.getStatus()});
        }
    }
    @Override public void showMessage(String msg) { status.setForeground(new Color(0,128,0)); status.setText(msg); }
    @Override public void showError(String msg) { status.setForeground(Color.RED); status.setText(msg); }
}
