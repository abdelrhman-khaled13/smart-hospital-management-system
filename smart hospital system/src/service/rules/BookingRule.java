package service.rules;

import common.ValidationResult;
import service.dto.BookingRequest;

public interface BookingRule {
    ValidationResult validate(BookingRequest request);
}
