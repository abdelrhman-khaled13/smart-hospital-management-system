package security;

import common.Result;
import domain.clinical.Consultation;
import domain.pharmacy.Prescription;
import service.ConsultationService;
import workflow.VisitWorkflowFacade;

public class SecuredConsultationService implements ConsultationService {
    private final ConsultationService target;
    private final VisitWorkflowFacade workflowFacade;
    private final AuthorizationGuard guard;

    public SecuredConsultationService(
            ConsultationService target,
            VisitWorkflowFacade workflowFacade,
            AuthorizationGuard guard) {
        this.target = target;
        this.workflowFacade = workflowFacade;
        this.guard = guard;
    }

    @Override
    public Result save(Consultation consultation) {
        guard.require(Permission.COMPLETE_CONSULTATION);
        return target.save(consultation);
    }

    public Result completeVisit(String appointmentId, Consultation consultation, Prescription prescription) {
        guard.require(Permission.COMPLETE_CONSULTATION);
        return workflowFacade.completeVisit(appointmentId, consultation, prescription);
    }
}
