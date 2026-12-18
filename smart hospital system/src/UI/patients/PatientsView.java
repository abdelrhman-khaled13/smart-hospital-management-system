package UI.screen.patients;

import domain.people.Patient;
import java.util.List;

public interface PatientsView {
    String getPatientName();
    String getPhone();
    String getAddress();
    String getDobText();
    String getEmergencyContact();
    String getSearchKeyword();
    void showPatients(List<Patient> patients);
    void showMessage(String message);
    void showError(String message);
    void clearForm();
}
