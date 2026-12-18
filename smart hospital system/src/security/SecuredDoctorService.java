package security;

import common.Result;
import common.StorageException;
import service.DoctorService;
import service.dto.DepartmentDraft;
import service.dto.DoctorDraft;
import service.dto.DoctorQuery;

public final class SecuredDoctorService implements DoctorService {
    private final DoctorService target;
    private final AuthorizationGuard guard;

    public SecuredDoctorService(DoctorService target, AuthorizationGuard guard) {
        if (target == null || guard == null) {
            throw new IllegalArgumentException("Target and guard are required");
        }
        this.target = target;
        this.guard = guard;
    }

    @Override public Result addDoctor(DoctorDraft draft) throws StorageException {
        guard.require(Permission.DOCTOR_MANAGE);
        return target.addDoctor(draft);
    }

    @Override public Result updateDoctor(String doctorId, DoctorDraft draft) throws StorageException {
        guard.require(Permission.DOCTOR_MANAGE);
        return target.updateDoctor(doctorId, draft);
    }

    @Override public Result setActive(String doctorId, boolean active) throws StorageException {
        guard.require(Permission.DOCTOR_MANAGE);
        return target.setActive(doctorId, active);
    }

    @Override public Result getById(String doctorId) {
        guard.require(Permission.DOCTOR_VIEW);
        return target.getById(doctorId);
    }

    @Override public Result search(DoctorQuery query) {
        guard.require(Permission.DOCTOR_VIEW);
        return target.search(query);
    }

    @Override public Result addDepartment(DepartmentDraft draft) throws StorageException {
        guard.require(Permission.DEPARTMENT_MANAGE);
        return target.addDepartment(draft);
    }

    @Override public Result updateDepartment(String departmentId, DepartmentDraft draft) throws StorageException {
        guard.require(Permission.DEPARTMENT_MANAGE);
        return target.updateDepartment(departmentId, draft);
    }

    @Override public Result listDepartments() {
        guard.require(Permission.DOCTOR_VIEW);
        return target.listDepartments();
    }
}
