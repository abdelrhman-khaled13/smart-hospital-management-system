package events.types;

import events.DomainEvent;
import events.EventCategory;

import java.time.Instant;

public record PatientCheckedIn(String appointmentId, String patientId, String queueToken, Instant occurredAt) implements DomainEvent {

    public PatientCheckedIn(String appointmentId, String patientId, String queueToken) {
        this(appointmentId, patientId, queueToken, Instant.now());
    }

    @Override
    public EventCategory category() {
        return EventCategory.QUEUE;
    }

    @Override
    public String describe() {
        return "Patient checked in";
    }
}
