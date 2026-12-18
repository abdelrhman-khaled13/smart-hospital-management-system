package events.types;

import events.DomainEvent;
import events.EventCategory;

import java.time.Instant;

public record PatientRegistered(String patientId, Instant occurredAt) implements DomainEvent {

    public PatientRegistered(String patientId) {
        this(patientId, Instant.now());
    }

    @Override
    public EventCategory category() {
        return EventCategory.PATIENT;
    }

    @Override
    public String describe() {
        return "New patient registered";
    }
}
