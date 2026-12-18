package UI.screen.queue;

import domain.scheduling.QueueEntry;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class QueuePanel extends JPanel implements QueueView {
    private final JTextField appointmentId = new JTextField(8);
    private final JTextField doctorId = new JTextField(8);
    private final JButton checkIn = new JButton("Check In");
    private final JButton callNext = new JButton("Call Next");
    private final JButton startConsultation = new JButton("Start Consultation");
    private final JButton refresh = new JButton("Refresh");
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"Token","Appointment","Patient","Doctor","Priority","Status"},0);
    private final JLabel status = new JLabel(" ");
    private QueuePresenter presenter;

    public QueuePanel() {
        setLayout(new BorderLayout(8,8));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Appointment ID")); form.add(appointmentId); form.add(checkIn);
        form.add(new JLabel("Doctor ID")); form.add(doctorId); form.add(callNext); form.add(startConsultation); form.add(refresh);
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        checkIn.addActionListener(e -> { if (presenter != null) presenter.onCheckIn(); });
        callNext.addActionListener(e -> { if (presenter != null) presenter.onCallNext(); });
        startConsultation.addActionListener(e -> { if (presenter != null) presenter.onStartConsultation(); });
        refresh.addActionListener(e -> { if (presenter != null) presenter.load(); });
    }

    public void setPresenter(QueuePresenter presenter) { this.presenter = presenter; }
    @Override public String getAppointmentId() { return appointmentId.getText().trim(); }
    @Override public String getDoctorId() { return doctorId.getText().trim(); }
    @Override public void showQueue(List entries) {
        model.setRowCount(0);
        for (Object value : entries) {
            QueueEntry q = (QueueEntry) value;
            model.addRow(new Object[]{q.getTokenNumber(), q.getAppointmentId(), q.getPatientId(), q.getDoctorId(), q.getPriority(), q.getStatus()});
        }
    }
    @Override public void showMessage(String msg) { status.setForeground(new Color(0,128,0)); status.setText(msg); }
    @Override public void showError(String msg) { status.setForeground(Color.RED); status.setText(msg); }
}
