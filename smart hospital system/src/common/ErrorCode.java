package common;

public final class ErrorCode {
    public static final String VALIDATION_FAILED = "VALIDATION_FAILED";
    public static final String NOT_FOUND = "NOT_FOUND";
    public static final String DUPLICATE_ENTRY = "DUPLICATE_ENTRY";
    public static final String UNAUTHORIZED = "UNAUTHORIZED";
    public static final String INVALID_STATE_TRANSITION = "INVALID_STATE_TRANSITION";
    public static final String OUTSIDE_WORKING_HOURS = "OUTSIDE_WORKING_HOURS";
    public static final String SLOT_UNAVAILABLE = "SLOT_UNAVAILABLE";
    public static final String INSUFFICIENT_STOCK = "INSUFFICIENT_STOCK";
    public static final String INVALID_PAYMENT = "INVALID_PAYMENT";
    public static final String STORAGE_ERROR = "STORAGE_ERROR";
    public static final String INTERNAL_ERROR = "INTERNAL_ERROR";

    private ErrorCode() {}
}
