package io.github.mofishless.vela.s3;

import java.util.Map;

/**
 * S3 存储对象元数据摘要。
 *
 * @param key           对象键
 * @param eTag          服务端返回的 ETag
 * @param contentLength 内容字节长度，未知时可为 {@code null}
 * @param contentType   对象 MIME 类型，未指定时可为 {@code null}
 * @param metadata      用户自定义对象元数据（不可变拷贝）
 */
public record S3Object(String key, String eTag, Long contentLength, String contentType, Map<String, String> metadata) {

    /**
     * 紧凑构造器，将元数据归一化为非空不可变映射。
     */
    public S3Object {
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }

    /**
     * 构造无自定义元数据的对象摘要。
     *
     * @param key           对象键
     * @param eTag          服务端返回的 ETag
     * @param contentLength 内容字节长度
     * @param contentType   对象 MIME 类型
     */
    public S3Object(String key, String eTag, Long contentLength, String contentType) {
        this(key, eTag, contentLength, contentType, Map.of());
    }
}
