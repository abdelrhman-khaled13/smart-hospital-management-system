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
import domain.pharmacy.Prescription;

public class VisitWorkflowFacade {
    private static final class WorkflowAbortException extends RuntimeException {
        private final Result failure;

        WorkflowAbortException(Result failure) {
            super(failure.getMessage());
            this.failure = failure;
        }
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
        try {
            Result result = unitOfWork.execute(() -> {
                Result savedConsult = consultationService.save(consultation);
                if (savedConsult.isFailure()) {
                    throw new WorkflowAbortException(savedConsult);
                }

                if (prescription != null) {
                    Result savedRx = pharmacyService.createPrescription(prescription);
                    if (savedRx.isFailure()) {
                        throw new WorkflowAbortException(savedRx);
                    }
                }

                Result completed = appointmentService.complete(appointmentId);
                if (completed.isFailure()) {
                    throw new WorkflowAbortException(completed);
                }

                Result closed = queueService.closeToken(appointmentId);
                if (closed.isFailure()) {
                    throw new WorkflowAbortException(closed);
                }

                return Result.ok(savedConsult.getValue());
            });

            eventBus.publishVisitCompleted(appointmentId);
            if (prescription != null) {
                eventBus.publishPrescriptionCreated(appointmentId);
            }
            return result;
        } catch (WorkflowAbortException e) {
            return e.failure;
        } catch (StorageException e) {
            return Result.fail(ErrorCode.STORAGE_ERROR, e.getMessage());
        }
    }
}
