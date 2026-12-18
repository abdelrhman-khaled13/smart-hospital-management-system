package service.dto;

import java.time.LocalDateTime;

public record SlotAvailability(LocalDateTime start, LocalDateTime end, String appointmentId) {

    public boolean isFree() {
        return appointmentId == null;
    }
}
