package io.github.mofishless.vela.s3;

import java.util.Map;

public record S3Object(String key, String eTag, Long contentLength, String contentType, Map<String, String> metadata) {

    public S3Object {
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }

    public S3Object(String key, String eTag, Long contentLength, String contentType) {
        this(key, eTag, contentLength, contentType, Map.of());
    }
}
