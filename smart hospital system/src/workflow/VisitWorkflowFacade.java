package workflow;

import common.ErrorCode;
import common.Result;
import common.StorageException;
import data.UnitOfWork;
import events.EventBus;
import service.AppointmentService;
import service.ConsultationService;
import service.PharmacyService;
import service.QueueService;
import domain.clinical.Consultation;
import domain.scheduling.Appointment;
import domain.pharmacy.Prescription;
import service.dto.ConsultationDraft;
import service.dto.PrescriptionDraft;
import service.dto.PrescriptionLine;
import service.dto.VitalsInput;
import service.dto.ConsultationRecord;
import service.dto.PrescriptionReceipt;
import service.dto.VisitSummary;
import events.types.VisitCompleted;

public class VisitWorkflowFacade {
    private static final class WorkflowAbortException extends RuntimeException {
        private final Result failure;

        WorkflowAbortException(Result failure) {
            super(failure.getMessage());
            this.failure = failure;
        }
    }

    private static final class WorkflowStorageException extends RuntimeException {
        WorkflowStorageException(StorageException cause) { super(cause); }
    }

    private final UnitOfWork unitOfWork;
    private final ConsultationService consultationService;
    private final PharmacyService pharmacyService;
    private final AppointmentService appointmentService;
    private final QueueService queueService;
    private final EventBus eventBus;

    public VisitWorkflowFacade(
            UnitOfWork unitOfWork,
            ConsultationService consultationService,
            PharmacyService pharmacyService,
            AppointmentService appointmentService,
            QueueService queueService,
            EventBus eventBus) {
        this.unitOfWork = unitOfWork;
        this.consultationService = consultationService;
        this.pharmacyService = pharmacyService;
        this.appointmentService = appointmentService;
        this.queueService = queueService;
        this.eventBus = eventBus;
    }

    public Result completeVisit(
            String appointmentId,
            Consultation consultation,
            Prescription prescription) {
        Result[] outcome = new Result[]{Result.ok()};
        eventBus.beginBatch();
        try {
            unitOfWork.execute(() -> {
                try {
                    Result appointmentResult = appointmentService.getById(appointmentId);
                    if (appointmentResult.isFailure()) throw new WorkflowAbortException(appointmentResult);
                    Result savedConsult = consultationService.save(toDraft(consultation));
                    if (savedConsult.isFailure()) throw new WorkflowAbortException(savedConsult);
                    String consultationId = savedConsult.getValue() instanceof ConsultationRecord
                            ? ((ConsultationRecord) savedConsult.getValue()).id() : appointmentId;
                    String prescriptionId = null;
                    if (prescription != null) {
                        Result savedRx = pharmacyService.createPrescription(toDraft(prescription, consultationId));
                        if (savedRx.isFailure()) throw new WorkflowAbortException(savedRx);
                        if (savedRx.getValue() instanceof PrescriptionReceipt)
                            prescriptionId = ((PrescriptionReceipt) savedRx.getValue()).id();
                    }
                    Result completed = appointmentService.complete(appointmentId);
                    if (completed.isFailure()) throw new WorkflowAbortException(completed);
                    Result closed = queueService.closeToken(appointmentId);
                    if (closed.isFailure()) throw new WorkflowAbortException(closed);
                    outcome[0] = Result.ok(new VisitSummary(appointmentId, consultationId, prescriptionId));
                } catch (StorageException e) {
                    throw new WorkflowStorageException(e);
                }
            });
            Result appointmentResult = appointmentService.getById(appointmentId);
            String patientId = appointmentResult.isSuccess()
                    ? ((Appointment) appointmentResult.getValue()).getPatientId() : null;
            VisitSummary visit = (VisitSummary) outcome[0].getValue();
            eventBus.publish(new VisitCompleted(appointmentId, patientId, visit.consultationId()));
            eventBus.commitBatch();
            return outcome[0];
        } catch (WorkflowAbortException e) {
            eventBus.discardBatch();
            return e.failure;
        } catch (WorkflowStorageException e) {
            eventBus.discardBatch();
            return Result.fail(ErrorCode.STORAGE_ERROR, e.getCause().getMessage());
        } catch (StorageException e) {
            eventBus.discardBatch();
            return Result.fail(ErrorCode.STORAGE_ERROR, e.getMessage());
        } catch (IllegalArgumentException e) {
            eventBus.discardBatch();
            return Result.fail(ErrorCode.VALIDATION_FAILED, e.getMessage());
        }
    }

    private static ConsultationDraft toDraft(Consultation consultation) {
        if (consultation == null) return null;
        int systolic = 0;
        int diastolic = 0;
        String[] bloodPressure = consultation.getBloodPressure() == null
                ? new String[0] : consultation.getBloodPressure().split("/");
        if (consultation.getBloodPressure() != null && !consultation.getBloodPressure().isBlank()) {
            if (bloodPressure.length != 2) throw new IllegalArgumentException("Blood pressure must use the format systolic/diastolic.");
            systolic = parseInteger(bloodPressure[0]);
            diastolic = parseInteger(bloodPressure[1]);
        }
        int heartRate = parseInteger(consultation.getHeartRate());
        int oxygen = parseInteger(consultation.getOxygen());
        double temperature = parseDouble(consultation.getTemperature());
        VitalsInput vitals = new VitalsInput(systolic, diastolic, heartRate, temperature, oxygen);
        return new ConsultationDraft(consultation.getAppointmentId(), null, vitals, consultation.getDiagnosis(), consultation.getNotes());
    }

    private static PrescriptionDraft toDraft(Prescription prescription, String consultationId) {
        Prescription.Item[] items = prescription.getItems();
        if (items.length == 0) {
            return new PrescriptionDraft(consultationId, new PrescriptionLine[]{
                    new PrescriptionLine("FREE_TEXT", "As written", "As directed", 1, 1, prescription.getPrescriptionText())
            });
        }
        PrescriptionLine[] lines = new PrescriptionLine[items.length];
        for (int i = 0; i < items.length; i++) {
            Prescription.Item item = items[i];
            lines[i] = new PrescriptionLine(item.medicationId(), item.dosage(), item.frequency(),
                    item.durationDays(), item.quantity(), item.instructions());
        }
        return new PrescriptionDraft(consultationId, lines);
    }

    private static int parseInteger(String value) {
        try { return value == null || value.isBlank() ? 0 : Integer.parseInt(value.trim()); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Vital signs must contain valid numbers.", ex); }
    }

    private static double parseDouble(String value) {
        try { return value == null || value.isBlank() ? 0 : Double.parseDouble(value.trim()); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Vital signs must contain valid numbers.", ex); }
    }
}
