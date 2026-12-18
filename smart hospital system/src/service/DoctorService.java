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
}
