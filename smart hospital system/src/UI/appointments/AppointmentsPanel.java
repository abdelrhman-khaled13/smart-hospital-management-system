package UI.appointments;

import domain.scheduling.Appointment;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import UI.component.ReadOnlyTableModel;
import java.awt.*;
import java.util.List;

public class AppointmentsPanel extends JPanel implements AppointmentsView, UI.mainframe.Navigator.ScreenLifecycle {
    private final JTextField patientId = new JTextField(8);
    private final JTextField doctorId = new JTextField(8);
    private final JTextField date = new JTextField(10); // yyyy-MM-dd
    private final JTextField start = new JTextField(5); // HH:mm
    private final JTextField end = new JTextField(5);
    private final JButton checkIn = new JButton("Check In Selected");
    private final JButton book = new JButton("Book");
    private final JButton refresh = new JButton("Refresh");
    private final DefaultTableModel model = new ReadOnlyTableModel(new Object[]{"ID","Patient","Doctor","Date","Start","End","Status"});
    private final JTable table = new JTable(model);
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
        form.add(book); form.add(checkIn); form.add(refresh);
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        checkIn.addActionListener(e -> { if (presenter != null) presenter.onCheckIn(); });
        book.addActionListener(e -> { if (presenter != null) presenter.onBook(); });
        refresh.addActionListener(e -> { if (presenter != null) presenter.load(); });
    }

    @Override public void onShow() { if (presenter != null) presenter.load(); }

    @Override public void selectAppointment(String id) {
        for (int row = 0; row < model.getRowCount(); row++) {
            if (id.equals(String.valueOf(model.getValueAt(row, 0)))) {
                int viewRow = table.convertRowIndexToView(row);
                if (viewRow >= 0) table.setRowSelectionInterval(viewRow, viewRow);
                return;
            }
        }
    }

    public void setPresenter(AppointmentsPresenter presenter) { this.presenter = presenter; }
    @Override public String getSelectedAppointmentId() {
        int row = table.getSelectedRow();
        return row < 0 ? "" : String.valueOf(model.getValueAt(table.convertRowIndexToModel(row), 0));
    }
    @Override public String getPatientId() { return patientId.getText().trim(); }
    @Override public String getDoctorId() { return doctorId.getText().trim(); }
    @Override public String getDate() { return date.getText().trim(); }
    @Override public String getStart() { return start.getText().trim(); }
    @Override public String getEnd() { return end.getText().trim(); }

    @Override public void showAppointments(List<Appointment> appointments) {
        model.setRowCount(0);
        for (Appointment a : appointments) {
            model.addRow(new Object[]{a.getId(), a.getPatientId(), a.getDoctorId(),
                    a.getSlot().getDate(), a.getSlot().getStartTime(), a.getSlot().getEndTime(), a.getStatus()});
        }
    }
    @Override public void showMessage(String msg) { status.setForeground(new Color(0,128,0)); status.setText(msg); }
    @Override public void showError(String msg) { status.setForeground(Color.RED); status.setText(msg); }
}
