package events;

import common.NamedValue;

public final class EventCategory extends NamedValue {
    public static final EventCategory PATIENT = new EventCategory("PATIENT");
    public static final EventCategory APPOINTMENT = new EventCategory("APPOINTMENT");
    public static final EventCategory QUEUE = new EventCategory("QUEUE");
    public static final EventCategory PHARMACY = new EventCategory("PHARMACY");
    public static final EventCategory BILLING = new EventCategory("BILLING");
    public static final EventCategory VISIT = new EventCategory("VISIT");

    private static final EventCategory[] VALUES = {
        PATIENT, APPOINTMENT, QUEUE, PHARMACY, BILLING, VISIT
    };

    private EventCategory(String name) {
        super(name);
    }

    public static EventCategory[] values() {
        return VALUES.clone();
    }

    public static EventCategory valueOf(String name) {
        return (EventCategory) NamedValue.valueOf(name, VALUES, "EventCategory");
    }
}
