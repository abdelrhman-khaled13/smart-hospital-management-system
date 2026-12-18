package common;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class TypedLists {
    private TypedLists() {
    }

    public static <T> List<T> copyOf(Object value, Class<T> elementType) {
        Objects.requireNonNull(elementType, "elementType");
        if (!(value instanceof List<?> source)) {
            throw new IllegalArgumentException("Expected a list of " + elementType.getSimpleName() + ".");
        }
        List<T> result = new ArrayList<>(source.size());
        for (Object item : source) {
            result.add(elementType.cast(item));
        }
        return List.copyOf(result);
    }
}
