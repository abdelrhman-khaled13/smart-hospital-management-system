package service.rules;

import common.ValidationResult;
import org.junit.jupiter.api.Test;
import service.dto.BookingRequest;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class BookingRuleChainTest {
    @Test void collectsMissingFieldsAndOtherRuleFailures() {
        BookingRuleChain chain = new BookingRuleChain(
                new RequiredBookingFieldsRule(), request -> ValidationResult.invalid("Another rule failed."));
        ValidationResult result = chain.validate(new BookingRequest("", "", "", null, null, ""));
        assertFalse(result.isValid());
        assertEquals(5, result.getErrors().size());
        assertTrue(result.getErrors().contains("Patient is required."));
        assertTrue(result.getErrors().contains("Another rule failed."));
    }

    @Test void workingHoursHandlesMissingEndWhileOtherRulesReportIt() {
        LocalDateTime start = LocalDateTime.of(2030, 1, 1, 9, 0);
        ValidationResult result = new BookingRuleChain(new RequiredBookingFieldsRule(), new WorkingHoursRule())
                .validate(new BookingRequest("P", "D", "", start, null, ""));
        assertEquals(1, result.getErrors().size());
    }
}
