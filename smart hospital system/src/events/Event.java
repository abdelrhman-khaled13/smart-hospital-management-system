package events;

import java.time.Instant;

public interface Event {

    Instant occurredAt();

    String describe();
}
