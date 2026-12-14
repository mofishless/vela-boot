package io.github.mofishless.vela.s3;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.util.PatternMatchUtils;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * {@code vela-s3-starter} 自动装配类。
 * <p>
 * 当显式开启 {@code vela.s3.enabled=true} 时，使用无额外第三方 HTTP 客户端侵入的
 * {@link UrlConnectionHttpClient} 装配同步 {@link S3Client}、{@link S3Presigner}、
 * {@link S3Transfer} 与 {@link S3Signer}，并在启动时检测 JVM 代理是否会误拦截内网对象存储地址。
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties(VelaS3Properties.class)
@ConditionalOnClass(S3Client.class)
@ConditionalOnProperty(prefix = "vela.s3", name = "enabled", havingValue = "true")
public class VelaS3AutoConfiguration {

    private final VelaS3Properties properties;

    /**
     * 校验结构配置并在凭证缺失或存在 JVM 代理拦截风险时输出启动告警。
     *
     * @param properties S3 配置属性
     */
    public VelaS3AutoConfiguration(VelaS3Properties properties) {
        properties.validate();
        if (!properties.hasCredentials()) {
            log.warn("vela.s3.access-key / secret-key 未配置: S3 上传、下载与预签名操作将会失败");
        }
        for (String proxy : interceptingProxies(URI.create(properties.getEndpoint()))) {
            log.warn("JVM 代理 {}={}:{} 会拦截发往 S3 {} 的请求，请将该地址加入 -D{} 或关闭系统代理",
                    proxy, System.getProperty(proxy), System.getProperty(proxy.replace("Host", "Port"), ""),
                    properties.getEndpoint(), nonProxyHostsOf(proxy));
        }
        this.properties = properties;
    }

    /**
     * 注册同步 {@link S3Client}，底层采用 {@link UrlConnectionHttpClient} 以兼容虚拟线程并避免劫持 Spring {@code RestClient}。
     *
     * @return S3 同步客户端
     */
    @Bean
    @ConditionalOnMissingBean
    public S3Client velaS3Client() {
        return S3Client.builder()
                .endpointOverride(URI.create(properties.getEndpoint()))
                .region(Region.of(properties.getRegion()))
                .credentialsProvider(credentials())
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(properties.isPathStyleAccess())
                        .build())
                .httpClientBuilder(UrlConnectionHttpClient.builder()
                        .connectionTimeout(properties.getConnectTimeout())
                        .socketTimeout(properties.getReadTimeout()))
                .build();
    }

    /**
     * 注册本地预签名器 {@link S3Presigner}，使用 {@code public-endpoint} 生成客户端直连地址。
     *
     * @return S3 预签名器
     */
    @Bean
    @ConditionalOnMissingBean
    public S3Presigner velaS3Presigner() {
        return S3Presigner.builder()
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(properties.isPathStyleAccess())
                        .build())
                .endpointOverride(URI.create(properties.resolvedPublicEndpoint()))
                .region(Region.of(properties.getRegion()))
                .credentialsProvider(credentials())
                .build();
    }

    /**
     * 注册服务端对象传输封装 {@link S3Transfer}。
     *
     * @param s3Client 同步 S3 客户端
     * @return 对象传输客户端
     */
    @Bean
    @ConditionalOnMissingBean
    public S3Transfer velaS3Transfer(S3Client s3Client) {
        return new S3Transfer(s3Client, properties);
    }

    /**
     * 注册预签名地址签发器 {@link S3Signer}。
     *
     * @param s3Presigner 预签名器
     * @return 预签名签发器
     */
    @Bean
    @ConditionalOnMissingBean
    public S3Signer velaS3Signer(S3Presigner s3Presigner) {
        return new S3Signer(s3Presigner, properties);
    }

    /**
     * 注册 S3 Web 异常处理器。
     *
     * @return S3 异常处理器
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @ConditionalOnClass(RestControllerAdvice.class)
    public S3ExceptionHandler velaS3ExceptionHandler() {
        return new S3ExceptionHandler();
    }

    static List<String> interceptingProxies(URI endpoint) {
        String host = endpoint.getHost();
        String schemeProxy = "https".equalsIgnoreCase(endpoint.getScheme()) ? "https.proxyHost" : "http.proxyHost";
        List<String> hits = new ArrayList<>();
        for (String proxy : List.of(schemeProxy, "socksProxyHost")) {
            String proxyHost = System.getProperty(proxy);
            if (proxyHost != null && !proxyHost.isBlank()
                    && !isDirect(host, System.getProperty(nonProxyHostsOf(proxy)))) {
                hits.add(proxy);
            }
        }
        return hits;
    }

    private static String nonProxyHostsOf(String proxy) {
        return "socksProxyHost".equals(proxy) ? "socksNonProxyHosts" : "http.nonProxyHosts";
    }

    private static boolean isDirect(String host, String nonProxyHosts) {
        if (host == null || nonProxyHosts == null) {
            return false;
        }
        String target = host.toLowerCase(Locale.ROOT);
        for (String pattern : nonProxyHosts.split("\\|")) {
            if (!pattern.isBlank()
                    && PatternMatchUtils.simpleMatch(pattern.trim().toLowerCase(Locale.ROOT), target)) {
                return true;
            }
        }
        return false;
    }

    private AwsCredentialsProvider credentials() {
        if (properties.hasCredentials()) {
            return StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(properties.getAccessKey(), properties.getSecretKey()));
        }
        return () -> {
            throw SdkClientException.create("vela.s3 凭证未配置");
        };
    }
}
