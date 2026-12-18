package service.dto;

import java.time.LocalDate;

public record PatientDraft(
        String fullName,
        String phone,
        String address,
        LocalDate dateOfBirth,
        String emergencyContactName,
        String emergencyContactPhone,
        String allergies) {
}
