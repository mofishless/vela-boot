package io.github.mofishless.vela.web;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;

/**
 * 整数计数专用 Jackson 序列化器。
 * <p>
 * 当全局开启 {@code Long -> String} 序列化以保护雪花 ID 精度时，计数字段（如数量、Token 数、行数）
 * 可使用 {@code @JsonSerialize(using = JsonCountSerializer.class)} 显式输出为 JSON 数字。
 * 注意：{@code @JsonFormat(shape = JsonFormat.Shape.NUMBER)} 无法覆盖全局注册的 {@code ToStringSerializer}。
 */
public final class JsonCountSerializer extends StdSerializer<Number> {

    /**
     * 构造计数序列化器。
     */
    public JsonCountSerializer() {
        super(Number.class);
    }

    /**
     * 将数值以 JSON 整数形式写出。
     *
     * @param value     待序列化数值
     * @param generator Jackson JSON 生成器
     * @param provider  序列化上下文
     * @throws IOException 写入 JSON 输出流失败时抛出
     */
    @Override
    public void serialize(Number value, JsonGenerator generator, SerializerProvider provider) throws IOException {
        generator.writeNumber(value.longValue());
    }
}
