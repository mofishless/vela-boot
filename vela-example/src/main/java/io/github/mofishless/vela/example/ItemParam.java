package io.github.mofishless.vela.example;

import jakarta.validation.constraints.NotBlank;

/**
 * 新建示例条目入参。
 *
 * @param name 条目名称，不能为空白
 */
public record ItemParam(@NotBlank(message = "名称不能为空") String name) {
}
