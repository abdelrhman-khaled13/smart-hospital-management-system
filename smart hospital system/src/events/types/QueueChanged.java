package events.types;

import events.DomainEvent;
import events.EventCategory;

import java.time.Instant;

public record QueueChanged(String doctorId, Instant occurredAt) implements DomainEvent {

    public QueueChanged(String doctorId) {
        this(doctorId, Instant.now());
    }

    @Override
    public EventCategory category() {
        return EventCategory.QUEUE;
    }

    @Override
    public String describe() {
        return "Queue updated";
    }

    @Override
    public boolean showInActivityFeed() {
        return false;
    }
}
