package domain.people;

import common.ValidationResult;

public final class PatientValidator {
    public ValidationResult validate(Patient patient) {
        if (patient == null) return ValidationResult.invalid("Patient details are required.");
        if (patient.getName() == null || patient.getName().isBlank()) return ValidationResult.invalid("Patient name is required.");
        if (patient.getPhone() == null || patient.getPhone().isBlank()) return ValidationResult.invalid("Patient phone is required.");
        if (patient.getDateOfBirth() == null) return ValidationResult.invalid("Date of birth is required.");
        if (patient.getDateOfBirth().isAfter(java.time.LocalDate.now())) return ValidationResult.invalid("Date of birth cannot be in the future.");
        return ValidationResult.valid();
    }
}
