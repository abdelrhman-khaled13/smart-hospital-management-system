package service.dto;

import common.NamedValue;

public final class ActiveFilter extends NamedValue {
    public static final ActiveFilter ANY = new ActiveFilter("ANY");
    public static final ActiveFilter ACTIVE = new ActiveFilter("ACTIVE");
    public static final ActiveFilter INACTIVE = new ActiveFilter("INACTIVE");

    private static final ActiveFilter[] VALUES = {ANY, ACTIVE, INACTIVE};

    private ActiveFilter(String name) {
        super(name);
    }

    public static ActiveFilter[] values() {
        return VALUES.clone();
    }

    public static ActiveFilter valueOf(String name) {
        return (ActiveFilter) NamedValue.valueOf(name, VALUES, "ActiveFilter");
    }
}
