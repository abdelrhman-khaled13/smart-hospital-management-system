package com.careflow.service;

import com.careflow.common.Result;
import com.careflow.common.StorageException;
import com.careflow.domain.people.Doctor;
import com.careflow.domain.scheduling.Department;
import com.careflow.service.dto.DepartmentDraft;
import com.careflow.service.dto.DoctorDraft;
import com.careflow.service.dto.DoctorQuery;
import java.util.List;

/** Doctors, their schedules and fees, and departments (section 4.2 of the brief). */
public interface DoctorService {

    /** Refusals: VALIDATION_FAILED (bad hours, slot length, fee), NOT_FOUND (department). */
    Result<Doctor> addDoctor(DoctorDraft draft) throws StorageException;

    Result<Doctor> updateDoctor(String doctorId, DoctorDraft draft) throws StorageException;

    /** Deactivated doctors cannot be booked; existing appointments are kept. */
    Result<Doctor> setActive(String doctorId, boolean active) throws StorageException;

    Result<Doctor> getById(String doctorId);

    Result<List<Doctor>> search(DoctorQuery query);

    /** Refusals: VALIDATION_FAILED, CONFLICT (duplicate name). */
    Result<Department> addDepartment(DepartmentDraft draft) throws StorageException;

    Result<Department> updateDepartment(String departmentId, DepartmentDraft draft) throws StorageException;

    Result<List<Department>> listDepartments();
}
