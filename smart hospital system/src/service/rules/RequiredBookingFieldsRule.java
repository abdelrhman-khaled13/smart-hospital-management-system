package service.rules;

import common.ValidationResult;
import service.dto.BookingRequest;

public final class RequiredBookingFieldsRule implements BookingRule {
    @Override public ValidationResult validate(BookingRequest request) {
        if (request == null) return ValidationResult.invalid("Booking details are required.");
        if (blank(request.patientId())) return ValidationResult.invalid("Patient is required.");
        if (blank(request.doctorId())) return ValidationResult.invalid("Doctor is required.");
        if (request.start() == null) return ValidationResult.invalid("Appointment start time is required.");
        if (request.end() == null || !request.end().isAfter(request.start())) return ValidationResult.invalid("Appointment end time must be after its start time.");
        return ValidationResult.valid();
    }
    private static boolean blank(String value) { return value == null || value.isBlank(); }
}
