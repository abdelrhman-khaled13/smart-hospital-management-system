package domain.people;

import common.ValidationResult;
import data.codecs.PatientCodec;
import org.junit.jupiter.api.Test;
import service.dto.PatientDraft;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class PatientValidatorTest {
    private final PatientValidator validator = new PatientValidator();

    @Test void acceptsArabicAndPhoneBoundaries() {
        assertTrue(validator.validateDraft(new PatientDraft("محمد علي", "0101234567", "", LocalDate.of(2000, 1, 1), "", "", "")).isValid());
        assertTrue(validator.validateDraft(new PatientDraft("Youssef Wael", "010123456789", "", LocalDate.of(2000, 1, 1), "", "", "")).isValid());
    }

    @Test void reportsNameAndPhoneBeforeDate() {
        ValidationResult result = validator.validateDraft(new PatientDraft("", "123", "", null, "", "", ""));
        assertEquals(3, result.getErrors().size());
        assertTrue(result.getErrors().get(0).contains("name"));
        assertTrue(result.getErrors().get(1).contains("no landline"));
        assertTrue(result.getErrors().get(2).contains("Date of birth"));
    }

    @Test void rejectsSpecialCharactersAndOutOfRangePhones() {
        for (String name : new String[]{"Abdo, Khaled", "Abdo\nKhaled", "A1"}) {
            assertFalse(validator.validateDraft(new PatientDraft(name, "01012345678", "", LocalDate.of(2000, 1, 1), "", "", "")).isValid());
        }
        for (String phone : new String[]{"123456789", "1234567890123", "010abcd5678"}) {
            assertFalse(validator.validateDraft(new PatientDraft("Abdo", phone, "", LocalDate.of(2000, 1, 1), "", "", "")).isValid());
        }
    }

    @Test void csvMissingNameIsReportedBeforeInvalidDate() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new PatientCodec().fromRow(new String[]{"PAT-1", "", "01012345678", "", "bad", "", "true"}));
        assertTrue(error.getMessage().startsWith("Patient name"));
    }
}
