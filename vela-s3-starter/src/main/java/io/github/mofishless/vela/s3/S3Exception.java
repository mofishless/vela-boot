package io.github.mofishless.vela.s3;

import software.amazon.awssdk.awscore.exception.AwsErrorDetails;
import software.amazon.awssdk.awscore.exception.AwsServiceException;

/**
 * 对象存储配置、入参、网络或服务端异常。
 * <p>
 * 有意不保留底层 AWS SDK 原始异常作为 cause，避免包含签名、凭证或上游回显内容进入日志与响应链。
 */
public class S3Exception extends RuntimeException {

    /**
     * 创建脱敏的对象存储异常。
     *
     * @param message 脱敏后的错误描述
     */
    public S3Exception(String message) {
        super(message, null, false, true);
    }

    static S3Exception rejected(String operation, String key, AwsServiceException error) {
        AwsErrorDetails details = error.awsErrorDetails();
        String code = details == null ? null : details.errorCode();
        String detail = "HTTP " + error.statusCode();
        if (code != null && !code.isBlank()) {
            detail += ", " + code;
        }
        if (error.requestId() != null && !error.requestId().isBlank()) {
            detail += ", request-id " + error.requestId();
        }
        return new S3Exception("文件服务" + operation + "失败: key=" + key + " (" + detail + ")");
    }

    static boolean isPreconditionFailed(AwsServiceException error) {
        AwsErrorDetails details = error.awsErrorDetails();
        return error.statusCode() == 412 || (details != null && "PreconditionFailed".equals(details.errorCode()));
    }

    static S3PreconditionFailedException preconditionFailed(String operation, String key) {
        return new S3PreconditionFailedException("文件服务" + operation + "前置条件失败: key=" + key);
    }

    static S3Exception unreachable(String operation, String endpoint, String causeType) {
        return new S3Exception("无法连接文件服务: " + endpoint + " (" + operation + ", " + causeType + ")");
    }

    static S3Exception unexpected(String operation, String key, RuntimeException error) {
        return new S3Exception("文件服务" + operation + "异常: key=" + key + " (" + error.getClass().getSimpleName() + ")");
    }

    static S3Exception missingCredentials() {
        return new S3Exception("文件服务凭证未配置: 请通过 vela.s3.access-key / secret-key 或环境变量注入");
    }

    static S3Exception invalidKey() {
        return new S3Exception("对象键不合法: 须为不含空段、点段、反斜杠与控制字符的相对路径");
    }

    static S3Exception invalid(String target) {
        return new S3Exception("文件服务入参不合法: " + target);
    }

    static String rootCauseType(Throwable error) {
        Throwable root = error;
        while (root.getCause() != null) {
            root = root.getCause();
        }
        return root.getClass().getSimpleName();
    }
}
