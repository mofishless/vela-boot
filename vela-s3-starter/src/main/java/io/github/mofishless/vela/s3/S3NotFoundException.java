package io.github.mofishless.vela.s3;

/**
 * 对象存储中目标对象不存在时抛出的异常，在 Web 层统一映射为 HTTP 404。
 */
public class S3NotFoundException extends S3Exception {

    /**
     * 创建对象不存在异常。
     *
     * @param message 错误描述
     */
    public S3NotFoundException(String message) {
        super(message);
    }
}
