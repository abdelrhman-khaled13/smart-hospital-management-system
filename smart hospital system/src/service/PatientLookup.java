package service;

import domain.people.Patient;

public interface PatientLookup {

    Patient findById(String patientId);
}
