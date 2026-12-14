package io.github.mofishless.vela.example;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.github.mofishless.vela.web.JsonCountSerializer;

/**
 * 示例条目响应体，演示雪花 ID 字符串序列化与计数字段数字序列化并存。
 *
 * @param id         雪花主键 ID（全局配置自动序列化为 JSON 字符串）
 * @param name       条目名称
 * @param totalCount 计数字段（经 {@link JsonCountSerializer} 显式序列化为 JSON 数字）
 */
public record ItemResult(
        Long id,
        String name,
        @JsonSerialize(using = JsonCountSerializer.class)
        Long totalCount
) {
}
