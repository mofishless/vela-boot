package io.github.mofishless.vela.example;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.github.mofishless.vela.web.JsonCountSerializer;

public record ItemResult(
        Long id,
        String name,
        @JsonSerialize(using = JsonCountSerializer.class)
        Long totalCount
) {
}
