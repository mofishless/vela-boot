package io.github.mofishless.vela.s3;

import software.amazon.awssdk.awscore.presigner.PresignedRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.function.Function;

/**
 * S3 预签名地址签发器（基于本地 SigV4 计算，不产生网络 I/O）。
 * <p>
 * 适用于客户端直传/直下对象存储的场景，签名地址主机取自 {@code vela.s3.public-endpoint}。
 */
public class S3Signer {

    private final S3Presigner presigner;
    private final String bucket;
    private final Duration ttl;
    private final boolean configured;

    /**
     * 构造预签名器封装。
     *
     * @param presigner  AWS SDK 预签名器
     * @param properties S3 配置属性
     */
    public S3Signer(S3Presigner presigner, VelaS3Properties properties) {
        this.presigner = presigner;
        this.bucket = properties.getBucket();
        this.ttl = properties.getPresignTtl();
        this.configured = properties.hasCredentials();
    }

    /**
     * 签发指定对象键的 PUT 上传预签名地址。
     *
     * @param key         对象键
     * @param contentType 上传内容的 MIME 类型，可为空
     * @return 带有效期与必传请求头的预签名地址
     */
    public PresignedUrl signUpload(String key, String contentType) {
        return signUpload(key, new S3PutOptions(contentType, Map.of(), false));
    }

    /**
     * 签发带元数据或 {@code createOnly} 约束的 PUT 上传预签名地址。
     *
     * @param key     对象键
     * @param options 上传附加选项
     * @return 带有效期与必传请求头的预签名地址
     */
    public PresignedUrl signUpload(String key, S3PutOptions options) {
        requireConfigured();
        requireKey(key);
        if (options == null) {
            throw S3Exception.invalid("上传选项");
        }
        if (!S3Validation.contentType(options.contentType())) {
            throw S3Exception.invalid("Content-Type");
        }
        var request = PutObjectRequest.builder().bucket(bucket).key(key);
        if (options.contentType() != null && !options.contentType().isBlank()) {
            request.contentType(options.contentType());
        }
        request.metadata(options.metadata());
        if (options.createOnly()) {
            request.ifNoneMatch("*");
        }
        return presign("上传预签名", key, signer -> signer.presignPutObject(PutObjectPresignRequest.builder()
                .signatureDuration(ttl)
                .putObjectRequest(request.build())
                .build()));
    }

    /**
     * 签发指定对象键的 GET 下载预签名地址。
     *
     * @param key 对象键
     * @return 预签名下载地址
     */
    public PresignedUrl signDownload(String key) {
        return signDownload(key, null);
    }

    /**
     * 签发带附件下载文件名（{@code Content-Disposition: attachment}）的 GET 预签名地址。
     *
     * @param key      对象键
     * @param fileName 另存为的文件名，可为空；支持中文等非 ASCII 字符（RFC 5987）
     * @return 预签名下载地址
     */
    public PresignedUrl signDownload(String key, String fileName) {
        requireConfigured();
        requireKey(key);
        if (fileName != null && !S3Validation.fileName(fileName)) {
            throw S3Exception.invalid("文件名");
        }
        var request = GetObjectRequest.builder().bucket(bucket).key(key);
        if (fileName != null && !fileName.isBlank()) {
            request.responseContentDisposition(buildAttachmentDisposition(fileName));
        }
        return presign("下载预签名", key, signer -> signer.presignGetObject(GetObjectPresignRequest.builder()
                .signatureDuration(ttl)
                .getObjectRequest(request.build())
                .build()));
    }

    private static String buildAttachmentDisposition(String fileName) {
        boolean asciiOnly = fileName.chars().allMatch(character -> character < 128);
        if (asciiOnly) {
            String escaped = fileName.replace("\\", "\\\\").replace("\"", "\\\"");
            return "attachment; filename=\"" + escaped + "\"";
        }
        String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");
        return "attachment; filename*=UTF-8''" + encoded;
    }

    private PresignedUrl presign(String operation, String key, Function<S3Presigner, PresignedRequest> action) {
        try {
            var presigned = action.apply(presigner);
            return new PresignedUrl(
                    presigned.httpRequest().getUri(),
                    presigned.httpRequest().method().name(),
                    presigned.expiration(),
                    PresignedUrl.headersOf(presigned.httpRequest().headers())
            );
        } catch (S3Exception error) {
            throw error;
        } catch (RuntimeException error) {
            throw S3Exception.unexpected(operation, key, error);
        }
    }

    private void requireConfigured() {
        if (!configured) {
            throw S3Exception.missingCredentials();
        }
    }

    static void requireKey(String key) {
        if (!S3Validation.key(key)) {
            throw S3Exception.invalidKey();
        }
    }
}
