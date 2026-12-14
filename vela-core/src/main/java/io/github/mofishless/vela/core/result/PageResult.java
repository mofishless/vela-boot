package io.github.mofishless.vela.core.result;

import java.util.List;

public record PageResult<T>(int total, int page, int size, List<T> records) {

    public PageResult {
        records = records == null ? List.of() : List.copyOf(records);
    }

    public static <T> PageResult<T> of(long total, long page, long size, List<T> records) {
        return new PageResult<>(Math.toIntExact(total), Math.toIntExact(page), Math.toIntExact(size), records);
    }
}
