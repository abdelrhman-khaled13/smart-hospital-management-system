package UI.doctors;

import domain.people.Doctor;
import domain.scheduling.Department;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import UI.component.ReadOnlyTableModel;
import java.awt.*;
import java.util.List;

public class DoctorsPanel extends JPanel implements DoctorsView {
    private final JTextField name = new JTextField(12);
    private final JTextField phone = new JTextField(10);
    private final JTextField specialty = new JTextField(10);
    private record DepartmentOption(String id, String name) {
        @Override public String toString() { return id.isEmpty() ? "(None)" : name + " (" + id + ")"; }
    }
    private final JComboBox<DepartmentOption> departmentBox = new JComboBox<>();
    private final JButton refresh = new JButton("Refresh");
    private final JTextField fee = new JTextField(6);
    private final JTextField deptName = new JTextField(10);
    private final JButton addDoctor = new JButton("Add Doctor");
    private final JButton addDept = new JButton("Add Department");
    private final DefaultTableModel doctorModel = new ReadOnlyTableModel(new Object[]{"ID","Name","Specialty","Dept","Fee","Active"});
    private final DefaultTableModel deptModel = new ReadOnlyTableModel(new Object[]{"ID","Name","Description","Active"});
    private final JLabel status = new JLabel(" ");
    private DoctorsPresenter presenter;

    public DoctorsPanel() {
        setLayout(new BorderLayout(8,8));
        JPanel doctorRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        doctorRow.setBorder(BorderFactory.createTitledBorder("Add Doctor"));
        doctorRow.add(new JLabel("Dr Name")); doctorRow.add(name);
        doctorRow.add(new JLabel("Phone")); doctorRow.add(phone);
        doctorRow.add(new JLabel("Specialty")); doctorRow.add(specialty);
        doctorRow.add(new JLabel("Department")); doctorRow.add(departmentBox);
        doctorRow.add(new JLabel("Fee")); doctorRow.add(fee); doctorRow.add(addDoctor);
        JPanel deptRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        deptRow.setBorder(BorderFactory.createTitledBorder("Add Department"));
        deptRow.add(new JLabel("Name")); deptRow.add(deptName); deptRow.add(addDept); deptRow.add(refresh);
        JPanel forms = new JPanel();
        forms.setLayout(new BoxLayout(forms, BoxLayout.Y_AXIS));
        forms.add(doctorRow); forms.add(deptRow);
        add(forms, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(new JTable(doctorModel)), new JScrollPane(new JTable(deptModel)));
        split.setResizeWeight(0.6);
        add(split, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        addDoctor.addActionListener(e -> { if (presenter != null) presenter.onAddDoctor(); });
        refresh.addActionListener(e -> { if (presenter != null) presenter.refresh(); });
        addDept.addActionListener(e -> { if (presenter != null) presenter.onAddDepartment(); });
    }

    public void setPresenter(DoctorsPresenter presenter) { this.presenter = presenter; }
    @Override public String getDoctorName() { return name.getText().trim(); }
    @Override public String getPhone() { return phone.getText().trim(); }
    @Override public String getSpecialty() { return specialty.getText().trim(); }
    @Override public String getDepartmentId() { DepartmentOption option = (DepartmentOption) departmentBox.getSelectedItem(); return option == null ? "" : option.id(); }
    @Override public String getFeeText() { return fee.getText().trim(); }
    @Override public String getDepartmentName() { return deptName.getText().trim(); }

    @Override
    public void showDoctors(List<Doctor> doctors) {
        doctorModel.setRowCount(0);
        for (Doctor d : doctors) {
            doctorModel.addRow(new Object[]{d.getId(), d.getName(), d.getSpecialty(), d.getDepartmentId(), d.getConsultationFee(), d.isActive()});
        }
    }
    @Override
    public void showDepartments(List<Department> departments) {
        String previous = getDepartmentId();
        departmentBox.removeAllItems();
        departmentBox.addItem(new DepartmentOption("", ""));
        deptModel.setRowCount(0);
        for (Department d : departments) {
            deptModel.addRow(new Object[]{d.getId(), d.getName(), d.getDescription(), d.isActive()});
            if (d.isActive()) {
                DepartmentOption option = new DepartmentOption(d.getId(), d.getName());
                departmentBox.addItem(option);
                if (d.getId().equals(previous)) departmentBox.setSelectedItem(option);
            }
        }
    }
    @Override public void showMessage(String message) { status.setForeground(new Color(0,128,0)); status.setText(message); }
    @Override public void showError(String message) { status.setForeground(Color.RED); status.setText(message); }
}
