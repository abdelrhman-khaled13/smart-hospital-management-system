package service.rules;

import common.ValidationResult;
import service.dto.BookingRequest;
import java.util.ArrayList;

public final class RequiredBookingFieldsRule implements BookingRule {
    @Override public ValidationResult validate(BookingRequest request) {
        if (request == null) return ValidationResult.invalid("Booking details are required.");
        ArrayList<String> errors = new ArrayList<>();
        if (blank(request.patientId())) errors.add("Patient is required.");
        if (blank(request.doctorId())) errors.add("Doctor is required.");
        if (request.start() == null) errors.add("Appointment start time is required.");
        if (request.end() == null) errors.add("Appointment end time is required.");
        else if (request.start() != null && !request.end().isAfter(request.start()))
            errors.add("Appointment end time must be after its start time.");
        return ValidationResult.of(errors);
    }
    private static boolean blank(String value) { return value == null || value.isBlank(); }
}
