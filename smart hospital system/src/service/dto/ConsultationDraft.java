package service.dto;

public record ConsultationDraft(
        String appointmentId,
        String symptoms,
        VitalsInput vitals,
        String diagnosis,
        String notes) {
}
