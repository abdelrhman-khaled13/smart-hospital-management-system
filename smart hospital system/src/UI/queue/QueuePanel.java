package UI.queue;

import domain.scheduling.QueueEntry;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import UI.component.ReadOnlyTableModel;
import java.awt.*;
import java.util.List;

public class QueuePanel extends JPanel implements QueueView, UI.mainframe.Navigator.ScreenLifecycle {
    private final JTextField appointmentId = new JTextField(8);
    private final JTextField doctorId = new JTextField(8);
    private final JButton checkIn = new JButton("Check In");
    private final JButton callNext = new JButton("Call Next");
    private final JButton startConsultation = new JButton("Start Consultation");
    private final JButton refresh = new JButton("Refresh");
    private final DefaultTableModel model = new ReadOnlyTableModel(new Object[]{"Token","Appointment","Patient","Doctor","Priority","Status"});
    private final JLabel status = new JLabel(" ");
    private final JTable table = new JTable(model);
    private QueuePresenter presenter;

    public QueuePanel() {
        setLayout(new BorderLayout(8,8));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Appointment ID")); form.add(appointmentId); form.add(checkIn);
        form.add(new JLabel("Doctor ID")); form.add(doctorId); form.add(callNext); form.add(startConsultation); form.add(refresh);
        add(form, BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || table.getSelectedRow() < 0) return;
            int row = table.convertRowIndexToModel(table.getSelectedRow());
            appointmentId.setText(String.valueOf(model.getValueAt(row, 1)));
            doctorId.setText(String.valueOf(model.getValueAt(row, 3)));
        });
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        checkIn.addActionListener(e -> { if (presenter != null) presenter.onCheckIn(); });
        callNext.addActionListener(e -> { if (presenter != null) presenter.onCallNext(); });
        startConsultation.addActionListener(e -> { if (presenter != null) presenter.onStartConsultation(); });
        refresh.addActionListener(e -> { if (presenter != null) presenter.load(); });
    }

    @Override public void onShow() { if (presenter != null) presenter.activate(); }
    @Override public void onHide() { if (presenter != null) presenter.dispose(); }

    public void setPresenter(QueuePresenter presenter) { this.presenter = presenter; }
    @Override public String getAppointmentId() { return appointmentId.getText().trim(); }
    @Override public String getDoctorId() { return doctorId.getText().trim(); }
    @Override public void selectAppointment(String id) {
        if (id == null) return;
        for (int row = 0; row < model.getRowCount(); row++) {
            if (id.equals(String.valueOf(model.getValueAt(row, 1)))) {
                int viewRow = table.convertRowIndexToView(row);
                if (viewRow >= 0) table.setRowSelectionInterval(viewRow, viewRow);
                return;
            }
        }
    }
    @Override public void showQueue(List<QueueEntry> entries) {
        model.setRowCount(0);
        for (QueueEntry q : entries) {
            model.addRow(new Object[]{q.getTokenNumber(), q.getAppointmentId(), q.getPatientId(), q.getDoctorId(), q.getPriority(), q.getStatus()});
        }
    }
    @Override public void showMessage(String msg) { status.setForeground(new Color(0,128,0)); status.setText(msg); }
    @Override public void showError(String msg) { status.setForeground(Color.RED); status.setText(msg); }
}
