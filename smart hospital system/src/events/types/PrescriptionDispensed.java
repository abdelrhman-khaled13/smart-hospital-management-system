package events.types;

import events.DomainEvent;
import events.EventCategory;

import java.time.Instant;

public record PrescriptionDispensed(String prescriptionId, boolean fullyDispensed, Instant occurredAt) implements DomainEvent {

    public PrescriptionDispensed(String prescriptionId, boolean fullyDispensed) {
        this(prescriptionId, fullyDispensed, Instant.now());
    }

    @Override
    public EventCategory category() {
        return EventCategory.PHARMACY;
    }

    @Override
    public String describe() {
        return fullyDispensed ? "Prescription dispensed" : "Prescription partially dispensed";
    }
}
