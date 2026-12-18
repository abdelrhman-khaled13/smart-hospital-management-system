package events.types;

import events.DomainEvent;
import events.EventCategory;

import java.time.Instant;

public record StockLow(String medicationId, String medicationName, int stock, int reorderLevel, Instant occurredAt) implements DomainEvent {

    public StockLow(String medicationId, String medicationName, int stock, int reorderLevel) {
        this(medicationId, medicationName, stock, reorderLevel, Instant.now());
    }

    @Override
    public EventCategory category() {
        return EventCategory.PHARMACY;
    }

    @Override
    public String describe() {
        return "Low stock: " + medicationName + " (" + stock + " left)";
    }
}
