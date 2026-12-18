package events.types;

import events.DomainEvent;
import events.EventCategory;

import java.time.Instant;

public record PrescriptionCreated(String prescriptionId, String patientId, Instant occurredAt) implements DomainEvent {

    public PrescriptionCreated(String prescriptionId, String patientId) {
        this(prescriptionId, patientId, Instant.now());
    }

    @Override
    public EventCategory category() {
        return EventCategory.PHARMACY;
    }

    @Override
    public String describe() {
        return "Prescription created";
    }
}
