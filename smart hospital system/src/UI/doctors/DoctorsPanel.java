package com.careflow.ui.screen.doctors;

import com.careflow.domain.people.Doctor;
import com.careflow.domain.scheduling.Department;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DoctorsPanel extends JPanel implements DoctorsView {
    private final JTextField name = new JTextField(12);
    private final JTextField phone = new JTextField(10);
    private final JTextField specialty = new JTextField(10);
    private final JTextField departmentId = new JTextField(8);
    private final JTextField fee = new JTextField(6);
    private final JTextField deptName = new JTextField(10);
    private final JButton addDoctor = new JButton("Add Doctor");
    private final JButton addDept = new JButton("Add Department");
    private final DefaultTableModel doctorModel = new DefaultTableModel(new Object[]{"ID","Name","Specialty","Dept","Fee","Active"},0);
    private final DefaultTableModel deptModel = new DefaultTableModel(new Object[]{"ID","Name","Active"},0);
    private final JLabel status = new JLabel(" ");
    private DoctorsPresenter presenter;

    public DoctorsPanel() {
        setLayout(new BorderLayout(8,8));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Dr Name")); form.add(name);
        form.add(new JLabel("Phone")); form.add(phone);
        form.add(new JLabel("Specialty")); form.add(specialty);
        form.add(new JLabel("Dept ID")); form.add(departmentId);
        form.add(new JLabel("Fee")); form.add(fee);
        form.add(addDoctor);
        form.add(new JLabel("New Dept")); form.add(deptName);
        form.add(addDept);
        add(form, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(new JTable(doctorModel)), new JScrollPane(new JTable(deptModel)));
        split.setResizeWeight(0.6);
        add(split, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        addDoctor.addActionListener(e -> { if (presenter != null) presenter.onAddDoctor(); });
        addDept.addActionListener(e -> { if (presenter != null) presenter.onAddDepartment(); });
    }

    public void setPresenter(DoctorsPresenter presenter) { this.presenter = presenter; }
    @Override public String getDoctorName() { return name.getText().trim(); }
    @Override public String getPhone() { return phone.getText().trim(); }
    @Override public String getSpecialty() { return specialty.getText().trim(); }
    @Override public String getDepartmentId() { return departmentId.getText().trim(); }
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
        deptModel.setRowCount(0);
        for (Department d : departments) {
            deptModel.addRow(new Object[]{d.getId(), d.getName(), d.isActive()});
        }
    }
    @Override public void showMessage(String message) { status.setForeground(new Color(0,128,0)); status.setText(message); }
    @Override public void showError(String message) { status.setForeground(Color.RED); status.setText(message); }
}
