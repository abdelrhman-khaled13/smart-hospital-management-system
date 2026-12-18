package events;

import java.time.Instant;

/** Anything that can be published on the {@link EventBus}. Events are immutable. */
public interface Event {

    Instant occurredAt();

    /** Short human-readable text, e.g. for the dashboard's Recent Activity list. */
    String describe();
}
