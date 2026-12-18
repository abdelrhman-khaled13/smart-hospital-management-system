package com.careflow.service;

import com.careflow.common.Result;
import com.careflow.common.StorageException;
import com.careflow.domain.people.Patient;
import com.careflow.service.dto.PatientDraft;
import com.careflow.service.dto.PatientQuery;
import java.util.List;

/**
 * Patient registration and directory. A patient's appointments, invoices and medical history are
 * read from AppointmentService, BillingService and ConsultationService (one responsibility each).
 */
public interface PatientService {

    /** Generates the id. Refusals: VALIDATION_FAILED (invalid data), CONFLICT (duplicate patient). */
    Result<Patient> register(PatientDraft draft) throws StorageException;

    /** Refusals: NOT_FOUND, VALIDATION_FAILED, CONFLICT. */
    Result<Patient> update(String patientId, PatientDraft draft) throws StorageException;

    /** Deactivate or reactivate. Refusal: NOT_FOUND. */
    Result<Patient> setActive(String patientId, boolean active) throws StorageException;

    /** Refusal: NOT_FOUND. */
    Result<Patient> getById(String patientId);

    /** Search, filter and sort; an empty query returns everyone. */
    Result<List<Patient>> search(PatientQuery query);
}
