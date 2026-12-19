package service.rules;

import common.Clock;
import common.ValidationResult;
import service.dto.BookingRequest;
import java.util.ArrayList;

public final class BookingRuleChain implements BookingRule {
    private final BookingRule[] rules;

    public BookingRuleChain(BookingRule... rules) {
        this.rules = rules == null ? new BookingRule[0] : rules.clone();
        for (BookingRule rule : this.rules) {
            if (rule == null) throw new IllegalArgumentException("Booking rules cannot contain null");
        }
    }

    @Override public ValidationResult validate(BookingRequest request) {
        ArrayList<String> errors = new ArrayList<>();
        for (BookingRule rule : rules) {
            errors.addAll(rule.validate(request).getErrors());
        }
        return ValidationResult.of(errors);
    }

    public static BookingRuleChain standard() {
        return standard(Clock.system());
    }

    public static BookingRuleChain standard(Clock clock) {
        return new BookingRuleChain(new RequiredBookingFieldsRule(), new FutureBookingRule(clock), new WorkingHoursRule());
    }
}
