package UI.patients;

import domain.people.Patient;
import java.util.List;

public interface PatientsView {
    String getPatientName();
    String getPhone();
    String getAddress();
    String getDobText();
    String getEmergencyContact();
    default String getAllergies() { return ""; }
    default String promptAllergies(String existing) { return null; }
    String getSearchKeyword();
    default String getSelectedPatientId() { return ""; }
    default boolean isSelectedPatientActive() { return false; }
    void showPatients(List<Patient> patients);
    void showMessage(String message);
    void showError(String message);
    void clearForm();
}
