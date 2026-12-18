package domain.scheduling;

import data.Entity;
import domain.value.TimeSlot;

public final class Appointment implements Entity {
    private String id;
    private String patientId;
    private String doctorId;
    private String departmentId;
    private String reason;
    private TimeSlot slot;
    private AppointmentStatus status = AppointmentStatus.BOOKED;
    public Appointment() { }
    @Override public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }
    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }
    public String getDepartmentId() { return departmentId; }
    public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public TimeSlot getSlot() { return slot; }
    public void setSlot(TimeSlot slot) { this.slot = slot; }
    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }
}
