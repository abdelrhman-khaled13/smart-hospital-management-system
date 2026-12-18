package security;

import common.Result;
import common.StorageException;
import service.PatientService;
import service.dto.PatientDraft;
import service.dto.PatientQuery;

public final class SecuredPatientService implements PatientService {
    private final PatientService target;
    private final AuthorizationGuard guard;

    public SecuredPatientService(PatientService target, AuthorizationGuard guard) {
        if (target == null || guard == null) {
            throw new IllegalArgumentException("Target and guard are required");
        }
        this.target = target;
        this.guard = guard;
    }

    @Override public Result register(PatientDraft draft) throws StorageException {
        guard.require(Permission.PATIENT_REGISTER);
        return target.register(draft);
    }

    @Override public Result update(String patientId, PatientDraft draft) throws StorageException {
        guard.require(Permission.PATIENT_EDIT);
        return target.update(patientId, draft);
    }

    @Override public Result setActive(String patientId, boolean active) throws StorageException {
        guard.require(Permission.PATIENT_EDIT);
        return target.setActive(patientId, active);
    }

    @Override public Result getById(String patientId) {
        guard.require(Permission.PATIENT_VIEW);
        return target.getById(patientId);
    }

    @Override public Result search(PatientQuery query) {
        guard.require(Permission.PATIENT_VIEW);
        return target.search(query);
    }
}
