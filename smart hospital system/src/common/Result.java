package common;

public final class Result {
    private final boolean success;
    private final Object value;
    private final String errorCode;
    private final String message;

    private Result(boolean success, Object value, String errorCode, String message) {
        this.success = success;
        this.value = value;
        this.errorCode = errorCode;
        this.message = message;
    }

    public static Result ok(Object value) {
        return new Result(true, value, null, null);
    }

    public static Result ok() {
        return new Result(true, null, null, null);
    }

    public static Result fail(String errorCode, String message) {
        return new Result(false, null, errorCode, message == null ? errorCode : message);
    }

    public boolean isSuccess() { return success; }
    public boolean isFailure() { return !success; }
    public String getErrorCode() { return errorCode; }
    public String getMessage() { return message; }

    public Object getValue() {
        if (!success) {
            throw new IllegalStateException("Result is a failure: " + message);
        }
        return value;
    }

    public Object getData() {
        return getValue();
    }
}
