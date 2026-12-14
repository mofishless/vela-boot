package io.github.mofishless.vela.example;

import jakarta.validation.constraints.NotBlank;

public record ItemParam(@NotBlank(message = "名称不能为空") String name) {
}
