package events;


public final class ActivityLog {

    private final int capacity;
    private final ActivityEntry[] entries;
    private int head;
    private int size;

    private ActivityLog(int capacity) {
        this.capacity = Math.max(1, capacity);
        this.entries = new ActivityEntry[this.capacity];
    }

    public static ActivityLog attachTo(EventBus bus, int capacity) {
        ActivityLog log = new ActivityLog(capacity);
        bus.subscribe(DomainEvent.class, log::record);
        return log;
    }

    private synchronized void record(Event event) {
        if (!(event instanceof DomainEvent)) {
            return;
        }
        DomainEvent domainEvent = (DomainEvent) event;
        if (!domainEvent.showInActivityFeed()) {
            return;
        }
        if (size > 0) {
            head = (head - 1 + capacity) % capacity;
        }
        entries[head] = new ActivityEntry(domainEvent.occurredAt(), domainEvent.category(), domainEvent.describe());
        if (size < capacity) {
            size++;
        }
    }

    public synchronized ActivityEntry[] recent(int limit) {
        int count = Math.min(Math.max(0, limit), size);
        ActivityEntry[] result = new ActivityEntry[count];
        for (int i = 0; i < count; i++) {
            result[i] = entries[(head + i) % capacity];
        }
        return result;
    }
}
