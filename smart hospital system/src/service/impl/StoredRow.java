package service.impl;

import data.Entity;
import java.util.Arrays;

/** Small persistence row for service-owned tables without coupling P1 to P2 models. */
final class StoredRow implements Entity {
    private final String[] values;

    StoredRow(String... values) {
        if (values == null || values.length == 0 || values[0] == null || values[0].isBlank()) {
            throw new IllegalArgumentException("A stored row needs an id.");
        }
        this.values = values.clone();
        for (int i = 0; i < this.values.length; i++) {
            if (this.values[i] == null) this.values[i] = "";
        }
    }

    @Override public String getId() { return values[0]; }
    String get(int index) { return values[index]; }
    int size() { return values.length; }
    String[] values() { return values.clone(); }
    StoredRow with(int index, String value) {
        String[] copy = values();
        copy[index] = value == null ? "" : value;
        return new StoredRow(copy);
    }
    @Override public String toString() { return Arrays.toString(values); }
}
