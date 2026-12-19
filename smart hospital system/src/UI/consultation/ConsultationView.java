package UI.consultation;

public interface ConsultationView {
    void setPatientSummary(String patientName, String details, String allergies, String history);
    void setStatusMessage(String message, boolean isError);
    void clearForm();
    default void showPrescriptionReceipt(String id, String consultationId, domain.pharmacy.Prescription.Item[] items) {}
    void setCompleteEnabled(boolean enabled);
}