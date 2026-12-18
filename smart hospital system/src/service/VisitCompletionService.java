package com.careflow.service;

import com.careflow.common.Result;
import com.careflow.common.StorageException;
import com.careflow.service.dto.CompleteVisitRequest;
import com.careflow.service.dto.VisitSummary;

/**
 * The "Complete Visit" button. Implemented by P4's VisitWorkflowFacade, and by
 * SecuredConsultationService as the authorisation proxy in front of it. All-or-nothing:
 * if any step fails, nothing is written.
 */
public interface VisitCompletionService {

    /** Refusals: NOT_FOUND, VALIDATION_FAILED, INVALID_STATE, UNAUTHORIZED (from the proxy). */
    Result<VisitSummary> completeVisit(CompleteVisitRequest request) throws StorageException;
}
