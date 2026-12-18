package service.rules;

import common.ValidationResult;
import service.dto.BookingRequest;
import java.time.LocalDateTime;

public final class FutureBookingRule implements BookingRule {
    @Override public ValidationResult validate(BookingRequest request) {
        if (request == null || request.start() == null) return ValidationResult.valid();
        if (!request.start().isAfter(LocalDateTime.now())) return ValidationResult.invalid("Appointment must be scheduled in the future.");
        return ValidationResult.valid();
    }
}
