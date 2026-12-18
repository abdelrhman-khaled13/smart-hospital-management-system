package service.rules;

import common.Clock;
import common.ValidationResult;
import service.dto.BookingRequest;

public final class FutureBookingRule implements BookingRule {
    private final Clock clock;

    public FutureBookingRule() {
        this(Clock.system());
    }

    public FutureBookingRule(Clock clock) {
        if (clock == null) throw new IllegalArgumentException("Clock is required.");
        this.clock = clock;
    }

    @Override public ValidationResult validate(BookingRequest request) {
        if (request == null || request.start() == null) return ValidationResult.valid();
        if (!request.start().isAfter(clock.now())) return ValidationResult.invalid("Appointment must be scheduled in the future.");
        return ValidationResult.valid();
    }
}
