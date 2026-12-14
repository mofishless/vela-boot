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

public class S3Signer {

    private final S3Presigner presigner;
    private final String bucket;
    private final Duration ttl;
    private final boolean configured;

    public S3Signer(S3Presigner presigner, VelaS3Properties properties) {
        this.presigner = presigner;
        this.bucket = properties.getBucket();
        this.ttl = properties.getPresignTtl();
        this.configured = properties.hasCredentials();
    }

    public PresignedUrl signUpload(String key, String contentType) {
        return signUpload(key, new S3PutOptions(contentType, Map.of(), false));
    }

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

    public PresignedUrl signDownload(String key) {
        return signDownload(key, null);
    }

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
