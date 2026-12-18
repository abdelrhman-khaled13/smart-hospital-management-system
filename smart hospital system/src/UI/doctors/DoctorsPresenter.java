package UI.doctors;

import common.Result;
import common.Money;
import common.TypedLists;
import common.StorageException;
import domain.people.Doctor;
import domain.scheduling.Department;
import service.DoctorService;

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
                docCounter++;
                view.showMessage("Doctor added.");
                refresh();
            } else {
                view.showError(result.getMessage());
            }
        } catch (StorageException ex) {
            view.showError(message(ex, "Could not add the doctor."));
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
                depCounter++;
                view.showMessage("Department added.");
                refresh();
            } else {
                view.showError(result.getMessage());
            }
        } catch (StorageException ex) {
            view.showError(message(ex, "Could not add the department."));
        } catch (Exception ex) {
            view.showError(ex.getMessage() == null ? "Invalid department data." : ex.getMessage());
        }
    }

    public void refresh() {
        Result doctors = service.getAllDoctors();
        if (doctors.isSuccess()) {
            view.showDoctors(TypedLists.copyOf(doctors.getData(), Doctor.class));
        } else {
            view.showError(doctors.getMessage());
        }
        Result departments = service.getAllDepartments();
        if (departments.isSuccess()) {
            view.showDepartments(TypedLists.copyOf(departments.getData(), Department.class));
        } else {
            view.showError(departments.getMessage());
        }
    }

    private static String message(Exception exception, String fallback) {
        return exception.getMessage() == null ? fallback : exception.getMessage();
    }
}

