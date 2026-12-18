package security;

import common.Result;
import common.StorageException;
import service.ConsultationService;
import service.dto.ConsultationDraft;
import service.dto.TestRequestDraft;
import workflow.VisitWorkflowFacade;

public final class SecuredConsultationService implements ConsultationService {
    private final ConsultationService target;
    private final VisitWorkflowFacade workflowFacade;
    private final AuthorizationGuard guard;

    public SecuredConsultationService(ConsultationService target, VisitWorkflowFacade workflowFacade, AuthorizationGuard guard) {
        if (target == null || guard == null) throw new IllegalArgumentException("Target and guard are required");
        this.target = target;
        this.workflowFacade = workflowFacade;
        this.guard = guard;
    }

    @Override public Result save(ConsultationDraft draft) throws StorageException {
        guard.require(Permission.CONSULTATION_RECORD); return target.save(draft);
    }
    @Override public Result requestTest(String id, TestRequestDraft draft) throws StorageException {
        guard.require(Permission.TEST_REQUEST); return target.requestTest(id, draft);
    }
    @Override public Result getById(String id) {
        guard.require(Permission.CONSULTATION_VIEW); return target.getById(id);
    }
    @Override public Result findByAppointment(String id) {
        guard.require(Permission.CONSULTATION_VIEW); return target.findByAppointment(id);
    }
    @Override public Result historyFor(String id) {
        guard.require(Permission.CONSULTATION_VIEW); return target.historyFor(id);
    }
    @Override public Result testsFor(String id) {
        guard.require(Permission.CONSULTATION_VIEW); return target.testsFor(id);
    }

    public Result completeVisit(String appointmentId, domain.clinical.Consultation consultation, domain.pharmacy.Prescription prescription) {
        guard.require(Permission.VISIT_COMPLETE);
        if (workflowFacade == null) return Result.fail(common.ErrorCode.INTERNAL_ERROR, "Visit workflow is not configured.");
        return workflowFacade.completeVisit(appointmentId, consultation, prescription);
    }
}
