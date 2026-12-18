package domain.people;

import common.BaseValidator;
import common.ValidationResult;
import java.time.LocalDate;

/**
 * Validates patient data before saving.
 * Uses Template Method via BaseValidator.
 *
 */
public class PatientValidator extends BaseValidator<Patient> {

    @Override
    protected void validateFields(Patient patient, ValidationResult result) {
        // check name
        if (isEmpty(patient.getName())) {
            result.addError("Patient name is required.");
        }

        // check phone
        if (isEmpty(patient.getPhone())) {
            result.addError("Phone number is required.");
        } else {
            String phone = patient.getPhone().trim();
            if (phone.length() < 8) {
                result.addError("Phone number looks too short.");
            }
        }

        // check address
        if (isEmpty(patient.getAddress())) {
            result.addError("Address is required.");
        }

        // check date of birth
        if (patient.getDateOfBirth() == null) {
            result.addError("Date of birth is required.");
        } else {
            LocalDate today = LocalDate.now();
            if (patient.getDateOfBirth().isAfter(today)) {
                result.addError("Date of birth cannot be in the future.");
            }
        }
    }

    @Override
    protected void validateBusinessRules(Patient patient, ValidationResult result) {
        // simple rule: emergency contact is required
        if (isEmpty(patient.getEmergencyContact())) {
            result.addError("Emergency contact is required.");
        }
    }

    // helper method to make checks easy to read
    private boolean isEmpty(String value) {
        if (value == null) {
            return true;
        }
        if (value.trim().isEmpty()) {
            return true;
        }
        return false;
    }
}
