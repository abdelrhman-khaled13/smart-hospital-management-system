package events;

@FunctionalInterface
public interface Subscription {

    void cancel();
}
