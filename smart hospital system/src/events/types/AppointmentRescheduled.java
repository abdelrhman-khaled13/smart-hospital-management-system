package events.types;

import events.DomainEvent;
import events.EventCategory;

import java.time.Instant;
import java.time.LocalDateTime;

public record AppointmentRescheduled(String appointmentId, LocalDateTime oldStart, LocalDateTime newStart, Instant occurredAt) implements DomainEvent {

    public AppointmentRescheduled(String appointmentId, LocalDateTime oldStart, LocalDateTime newStart) {
        this(appointmentId, oldStart, newStart, Instant.now());
    }

    @Override
    public EventCategory category() {
        return EventCategory.APPOINTMENT;
    }

    @Override
    public String describe() {
        return "Appointment rescheduled";
    }
}
