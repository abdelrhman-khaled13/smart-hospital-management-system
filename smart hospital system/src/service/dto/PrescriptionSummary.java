package service.dto;

public record PrescriptionSummary(String id, String consultationId, String appointmentId,
        String patientId, String status, String reason, String createdAt) {
    @Override public String toString() { return id + " | " + patientId + " | " + status; }
}
