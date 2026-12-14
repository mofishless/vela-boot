package io.github.mofishless.vela.core.result;

public record R<T>(boolean success, T data, String error, String notice, String warning) {

    public static <T> R<T> ok(T data) {
        return new R<>(true, data, null, null, null);
    }

    public static <T> R<T> ok(T data, String warning) {
        return new R<>(true, data, null, null, warning);
    }

    public static <T> R<T> ok(T data, String notice, String warning) {
        return new R<>(true, data, null, notice, warning);
    }

    public static <T> R<T> ok() {
        return new R<>(true, null, null, null, null);
    }

    public static <T> R<T> fail(String message) {
        return new R<>(false, null, message, null, null);
    }
}
