package domain.scheduling;

import common.Result;
import data.Entity;
import domain.value.TimeSlot;

/**
 * Appointment entity.
 * Uses State Pattern: actions are delegated to the current state object.
 */
public class Appointment implements Entity {
    private String id;
    private String patientId;
    private String doctorId;
    private String departmentId;
    private TimeSlot slot;
    private AppointmentState state;

    public Appointment() {
        // New appointment starts as BOOKED.
        this.state = new BookedState();
    }

    public Appointment(String id, String patientId, String doctorId, String departmentId, TimeSlot slot) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.departmentId = departmentId;
        this.slot = slot;
        this.state = new BookedState();
    }

    @Override
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }

    public String getDepartmentId() { return departmentId; }
    public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }

    public TimeSlot getSlot() { return slot; }
    public void setSlot(TimeSlot slot) { this.slot = slot; }

    public AppointmentState getState() { return state; }
    public void setState(AppointmentState state) { this.state = state; }

    public String getStatus() {
        if (state == null) {
            return "";
        }
        return state.getName();
    }

    // Helper for loading from file (used by codec).
    public static AppointmentState stateFromName(String name) {
        if (name == null) return new BookedState();
        switch (name) {
            case "BOOKED": return new BookedState();
            case "CHECKED_IN": return new CheckedInState();
            case "IN_PROGRESS": return new InProgressState();
            case "COMPLETED": return new CompletedState();
            case "CANCELLED": return new CancelledState();
            case "NO_SHOW": return new NoShowState();
            default: return new BookedState();
        }
    }

    // Delegate actions to the current state.
    public Result<Void> checkIn() { return state.checkIn(this); }
    public Result<Void> start() { return state.start(this); }
    public Result<Void> complete() { return state.complete(this); }
    public Result<Void> cancel() { return state.cancel(this); }
    public Result<Void> markNoShow() { return state.markNoShow(this); }
}
