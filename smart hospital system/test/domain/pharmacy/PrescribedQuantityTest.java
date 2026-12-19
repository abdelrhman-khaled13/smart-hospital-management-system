package domain.pharmacy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PrescribedQuantityTest {
    @Test void calculatesOnlyFromExplicitFixedScheduleValues() {
        assertEquals(30, PrescribedQuantity.forFixedSchedule(2, 3, 5));
        assertThrows(IllegalArgumentException.class, () -> PrescribedQuantity.forFixedSchedule(0, 3, 5));
        assertThrows(IllegalArgumentException.class, () -> PrescribedQuantity.forFixedSchedule(2, -1, 5));
        assertThrows(ArithmeticException.class, () -> PrescribedQuantity.forFixedSchedule(Integer.MAX_VALUE, 2, 1));
    }
}
