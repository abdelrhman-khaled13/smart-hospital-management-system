package common;

import java.util.HashMap;
import java.util.Map;

public final class IdGenerator {
    private final Map counters = new HashMap();

    public String next(String prefix) {
        int nextId = ((Integer) counters.getOrDefault(prefix, Integer.valueOf(0))).intValue() + 1;
        counters.put(prefix, nextId);
        return String.format("%s-%04d", prefix, nextId);
    }

    public void sync(String prefix, int maxExisting) {
        int current = ((Integer) counters.getOrDefault(prefix, Integer.valueOf(0))).intValue();
        if (maxExisting > current) {
            counters.put(prefix, maxExisting);
        }
    }
}
