public record OperationResult(Type type, String message) {
    public enum Type {
        SUCCESS,
        INVALID_DATA,
        NOT_FOUND,
        CONFLICT,
        STORAGE_ERROR
    }

    public static OperationResult success(String message) {
        return new OperationResult(Type.SUCCESS, message);
    }

    public static OperationResult invalid(String message) {
        return new OperationResult(Type.INVALID_DATA, message);
    }

    public static OperationResult notFound(String message) {
        return new OperationResult(Type.NOT_FOUND, message);
    }

    public static OperationResult conflict(String message) {
        return new OperationResult(Type.CONFLICT, message);
    }

    public static OperationResult storageError(String message) {
        return new OperationResult(Type.STORAGE_ERROR, message);
    }
}
