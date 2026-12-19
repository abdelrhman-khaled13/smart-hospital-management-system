package UI.pharmacy;

public interface PharmacyView {
    void setPendingPrescriptions(java.util.List<service.dto.PrescriptionSummary> prescriptions);
    void clearPrescription();
    void showPrescription(service.dto.PrescriptionDetails details);
    void setInventoryRows(Object[][] rows);
    void setStatusMessage(String message, boolean isError);
    void clearSelection();
}