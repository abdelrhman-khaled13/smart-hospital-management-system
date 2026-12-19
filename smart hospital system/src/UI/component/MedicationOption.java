package UI.component;

import common.TypedLists;
import java.util.ArrayList;
import java.util.List;

public record MedicationOption(String id, String name) {
    @Override public String toString() { return name + " (" + id + ")"; }

    public static List<MedicationOption> fromResult(Object value) {
        List<MedicationOption> options = new ArrayList<>();
        for (Object[] row : TypedLists.copyOf(value, Object[].class)) {
            if (row.length >= 2) options.add(new MedicationOption(String.valueOf(row[0]), String.valueOf(row[1])));
        }
        return List.copyOf(options);
    }
}
