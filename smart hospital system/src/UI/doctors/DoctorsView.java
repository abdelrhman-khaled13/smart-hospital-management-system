package UI.screen.doctors;

import domain.people.Doctor;
import domain.scheduling.Department;
import java.util.List;

public interface DoctorsView {
    String getDoctorName();
    String getPhone();
    String getSpecialty();
    String getDepartmentId();
    String getFeeText();
    String getDepartmentName();
    void showDoctors(List doctors);
    void showDepartments(List departments);
    void showMessage(String message);
    void showError(String message);
}
