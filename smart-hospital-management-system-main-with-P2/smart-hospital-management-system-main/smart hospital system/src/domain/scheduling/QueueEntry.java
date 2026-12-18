package domain.scheduling;

import data.Entity;
import java.time.LocalDateTime;

/**
 * Queue token for a checked-in appointment.
 */
public class QueueEntry implements Entity {
    public enum QueueStatus {
        WAITING,
        CALLED,
        IN_CONSULTATION,
        DONE,
        NO_SHOW
    }

    private String id;
    private String appointmentId;
    private String patientId;
    private String doctorId;
    private int tokenNumber;
    private Priority priority;
    private QueueStatus status;
    private LocalDateTime checkedInAt;

    public QueueEntry() {
        this.priority = Priority.NORMAL;
        this.status = QueueStatus.WAITING;
        this.checkedInAt = LocalDateTime.now();
    }

    @Override
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAppointmentId() { return appointmentId; }
    public void setAppointmentId(String appointmentId) { this.appointmentId = appointmentId; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }

    public int getTokenNumber() { return tokenNumber; }
    public void setTokenNumber(int tokenNumber) { this.tokenNumber = tokenNumber; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public QueueStatus getStatus() { return status; }
    public void setStatus(QueueStatus status) { this.status = status; }

    public LocalDateTime getCheckedInAt() { return checkedInAt; }
    public void setCheckedInAt(LocalDateTime checkedInAt) { this.checkedInAt = checkedInAt; }
}
