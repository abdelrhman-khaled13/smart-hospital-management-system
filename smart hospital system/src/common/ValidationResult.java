package common;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ValidationResult {
    private final List errors;

    private ValidationResult(List errors) {
        this.errors = Collections.unmodifiableList(new ArrayList(errors));
    }

    public static ValidationResult valid() {
        return new ValidationResult(List.of());
    }

    public static ValidationResult invalid(String error) {
        return new ValidationResult(List.of(error));
    }

    public static ValidationResult of(List errors) {
        return new ValidationResult(errors == null ? List.of() : errors);
    }

    public boolean isValid() {
        return errors.isEmpty();
    }

    public List getErrors() {
        return errors;
    }

    public String firstError() {
        return errors.isEmpty() ? null : (String) errors.get(0);
    }

    public String getFirstError() {
        return firstError();
    }

    public String joined() {
        return String.join("; ", errors);
    }
}
