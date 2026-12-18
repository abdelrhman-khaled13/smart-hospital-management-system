package domain.scheduling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import common.Result;
import org.junit.jupiter.api.Test;

/**
 * Tests for the State Pattern of the Appointment.
 * We try the correct transitions (must succeed) and the wrong transitions (must return fail
 * and the state must stay as it was).
 */
public class AppointmentStateTest {

    // ---------- helper methods to reach the state we want ----------

    private Appointment newAppointment() {
        return new Appointment(); // any new appointment starts as BOOKED
    }

    private Appointment checkedIn() {
        Appointment a = newAppointment();
        a.checkIn();
        return a;
    }

    private Appointment inProgress() {
        Appointment a = checkedIn();
        a.start();
        return a;
    }

    private Appointment completed() {
        Appointment a = inProgress();
        a.complete();
        return a;
    }

    private Appointment cancelled() {
        Appointment a = newAppointment();
        a.cancel();
        return a;
    }

    private Appointment noShow() {
        Appointment a = newAppointment();
        a.markNoShow();
        return a;
    }

    // make sure the operation failed and the state did not change
    private void assertRejected(Result<Void> result, Appointment a, String expectedStatus) {
        assertFalse(result.isSuccess());
        assertEquals(expectedStatus, a.getStatus());
    }

    // ---------- BOOKED ----------

    @Test
    public void newAppointmentStartsAsBooked() {
        assertEquals("BOOKED", newAppointment().getStatus());
    }

    @Test
    public void bookedCanCheckIn() {
        Appointment a = newAppointment();
        assertTrue(a.checkIn().isSuccess());
        assertEquals("CHECKED_IN", a.getStatus());
    }

    @Test
    public void bookedCanBeCancelled() {
        Appointment a = newAppointment();
        assertTrue(a.cancel().isSuccess());
        assertEquals("CANCELLED", a.getStatus());
    }

    @Test
    public void bookedCanBeMarkedNoShow() {
        // the patient never came and never did a check-in
        Appointment a = newAppointment();
        assertTrue(a.markNoShow().isSuccess());
        assertEquals("NO_SHOW", a.getStatus());
    }

    @Test
    public void bookedCannotStartOrComplete() {
        Appointment a = newAppointment();
        assertRejected(a.start(), a, "BOOKED");
        assertRejected(a.complete(), a, "BOOKED");
    }

    // ---------- CHECKED_IN ----------

    @Test
    public void checkedInCanStart() {
        Appointment a = checkedIn();
        assertTrue(a.start().isSuccess());
        assertEquals("IN_PROGRESS", a.getStatus());
    }

    @Test
    public void checkedInCanBeCancelled() {
        Appointment a = checkedIn();
        assertTrue(a.cancel().isSuccess());
        assertEquals("CANCELLED", a.getStatus());
    }

    @Test
    public void checkedInCanBeMarkedNoShow() {
        // the patient was called but did not respond
        Appointment a = checkedIn();
        assertTrue(a.markNoShow().isSuccess());
        assertEquals("NO_SHOW", a.getStatus());
    }

    @Test
    public void checkedInCannotCheckInAgainOrComplete() {
        Appointment a = checkedIn();
        assertRejected(a.checkIn(), a, "CHECKED_IN");
        assertRejected(a.complete(), a, "CHECKED_IN");
    }

    // ---------- IN_PROGRESS ----------

    @Test
    public void inProgressCanComplete() {
        Appointment a = inProgress();
        assertTrue(a.complete().isSuccess());
        assertEquals("COMPLETED", a.getStatus());
    }

    @Test
    public void inProgressCannotCancelOrNoShow() {
        Appointment a = inProgress();
        assertRejected(a.cancel(), a, "IN_PROGRESS");
        assertRejected(a.markNoShow(), a, "IN_PROGRESS");
    }

    @Test
    public void inProgressCannotCheckInOrStartAgain() {
        Appointment a = inProgress();
        assertRejected(a.checkIn(), a, "IN_PROGRESS");
        assertRejected(a.start(), a, "IN_PROGRESS");
    }

    // ---------- COMPLETED (final state) ----------

    @Test
    public void completedAppointmentCannotBeCancelled() {
        // this scenario is required in the spec: cancelling a completed appointment
        Appointment a = completed();
        assertRejected(a.cancel(), a, "COMPLETED");
    }

    @Test
    public void completedRejectsEveryAction() {
        Appointment a = completed();
        assertRejected(a.checkIn(), a, "COMPLETED");
        assertRejected(a.start(), a, "COMPLETED");
        assertRejected(a.complete(), a, "COMPLETED");
        assertRejected(a.markNoShow(), a, "COMPLETED");
    }

    // ---------- CANCELLED (final state) ----------

    @Test
    public void cancelledRejectsEveryAction() {
        Appointment a = cancelled();
        assertRejected(a.checkIn(), a, "CANCELLED");
        assertRejected(a.start(), a, "CANCELLED");
        assertRejected(a.complete(), a, "CANCELLED");
        assertRejected(a.cancel(), a, "CANCELLED");
        assertRejected(a.markNoShow(), a, "CANCELLED");
    }

    // ---------- NO_SHOW (final state) ----------

    @Test
    public void noShowRejectsEveryAction() {
        Appointment a = noShow();
        assertRejected(a.checkIn(), a, "NO_SHOW");
        assertRejected(a.start(), a, "NO_SHOW");
        assertRejected(a.complete(), a, "NO_SHOW");
        assertRejected(a.cancel(), a, "NO_SHOW");
        assertRejected(a.markNoShow(), a, "NO_SHOW");
    }

    // ---------- restoring a state from persisted status ----------

    @Test
    public void stateFromNameRestoresEveryKnownState() {
        assertEquals("BOOKED", Appointment.stateFromName("BOOKED").getName());
        assertEquals("CHECKED_IN", Appointment.stateFromName("CHECKED_IN").getName());
        assertEquals("IN_PROGRESS", Appointment.stateFromName("IN_PROGRESS").getName());
        assertEquals("COMPLETED", Appointment.stateFromName("COMPLETED").getName());
        assertEquals("CANCELLED", Appointment.stateFromName("CANCELLED").getName());
        assertEquals("NO_SHOW", Appointment.stateFromName("NO_SHOW").getName());
    }

    @Test
    public void stateFromNameFallsBackToBookedForNullOrUnknownStatus() {
        assertEquals("BOOKED", Appointment.stateFromName(null).getName());
        assertEquals("BOOKED", Appointment.stateFromName("UNKNOWN").getName());
    }

    // ---------- the full path ----------

    @Test
    public void fullHappyPathWorks() {
        Appointment a = newAppointment();
        assertTrue(a.checkIn().isSuccess());
        assertTrue(a.start().isSuccess());
        assertTrue(a.complete().isSuccess());
        assertEquals("COMPLETED", a.getStatus());
    }
}
