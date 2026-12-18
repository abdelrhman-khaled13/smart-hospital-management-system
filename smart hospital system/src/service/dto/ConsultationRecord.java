package service.dto;

import java.time.LocalDateTime;

public record ConsultationRecord(String id, String appointmentId, String symptoms, VitalsInput vitals,
                                 String diagnosis, String notes, LocalDateTime createdAt) {
}
