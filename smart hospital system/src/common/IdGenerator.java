package common;

import java.util.HashMap;
import java.util.Map;

public final class IdGenerator {
    private final Map<String, Integer> counters = new HashMap<>();

    public String next(String prefix) {
        int nextId = counters.getOrDefault(prefix, 0) + 1;
        counters.put(prefix, nextId);
        return String.format("%s-%04d", prefix, nextId);
    }

    public void sync(String prefix, int maxExisting) {
        int current = counters.getOrDefault(prefix, 0);
        if (maxExisting > current) {
            counters.put(prefix, maxExisting);
        }
    }
}
