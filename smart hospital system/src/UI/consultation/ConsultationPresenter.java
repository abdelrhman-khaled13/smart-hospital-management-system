package UI.consultation;

import domain.clinical.Consultation;
import domain.pharmacy.Prescription;
import UI.component.MedicationOption;
import common.Result;
import common.TypedLists;
import service.dto.ConsultationRecord;
import service.dto.VisitSummary;
import java.util.List;
import java.util.function.Supplier;
import security.SecuredConsultationService;

public class ConsultationPresenter {
    private final ConsultationView view;
    private final SecuredConsultationService consultationService;
    private String currentAppointmentId;
    private final Supplier<Result> medicationCatalog;

    public ConsultationPresenter(
            ConsultationView view,
            SecuredConsultationService consultationService) {
        this(view, consultationService, null);
    }

    public ConsultationPresenter(ConsultationView view, SecuredConsultationService consultationService,
                                 Supplier<Result> medicationCatalog) {
        this.view = view;
        this.consultationService = consultationService;
        this.medicationCatalog = medicationCatalog;
    }

    public void loadPatientVisit(String appointmentId, String patientId, String patientName,
                                 String details, String allergies) {
        String history = "Patient history unavailable.";
        if (patientId != null && !patientId.isBlank()) {
            try {
                Result result = consultationService.historyFor(patientId);
                if (result.isSuccess()) {
                    List<ConsultationRecord> records = TypedLists.copyOf(result.getData(), ConsultationRecord.class);
                    history = PatientHistoryFormatter.format(records, appointmentId);
                }
            } catch (RuntimeException unavailable) {
                // Keep the unavailable message visible if history cannot be loaded.
            }
        }
        loadVisit(appointmentId, patientName, details, allergies, history);
    }

    public void loadVisit(
            String appointmentId,
            String patientName,
            String details,
            String allergies,
            String history) {
        if (!java.util.Objects.equals(currentAppointmentId, appointmentId)) view.clearForm();
        this.currentAppointmentId = appointmentId;
        view.setPatientSummary(patientName, details, allergies, history);
        view.setCompleteEnabled(appointmentId != null && !appointmentId.isBlank());
    }

    public List<MedicationOption> medications() {
        if (medicationCatalog == null) return List.of();
        try {
            Result result = medicationCatalog.get();
            if (result.isSuccess()) return MedicationOption.fromResult(result.getData());
        } catch (RuntimeException ignored) { }
        view.setStatusMessage("Catalog unavailable. Enter the exact medication name or ID.", true);
        return List.of();
    }

    public void onCompleteVisit(
            String bloodPressure,
            String heartRate,
            String temperature,
            String oxygen,
            String diagnosis,
            String notes,
            Prescription.Item[] prescriptionItems) {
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
        Prescription prescription = prescriptionItems == null || prescriptionItems.length == 0
                ? null : new Prescription(appointmentId, prescriptionItems);

        try {
            common.Result result = consultationService.completeVisit(
                    appointmentId, consultation, prescription);
            if (result.isSuccess()) {
                String message = "Visit completed successfully.";
                if (result.getData() instanceof VisitSummary visit && visit.prescriptionId() != null)
                    message += " Prescription ID: " + visit.prescriptionId();
                view.setStatusMessage(message, false);
                view.clearForm();
                view.setCompleteEnabled(false);
                currentAppointmentId = null;
                if (result.getData() instanceof VisitSummary visit && visit.prescriptionId() != null)
                    view.showPrescriptionReceipt(visit.prescriptionId(), visit.consultationId(), prescriptionItems);
            } else {
                view.setStatusMessage(result.getMessage(), true);
            }
        } catch (RuntimeException exception) {
            view.setStatusMessage(exception.getMessage() == null
                    ? "Could not complete this visit." : exception.getMessage(), true);
        }
    }
}
