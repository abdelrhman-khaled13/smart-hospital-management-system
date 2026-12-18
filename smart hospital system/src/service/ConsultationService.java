package service;

import common.Result;
import common.StorageException;
import service.dto.ConsultationDraft;
import service.dto.TestRequestDraft;


public interface ConsultationService {


    Result save(ConsultationDraft draft) throws StorageException;

    Result requestTest(String consultationId, TestRequestDraft draft) throws StorageException;

    Result getById(String consultationId);

    Result findByAppointment(String appointmentId);


    Result historyFor(String patientId);

    Result testsFor(String consultationId);
}
