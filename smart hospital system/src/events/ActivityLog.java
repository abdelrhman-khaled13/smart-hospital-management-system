package events;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;


public final class ActivityLog {

    private final int capacity;
    private final Deque<ActivityEntry> entries = new ArrayDeque<>();

    private ActivityLog(int capacity) {
        this.capacity = Math.max(1, capacity);
    }

    /** Creates a log and subscribes it to every DomainEvent on {@code bus}. */
    public static ActivityLog attachTo(EventBus bus, int capacity) {
        ActivityLog log = new ActivityLog(capacity);
        bus.subscribe(DomainEvent.class, log::record);
        return log;
    }

    private synchronized void record(DomainEvent event) {
        if (!event.showInActivityFeed()) {
            return;
        }
        entries.addFirst(new ActivityEntry(event.occurredAt(), event.category(), event.describe()));
        while (entries.size() > capacity) {
            entries.removeLast();
        }
    }

    /** Newest first. */
    public synchronized List<ActivityEntry> recent(int limit) {
        List<ActivityEntry> result = new ArrayList<>();
        for (ActivityEntry entry : entries) {
            if (result.size() >= limit) {
                break;
            }
            result.add(entry);
        }
        return result;
    }
}
