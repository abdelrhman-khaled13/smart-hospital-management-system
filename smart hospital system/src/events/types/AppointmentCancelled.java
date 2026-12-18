package events.types;

import events.DomainEvent;
import events.EventCategory;

import java.time.Instant;

public record AppointmentCancelled(String appointmentId, String reason, Instant occurredAt) implements DomainEvent {

    public AppointmentCancelled(String appointmentId, String reason) {
        this(appointmentId, reason, Instant.now());
    }

    @Override
    public EventCategory category() {
        return EventCategory.APPOINTMENT;
    }

    @Override
    public String describe() {
        return "Appointment cancelled";
    }
}
