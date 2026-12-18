package UI.consultation;

import common.Result;
import domain.clinical.Consultation;
import domain.pharmacy.Prescription;
import security.SecuredConsultationService;

public class ConsultationPresenter {
    private final ConsultationView view;
    private final SecuredConsultationService consultationService;
    private String currentAppointmentId;

    public ConsultationPresenter(
            ConsultationView view,
            SecuredConsultationService consultationService) {
        this.view = view;
        this.consultationService = consultationService;
    }

    public void loadVisit(
            String appointmentId,
            String patientName,
            String details,
            String allergies,
            String history) {
        this.currentAppointmentId = appointmentId;
        view.setPatientSummary(patientName, details, allergies, history);
        view.setCompleteEnabled(appointmentId != null && !appointmentId.isBlank());
    }

    public void onCompleteVisit(
            String bloodPressure,
            String heartRate,
            String temperature,
            String oxygen,
            String diagnosis,
            String notes,
            String prescriptionText) {
        if (currentAppointmentId == null || currentAppointmentId.isBlank()) {
            view.setStatusMessage("No active appointment selected.", true);
            return;
        }
        if (diagnosis == null || diagnosis.isBlank()) {
            view.setStatusMessage("Diagnosis is required before completing the visit.", true);
            return;
        }

        Consultation consultation = new Consultation(
                currentAppointmentId,
                bloodPressure,
                heartRate,
                temperature,
                oxygen,
                diagnosis,
                notes);
        Prescription prescription = (prescriptionText == null || prescriptionText.isBlank())
                ? null
                : new Prescription(currentAppointmentId, prescriptionText);

        try {
            Result result = consultationService.completeVisit(currentAppointmentId, consultation, prescription);
            if (result.isSuccess()) {
                view.setStatusMessage("Visit completed successfully.", false);
                view.clearForm();
                view.setCompleteEnabled(false);
                currentAppointmentId = null;
            } else {
                view.setStatusMessage(result.getMessage(), true);
            }
        } catch (RuntimeException ex) {
            view.setStatusMessage(ex.getMessage() == null ? "Could not complete this visit." : ex.getMessage(), true);
        }
    }
}
