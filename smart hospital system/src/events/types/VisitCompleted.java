package events.types;

import events.DomainEvent;
import events.EventCategory;

import java.time.Instant;

public record VisitCompleted(String appointmentId, String patientId, String consultationId, Instant occurredAt) implements DomainEvent {

    public VisitCompleted(String appointmentId, String patientId, String consultationId) {
        this(appointmentId, patientId, consultationId, Instant.now());
    }

    @Override
    public EventCategory category() {
        return EventCategory.VISIT;
    }

    @Override
    public String describe() {
        return "Visit completed";
    }
}
