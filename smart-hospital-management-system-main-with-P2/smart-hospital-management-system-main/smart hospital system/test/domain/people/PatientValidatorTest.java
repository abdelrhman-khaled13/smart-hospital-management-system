package domain.people;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import common.ValidationResult;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * Tests for the PatientValidator.
 * Each test breaks one field only, to make sure its own message is the one that appears.
 */
public class PatientValidatorTest {

    private final PatientValidator validator = new PatientValidator();

    // a patient with correct data, and we start from it in every test
    private Patient validPatient() {
        return new Patient("P1", "Mona Hassan", "01012345678",
                LocalDate.of(1990, 5, 20), "Alexandria", "01199998888");
    }

    @Test
    public void validPatientPasses() {
        ValidationResult result = validator.validate(validPatient());
        assertTrue(result.isValid());
    }

    @Test
    public void emptyNameIsRejected() {
        Patient p = validPatient();
        p.setName("");

        ValidationResult result = validator.validate(p);
        assertFalse(result.isValid());
        assertEquals("Patient name is required.", result.getFirstError());
    }

    @Test
    public void nullNameIsRejected() {
        Patient p = validPatient();
        p.setName(null);

        assertFalse(validator.validate(p).isValid());
    }

    @Test
    public void blankNameWithSpacesIsRejected() {
        Patient p = validPatient();
        p.setName("   ");

        assertFalse(validator.validate(p).isValid());
    }

    @Test
    public void emptyPhoneIsRejected() {
        Patient p = validPatient();
        p.setPhone("");

        ValidationResult result = validator.validate(p);
        assertFalse(result.isValid());
        assertEquals("Phone number is required.", result.getFirstError());
    }

    @Test
    public void emptyAddressIsRejected() {
        Patient p = validPatient();
        p.setAddress("");

        ValidationResult result = validator.validate(p);
        assertFalse(result.isValid());
        assertEquals("Address is required.", result.getFirstError());
    }

    @Test
    public void missingDateOfBirthIsRejected() {
        Patient p = validPatient();
        p.setDateOfBirth(null);

        ValidationResult result = validator.validate(p);
        assertFalse(result.isValid());
        assertEquals("Date of birth is required.", result.getFirstError());
    }

    @Test
    public void futureDateOfBirthIsRejected() {
        Patient p = validPatient();
        p.setDateOfBirth(LocalDate.now().plusDays(1));

        ValidationResult result = validator.validate(p);
        assertFalse(result.isValid());
        assertEquals("Date of birth cannot be in the future.", result.getFirstError());
    }

    @Test
    public void emptyEmergencyContactIsRejected() {
        Patient p = validPatient();
        p.setEmergencyContact("");

        ValidationResult result = validator.validate(p);
        assertFalse(result.isValid());
        assertEquals("Emergency contact is required.", result.getFirstError());
    }

    // ---------- boundary cases ----------

    @Test
    public void phoneWithExactlyEightCharactersIsAccepted() {
        Patient p = validPatient();
        p.setPhone("12345678");

        assertTrue(validator.validate(p).isValid());
    }

    @Test
    public void phoneWithSevenCharactersIsRejected() {
        Patient p = validPatient();
        p.setPhone("1234567");

        ValidationResult result = validator.validate(p);
        assertFalse(result.isValid());
        assertEquals("Phone number looks too short.", result.getFirstError());
    }

    @Test
    public void dateOfBirthTodayIsAccepted() {
        // born today, not in the future
        Patient p = validPatient();
        p.setDateOfBirth(LocalDate.now());

        assertTrue(validator.validate(p).isValid());
    }

    @Test
    public void severalWrongFieldsAreAllInvalid() {
        Patient p = new Patient();

        assertFalse(validator.validate(p).isValid());
    }
}
