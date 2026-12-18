package service.dto;

import java.time.LocalDateTime;


public record BookingRequest(
        String patientId,
        String doctorId,
        String departmentId,
        LocalDateTime start,
        String reason) {
}
