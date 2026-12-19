package service;

import common.Result;
import common.StorageException;
import service.dto.PatientDraft;
import service.dto.PatientQuery;


public interface PatientService {


    Result register(PatientDraft draft) throws StorageException;

    Result update(String patientId, PatientDraft draft) throws StorageException;

    Result setActive(String patientId, boolean active) throws StorageException;

    Result getById(String patientId);

    Result search(PatientQuery query);

    default Result register(domain.people.Patient patient) throws StorageException {
        if (patient == null) return Result.fail(common.ErrorCode.VALIDATION_FAILED, "Patient is required.");
        return register(new PatientDraft(patient.getName(), patient.getPhone(), patient.getAddress(),
                patient.getDateOfBirth(), patient.getEmergencyContact(), null, patient.getAllergies()));
    }

    default Result search(String text) {
        return search(new PatientQuery(text, service.dto.ActiveFilter.ANY, PatientQuery.Sort.NAME));
    }

    default Result getAll() {
        return search(PatientQuery.all());
    }
}
