package events;

import java.time.Instant;

public record ActivityEntry(Instant at, EventCategory category, String message) {
}
