package com.careflow.ui.screen.doctors;

import com.careflow.common.Money;
import com.careflow.common.Result;
import com.careflow.domain.people.Doctor;
import com.careflow.domain.scheduling.Department;
import com.careflow.service.DoctorService;
import java.util.List;

public class DoctorsPresenter {
    private final DoctorsView view;
    private final DoctorService service;
    private int docCounter = 1;
    private int depCounter = 1;

    public DoctorsPresenter(DoctorsView view, DoctorService service) {
        this.view = view;
        this.service = service;
    }

    public void onAddDoctor() {
        try {
            String name = view.getDoctorName();
            String phone = view.getPhone();
            String specialty = view.getSpecialty();
            String departmentId = view.getDepartmentId();
            String feeText = view.getFeeText();

            double feeValue = Double.parseDouble(feeText);

            Doctor doctor = new Doctor();
            doctor.setId("D" + docCounter);
            doctor.setName(name);
            doctor.setPhone(phone);
            doctor.setSpecialty(specialty);
            doctor.setDepartmentId(departmentId);
            doctor.setConsultationFee(new Money(feeValue));
            doctor.setActive(true);

            Result<Doctor> result = service.addDoctor(doctor);
            if (result.isSuccess()) {
                docCounter = docCounter + 1;
                view.showMessage("Doctor added.");
                refresh();
            } else {
                view.showError(result.getMessage());
            }
        } catch (Exception ex) {
            view.showError("Invalid doctor data. Please check the fields.");
        }
    }

    public void onAddDepartment() {
        try {
            String name = view.getDepartmentName();
            Department dep = new Department();
            dep.setId("DEP" + depCounter);
            dep.setName(name);
            dep.setDescription("");
            dep.setActive(true);

            Result<Department> result = service.addDepartment(dep);
            if (result.isSuccess()) {
                depCounter = depCounter + 1;
                view.showMessage("Department added.");
                refresh();
            } else {
                view.showError(result.getMessage());
            }
        } catch (Exception ex) {
            view.showError("Invalid department data.");
        }
    }

    public void refresh() {
        Result<List<Doctor>> doctorsResult = service.getAllDoctors();
        if (doctorsResult.isSuccess()) {
            view.showDoctors(doctorsResult.getData());
        }

        Result<List<Department>> depResult = service.getAllDepartments();
        if (depResult.isSuccess()) {
            view.showDepartments(depResult.getData());
        }
    }
}

