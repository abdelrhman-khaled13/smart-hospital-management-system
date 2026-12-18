package UI.consultation;

public interface ConsultationView {
    void setPatientSummary(String patientName, String details, String allergies, String history);
    void setStatusMessage(String message, boolean isError);
    void clearForm();
    void setCompleteEnabled(boolean enabled);
}