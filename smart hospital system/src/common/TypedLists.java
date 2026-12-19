package common;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class TypedLists {
    private TypedLists() {
    }

    public static <T> List<T> copyOf(Object value, Class<T> elementType) {
        Objects.requireNonNull(elementType, "elementType");
        List<?> source;
        if (value instanceof List<?> list) source = list;
        else if (value instanceof Object[] array) source = java.util.Arrays.asList(array);
        else throw new IllegalArgumentException("Expected a list or array of " + elementType.getSimpleName() + ".");
        List<T> result = new ArrayList<>(source.size());
        for (Object item : source) {
            result.add(elementType.cast(item));
        }
        return List.copyOf(result);
    }
}
