package service;

import common.Result;
import common.StorageException;
import service.dto.DispenseRequest;
import service.dto.MedicationDraft;
import service.dto.PrescriptionDraft;


public interface PharmacyService {


    Result createPrescription(PrescriptionDraft draft) throws StorageException;

    Result getPrescription(String prescriptionId);

    Result pendingPrescriptions();

    Result prescriptionsFor(String patientId);

    Result checkAvailability(String prescriptionId);


    Result dispense(DispenseRequest request) throws StorageException;

    Result reject(String prescriptionId, String reason) throws StorageException;

    Result searchMedications(String text);

    Result lowStock();

    Result addMedication(MedicationDraft draft) throws StorageException;

    Result addStock(String medicationId, int quantity) throws StorageException;

    default Result dispense(String prescriptionId) throws StorageException {
        return dispense(new DispenseRequest(prescriptionId, new service.dto.DispenseLine[0]));
    }
}
