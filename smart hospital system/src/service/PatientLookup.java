package service;

import com.careflow.domain.people.Patient;

public interface PatientLookup {

    Patient findById(String patientId);
}
