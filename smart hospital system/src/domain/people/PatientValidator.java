package domain.people;

import common.ValidationResult;
import common.PersonInputValidator;
import service.dto.PatientDraft;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class PatientValidator {
    public ValidationResult validateDraft(PatientDraft draft) {
        if (draft == null) return ValidationResult.invalid("Patient details are required.");
        return validateFields(draft.fullName(), draft.phone(), draft.dateOfBirth());
    }

    public ValidationResult validate(Patient patient) {
        if (patient == null) return ValidationResult.invalid("Patient details are required.");
        return validateFields(patient.getName(), patient.getPhone(), patient.getDateOfBirth());
    }

    private ValidationResult validateFields(String name, String phone, LocalDate dob) {
        List<String> errors = new ArrayList<>();
        PersonInputValidator.check(errors, "Patient", name, phone);
        if (dob == null) errors.add("Date of birth is required (yyyy-MM-dd).");
        else if (dob.isAfter(LocalDate.now())) errors.add("Date of birth cannot be in the future.");
        return ValidationResult.of(errors);
    }
}
