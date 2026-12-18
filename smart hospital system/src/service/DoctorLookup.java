package service;

import domain.people.Doctor;

public interface DoctorLookup {

    Doctor findById(String doctorId);
}
