package service;

import common.Result;
import common.StorageException;
import service.dto.DepartmentDraft;
import service.dto.DoctorDraft;
import service.dto.DoctorQuery;


public interface DoctorService {


    Result addDoctor(DoctorDraft draft) throws StorageException;

    Result updateDoctor(String doctorId, DoctorDraft draft) throws StorageException;


    Result setActive(String doctorId, boolean active) throws StorageException;

    Result getById(String doctorId);

    Result search(DoctorQuery query);

    Result addDepartment(DepartmentDraft draft) throws StorageException;

    Result updateDepartment(String departmentId, DepartmentDraft draft) throws StorageException;

    Result listDepartments();

    default Result addDoctor(domain.people.Doctor doctor) throws StorageException {
        if (doctor == null) return Result.fail(common.ErrorCode.VALIDATION_FAILED, "Doctor is required.");
        return addDoctor(new DoctorDraft(doctor.getName(), doctor.getPhone(), doctor.getSpecialty(),
                doctor.getDepartmentId(), new java.time.DayOfWeek[0], java.time.LocalTime.of(9, 0),
                java.time.LocalTime.of(17, 0), 30, doctor.getConsultationFee()));
    }

    default Result addDepartment(domain.scheduling.Department department) throws StorageException {
        if (department == null) return Result.fail(common.ErrorCode.VALIDATION_FAILED, "Department is required.");
        return addDepartment(new DepartmentDraft(department.getName(), department.getDescription()));
    }

    default Result getAllDoctors() {
        return search(new DoctorQuery("", null, service.dto.ActiveFilter.ANY));
    }

    default Result getAllDepartments() {
        return listDepartments();
    }
}
