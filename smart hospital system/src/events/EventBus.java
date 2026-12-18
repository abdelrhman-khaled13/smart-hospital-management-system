package events;

import java.util.Arrays;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;


public final class EventBus implements EventPublisher {

    private static final Logger LOG = Logger.getLogger(EventBus.class.getName());

    @FunctionalInterface
    public interface EventListener {
        void onEvent(Event event);
    }

    private static final class Registration {
        private final Class type;
        private final EventListener handler;

        Registration(Class type, EventListener handler) {
            this.type = type;
            this.handler = handler;
        }

        boolean accepts(Event event) {
            return type.isInstance(event);
        }

        void deliver(Event event) {
            handler.onEvent(event);
        }
    }

    private static final class Batch {
        int depth;
        Event[] held = new Event[16];
        int size;

        void add(Event event) {
            if (size == held.length) {
                held = Arrays.copyOf(held, held.length * 2);
            }
            held[size++] = event;
        }
    }

    private volatile Registration[] registrations = new Registration[0];
    private final ThreadLocal batch = new ThreadLocal();


    public Subscription subscribe(Class type, EventListener handler) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(handler, "handler");
        if (!Event.class.isAssignableFrom(type)) {
            throw new IllegalArgumentException("Subscribed type must implement Event: " + type.getName());
        }
        final Registration registration = new Registration(type, handler);
        synchronized (this) {
            Registration[] updated = Arrays.copyOf(registrations, registrations.length + 1);
            updated[registrations.length] = registration;
            registrations = updated;
        }
        return () -> remove(registration);
    }

    private synchronized void remove(Registration target) {
        int index = -1;
        for (int i = 0; i < registrations.length; i++) {
            if (registrations[i] == target) {
                index = i;
                break;
            }
        }
        if (index < 0) {
            return;
        }
        Registration[] updated = new Registration[registrations.length - 1];
        System.arraycopy(registrations, 0, updated, 0, index);
        System.arraycopy(registrations, index + 1, updated, index, registrations.length - index - 1);
        registrations = updated;
    }

    @Override
    public void publish(Event event) {
        Objects.requireNonNull(event, "event");
        Batch current = (Batch) batch.get();
        if (current != null) {
            current.add(event);
        } else {
            dispatch(event);
        }
    }

    public void beginBatch() {
        Batch current = (Batch) batch.get();
        if (current == null) {
            current = new Batch();
            batch.set(current);
        }
        current.depth++;
    }

    public void commitBatch() {
        Batch current = (Batch) batch.get();
        if (current == null || --current.depth > 0) {
            return;
        }
        batch.remove();
        for (int i = 0; i < current.size; i++) {
            dispatch(current.held[i]);
        }
    }

    public void discardBatch() {
        batch.remove();
    }

    private void dispatch(Event event) {
        Registration[] snapshot = registrations;
        for (Registration registration : snapshot) {
            if (!registration.accepts(event)) {
                continue;
            }
            try {
                registration.deliver(event);
            } catch (RuntimeException ex) {
                // One broken subscriber must not stop the others or fail the business operation.
                LOG.log(Level.WARNING, "Subscriber failed for " + event.getClass().getSimpleName(), ex);
            }
        }
    }
}
