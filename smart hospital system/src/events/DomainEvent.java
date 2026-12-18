package events;

public interface DomainEvent extends Event {

    EventCategory category();

    /** Chatty events (e.g. QueueChanged) return false so they refresh screens but stay out of the activity feed. */
    default boolean showInActivityFeed() {
        return true;
    }
}
