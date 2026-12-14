package io.github.mofishless.vela.s3;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * {@code vela-s3-starter} 外部化配置属性，前缀为 {@code vela.s3}。
 * <p>
 * 兼容 RustFS、MinIO、AWS S3 等标准 S3 协议对象存储；{@link #toString()} 对密钥与地址做了脱敏。
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "vela.s3")
public class VelaS3Properties {

    /** 是否启用 S3 自动装配，默认关闭。 */
    private boolean enabled = false;

    /** S3 API 服务地址（后端直传与下载使用）。 */
    private String endpoint = "http://localhost:9000";

    /** 预签名 URL 使用的外部可达地址；留空时默认与 {@link #endpoint} 一致。 */
    private String publicEndpoint = "";

    /** SigV4 签名使用的区域标识。 */
    private String region = "us-east-1";

    /** 对象存储 Access Key，建议通过环境变量注入。 */
    private String accessKey = "";

    /** 对象存储 Secret Key，建议通过环境变量注入。 */
    private String secretKey = "";

    /** 默认读写的存储桶名称（须在对象存储侧预先创建）。 */
    private String bucket = "default";

    /** 是否启用路径式寻址（{@code endpoint/bucket/key}）；IP 或自建存储服务通常须开启。 */
    private boolean pathStyleAccess = true;

    /** 预签名 URL 默认有效期，SigV4 协议范围为 1 秒至 7 天。 */
    private Duration presignTtl = Duration.ofMinutes(15);

    /** HTTP 建立连接超时时间。 */
    private Duration connectTimeout = Duration.ofSeconds(5);

    /** 套接字读取超时时间。 */
    private Duration readTimeout = Duration.ofSeconds(30);

    /**
     * 校验结构性配置是否合法；凭证允许在启动期暂缺，在实际调用时再报错。
     *
     * @throws S3Exception 任一配置项不符合约束时抛出
     */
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

    /**
     * 判断是否同时配置了非空的 Access Key 与 Secret Key。
     *
     * @return 凭证完整时返回 {@code true}，否则返回 {@code false}
     */
    public boolean hasCredentials() {
        return accessKey != null && !accessKey.isBlank() && secretKey != null && !secretKey.isBlank();
    }

    /**
     * 解析预签名地址实际使用的主机地址。
     *
     * @return 若配置了 {@code publicEndpoint} 则返回之，否则返回 {@code endpoint}
     */
    public String resolvedPublicEndpoint() {
        return publicEndpoint == null || publicEndpoint.isBlank() ? endpoint : publicEndpoint;
    }

    /**
     * 返回脱敏后的配置描述字符串，避免密钥与地址进入日志。
     *
     * @return 脱敏摘要
     */
    @Override
    public String toString() {
        return "VelaS3Properties[bucket=" + bucket + ", region=" + region
                + ", accessKey=[REDACTED], secretKey=[REDACTED], endpoint=[REDACTED]]";
    }
}
