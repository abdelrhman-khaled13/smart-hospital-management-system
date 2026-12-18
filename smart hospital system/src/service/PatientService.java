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
}
