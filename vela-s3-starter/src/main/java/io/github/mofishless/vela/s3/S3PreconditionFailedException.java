package io.github.mofishless.vela.s3;

/**
 * 开启 {@code createOnly}（{@code If-None-Match: *}) 上传但目标对象已存在时抛出的前置条件冲突异常，
 * 在 Web 层统一映射为 HTTP 409。
 */
public final class S3PreconditionFailedException extends S3Exception {

    S3PreconditionFailedException(String message) {
        super(message);
    }
}
