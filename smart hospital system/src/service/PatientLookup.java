package com.careflow.service;

import com.careflow.domain.people.Patient;
import java.util.Optional;

/** Interface Segregation: the booking rules only need to find a patient, not register or search one. */
public interface PatientLookup {

    Optional<Patient> findById(String patientId);
}
