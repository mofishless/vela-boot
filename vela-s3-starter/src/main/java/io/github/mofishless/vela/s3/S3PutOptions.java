package io.github.mofishless.vela.s3;

import java.util.Map;

public record S3PutOptions(String contentType, Map<String, String> metadata, boolean createOnly) {

    public S3PutOptions {
        if (metadata != null && !S3Validation.metadata(metadata)) {
            throw S3Exception.invalid("对象元数据");
        }
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }
}
