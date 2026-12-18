package UI.consultation;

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

        String appointmentId = currentAppointmentId;
        Consultation consultation = new Consultation(
                appointmentId,
                bloodPressure,
                heartRate,
                temperature,
                oxygen,
                diagnosis,
                notes);
        Prescription prescription = (prescriptionText == null || prescriptionText.isBlank())
                ? null
                : new Prescription(appointmentId, prescriptionText);

        try {
            common.Result result = consultationService.completeVisit(
                    appointmentId, consultation, prescription);
            if (result.isSuccess()) {
                view.setStatusMessage("Visit completed successfully.", false);
                view.clearForm();
                view.setCompleteEnabled(false);
                currentAppointmentId = null;
            } else {
                view.setStatusMessage(result.getMessage(), true);
            }
        } catch (RuntimeException exception) {
            view.setStatusMessage(exception.getMessage() == null
                    ? "Could not complete this visit." : exception.getMessage(), true);
        }
    }
}
