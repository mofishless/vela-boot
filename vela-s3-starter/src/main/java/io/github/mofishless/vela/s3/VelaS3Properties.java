package io.github.mofishless.vela.s3;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@Getter
@Setter
@ConfigurationProperties(prefix = "vela.s3")
public class VelaS3Properties {

    private boolean enabled = false;

    private String endpoint = "http://localhost:9000";

    private String publicEndpoint = "";

    private String region = "us-east-1";

    private String accessKey = "";

    private String secretKey = "";

    private String bucket = "default";

    private boolean pathStyleAccess = true;

    private Duration presignTtl = Duration.ofMinutes(15);

    private Duration connectTimeout = Duration.ofSeconds(5);

    private Duration readTimeout = Duration.ofSeconds(30);

    public void validate() {
        if (!S3Validation.httpUrl(endpoint)) {
            throw new S3Exception("S3 配置无效: endpoint 必须是无凭证、查询或片段的 HTTP(S) 地址");
        }
        if (publicEndpoint != null && !publicEndpoint.isBlank() && !S3Validation.httpUrl(publicEndpoint)) {
            throw new S3Exception("S3 配置无效: public-endpoint 为空或为无凭证、查询或片段的 HTTP(S) 地址");
        }
        if (!S3Validation.region(region)) {
            throw new S3Exception("S3 配置无效: region 只能包含小写字母、数字与连字符");
        }
        if (!S3Validation.bucket(bucket)) {
            throw new S3Exception("S3 配置无效: bucket 须为 3-63 位小写字母、数字、点与连字符，且以字母或数字开头结尾");
        }
        if ((accessKey != null && !accessKey.isBlank()) || (secretKey != null && !secretKey.isBlank())) {
            if (!S3Validation.credential(accessKey) || !S3Validation.credential(secretKey)) {
                throw new S3Exception("S3 配置无效: access-key 与 secret-key 必须同时配置，且为不含空白的可见 ASCII 字符");
            }
        }
        if (!S3Validation.presignTtl(presignTtl)) {
            throw new S3Exception("S3 配置无效: presign-ttl 必须是 1 秒到 7 天的整数秒");
        }
        if (!S3Validation.timeout(connectTimeout) || !S3Validation.timeout(readTimeout)) {
            throw new S3Exception("S3 配置无效: 超时必须是正整数毫秒且不超过 2147483647ms");
        }
    }

    public boolean hasCredentials() {
        return accessKey != null && !accessKey.isBlank() && secretKey != null && !secretKey.isBlank();
    }

    public String resolvedPublicEndpoint() {
        return publicEndpoint == null || publicEndpoint.isBlank() ? endpoint : publicEndpoint;
    }

    @Override
    public String toString() {
        return "VelaS3Properties[bucket=" + bucket + ", region=" + region
                + ", accessKey=[REDACTED], secretKey=[REDACTED], endpoint=[REDACTED]]";
    }
}
