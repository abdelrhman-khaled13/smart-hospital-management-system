package service.rules;

import common.ValidationResult;
import service.dto.BookingRequest;
import java.time.LocalTime;

public final class WorkingHoursRule implements BookingRule {
    private final LocalTime opens;
    private final LocalTime closes;

    public WorkingHoursRule() { this(LocalTime.of(8, 0), LocalTime.of(18, 0)); }
    public WorkingHoursRule(LocalTime opens, LocalTime closes) {
        if (opens == null || closes == null || !closes.isAfter(opens)) throw new IllegalArgumentException("Valid working hours are required");
        this.opens = opens; this.closes = closes;
    }

    @Override public ValidationResult validate(BookingRequest request) {
        if (request == null || request.start() == null || request.end() == null) return ValidationResult.valid();
        LocalTime start = request.start().toLocalTime();
        LocalTime end = request.end().toLocalTime();
        if (start.isBefore(opens) || !start.isBefore(closes) || end.isAfter(closes)) return ValidationResult.invalid("Appointment is outside clinic working hours.");
        return ValidationResult.valid();
    }
}
