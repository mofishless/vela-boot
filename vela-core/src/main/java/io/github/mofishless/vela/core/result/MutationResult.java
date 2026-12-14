package io.github.mofishless.vela.core.result;

public record MutationResult<T>(T data, String notice, String warning) {

    public static <T> MutationResult<T> of(T data, String warning) {
        return new MutationResult<>(data, null, warning);
    }

    public static <T> MutationResult<T> of(T data, String notice, String warning) {
        return new MutationResult<>(data, notice, warning);
    }
}
