package common;

public abstract class NamedValue {
    private final String name;

    protected NamedValue(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required.");
        }
        this.name = name;
    }

    public final String name() {
        return name;
    }

    @Override
    public final String toString() {
        return name;
    }

    @Override
    public final boolean equals(Object other) {
        return other != null
                && getClass() == other.getClass()
                && name.equals(((NamedValue) other).name);
    }

    @Override
    public final int hashCode() {
        return 31 * getClass().hashCode() + name.hashCode();
    }

    public static NamedValue valueOf(String name, NamedValue[] values, String typeName) {
        if (name != null) {
            for (NamedValue value : values) {
                if (value.name.equals(name)) {
                    return value;
                }
            }
        }
        throw new IllegalArgumentException("Unknown " + typeName + ": " + name);
    }
}
