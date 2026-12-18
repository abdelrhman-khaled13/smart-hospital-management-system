package events;

public interface DomainEvent extends Event {

    EventCategory category();

    default boolean showInActivityFeed() {
        return true;
    }
}
