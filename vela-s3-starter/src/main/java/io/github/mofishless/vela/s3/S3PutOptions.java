package io.github.mofishless.vela.s3;

import java.util.Map;

/**
 * 对象上传附加选项。
 *
 * @param contentType 内容 MIME 类型，可为 {@code null}
 * @param metadata    用户自定义元数据（将作为 {@code x-amz-meta-*} 请求头签入）
 * @param createOnly  为 {@code true} 时附加 {@code If-None-Match: *}，仅在对象不存在时允许写入
 */
public record S3PutOptions(String contentType, Map<String, String> metadata, boolean createOnly) {

    /**
     * 紧凑构造器，校验自定义元数据键名、值与总字节体积。
     *
     * @throws S3Exception 元数据不符合约束时抛出
     */
    public S3PutOptions {
        if (metadata != null && !S3Validation.metadata(metadata)) {
            throw S3Exception.invalid("对象元数据");
        }
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }
}
