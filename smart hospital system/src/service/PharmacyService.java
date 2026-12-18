package service;

import common.Result;
import domain.pharmacy.Prescription;

public interface PharmacyService {
    Result createPrescription(Prescription prescription);
    Result dispense(String prescriptionId);
}
