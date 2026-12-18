package domain.pharmacy;

import data.Entity;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Prescription implements Entity {
    public enum PrescriptionStatus {
        PENDING,
        PARTIALLY_DISPENSED,
        DISPENSED,
        REJECTED
    }

    private String id;
    private String consultationId;
    private String patientId;
    private String doctorId;
    private LocalDateTime createdAt;
    private PrescriptionStatus status;
    private List<PrescriptionItem> items = new ArrayList<PrescriptionItem>();

    public Prescription() {
        this.createdAt = LocalDateTime.now();
        this.status = PrescriptionStatus.PENDING;
    }

    @Override
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getConsultationId() { return consultationId; }
    public void setConsultationId(String consultationId) { this.consultationId = consultationId; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public PrescriptionStatus getStatus() { return status; }
    public void setStatus(PrescriptionStatus status) { this.status = status; }

    public List<PrescriptionItem> getItems() { return items; }
    public void addItem(PrescriptionItem item) { this.items.add(item); }
}
