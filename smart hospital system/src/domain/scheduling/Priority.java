package domain.scheduling;

import common.NamedValue;

public final class Priority extends NamedValue {
    public static final Priority EMERGENCY = new Priority("EMERGENCY", 0);
    public static final Priority HIGH = new Priority("HIGH", 1);
    public static final Priority NORMAL = new Priority("NORMAL", 2);
    public static final Priority LOW = new Priority("LOW", 3);

    private static final Priority[] VALUES = {EMERGENCY, HIGH, NORMAL, LOW};

    private final int rank;

    private Priority(String name, int rank) {
        super(name);
        this.rank = rank;
    }

    public int rank() {
        return rank;
    }

    public static Priority[] values() {
        return VALUES.clone();
    }

    public static Priority valueOf(String name) {
        return (Priority) NamedValue.valueOf(name, VALUES, "Priority");
    }
}
