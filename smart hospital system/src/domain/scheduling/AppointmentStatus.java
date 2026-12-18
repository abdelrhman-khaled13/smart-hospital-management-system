package domain.scheduling;

import common.NamedValue;

public final class AppointmentStatus extends NamedValue {
    public static final AppointmentStatus BOOKED = new AppointmentStatus("BOOKED");
    public static final AppointmentStatus CHECKED_IN = new AppointmentStatus("CHECKED_IN");
    public static final AppointmentStatus IN_PROGRESS = new AppointmentStatus("IN_PROGRESS");
    public static final AppointmentStatus COMPLETED = new AppointmentStatus("COMPLETED");
    public static final AppointmentStatus CANCELLED = new AppointmentStatus("CANCELLED");
    public static final AppointmentStatus NO_SHOW = new AppointmentStatus("NO_SHOW");

    private static final AppointmentStatus[] VALUES = {
        BOOKED, CHECKED_IN, IN_PROGRESS, COMPLETED, CANCELLED, NO_SHOW
    };

    private AppointmentStatus(String name) {
        super(name);
    }

    public static AppointmentStatus[] values() {
        return VALUES.clone();
    }

    public static AppointmentStatus valueOf(String name) {
        return (AppointmentStatus) NamedValue.valueOf(name, VALUES, "AppointmentStatus");
    }
}
