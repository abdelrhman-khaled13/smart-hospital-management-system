package UI.consultation;

import org.junit.jupiter.api.Test;
import service.dto.ConsultationRecord;
import service.dto.VitalsInput;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PatientHistoryFormatterTest {
    private ConsultationRecord visit(String appointment, int day, String diagnosis, VitalsInput vitals) {
        return new ConsultationRecord("CON-" + day, appointment, "Recorded symptoms", vitals, diagnosis,
                "Recorded notes", LocalDateTime.of(2026, 12, day, 9, 0));
    }

    @Test void showsPreviousVisitsNewestFirstAndExcludesCurrentVisit() {
        var records = List.of(visit("APT-1", 1, "Older", null),
                visit("APT-3", 3, "Current", null),
                visit("APT-2", 2, "Recent", new VitalsInput(120, 80, 70, 36.5, 98)));
        String text = PatientHistoryFormatter.format(records, "APT-3");
        assertTrue(text.indexOf("Recent") < text.indexOf("Older"));
        assertFalse(text.contains("Current"));
        assertTrue(text.contains("Notes: Recorded notes"));
        assertTrue(text.contains("Blood pressure: 120/80"));
    }

    @Test void explainsWhenThereAreNoPreviousVisits() {
        assertEquals("No previous visits recorded.", PatientHistoryFormatter.format(List.of(), "APT-1"));
    }
}
