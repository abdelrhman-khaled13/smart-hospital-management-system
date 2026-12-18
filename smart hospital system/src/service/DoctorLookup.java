package com.careflow.service;

import com.careflow.domain.people.Doctor;
import java.util.Optional;

/** Interface Segregation: the booking rules only need to find a doctor. */
public interface DoctorLookup {

    Optional<Doctor> findById(String doctorId);
}
