package UI.screen.doctors;

import common.Money;
import common.Result;
import domain.people.Doctor;
import domain.scheduling.Department;
import service.DoctorService;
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
            doctor.setConsultationFee(Money.parse(feeText));
            doctor.setActive(true);

            Result result = service.addDoctor(doctor);
            if (result.isSuccess()) {
                docCounter = docCounter + 1;
                view.showMessage("Doctor added.");
                refresh();
            } else {
                view.showError(result.getMessage());
            }
        } catch (Exception ex) {
            view.showError(ex.getMessage() == null ? "Invalid doctor data. Please check the fields." : ex.getMessage());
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

            Result result = service.addDepartment(dep);
            if (result.isSuccess()) {
                depCounter = depCounter + 1;
                view.showMessage("Department added.");
                refresh();
            } else {
                view.showError(result.getMessage());
            }
        } catch (Exception ex) {
            view.showError(ex.getMessage() == null ? "Invalid department data." : ex.getMessage());
        }
    }

    public void refresh() {
        Result doctorsResult = service.getAllDoctors();
        if (doctorsResult.isSuccess()) {
            view.showDoctors((List) doctorsResult.getData());
        }

        Result depResult = service.getAllDepartments();
        if (depResult.isSuccess()) {
            view.showDepartments((List) depResult.getData());
        }
    }
}

