package events;


@FunctionalInterface
public interface EventPublisher {

    void publish(Event event);
}
