package io.github.mofishless.vela.web;

import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

/**
 * 基于 JDK {@link HttpClient} 的 {@link RestClient} 构建工厂。
 * <p>
 * 强制设置连接超时、读取超时并禁用自动重定向（{@link HttpClient.Redirect#NEVER}），
 * 防止外部依赖不可达时无限阻塞线程或因重定向泄漏鉴权请求头。
 */
public final class VelaRestClientFactory {

    private static final Duration DEFAULT_CONNECT_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration DEFAULT_READ_TIMEOUT = Duration.ofSeconds(15);

    private VelaRestClientFactory() {
    }

    /**
     * 使用默认超时（连接 5 秒、读取 15 秒）创建 {@link RestClient.Builder}。
     *
     * @param baseUrl 目标服务基础地址，可为空
     * @return 已配置请求工厂的 {@link RestClient.Builder}
     */
    public static RestClient.Builder builder(String baseUrl) {
        return builder(baseUrl, DEFAULT_CONNECT_TIMEOUT, DEFAULT_READ_TIMEOUT);
    }

    /**
     * 使用指定超时参数创建 {@link RestClient.Builder}。
     *
     * @param baseUrl        目标服务基础地址，可为空
     * @param connectTimeout TCP 连接超时时间
     * @param readTimeout    HTTP 响应读取超时时间
     * @return 已配置请求工厂的 {@link RestClient.Builder}
     */
    public static RestClient.Builder builder(String baseUrl, Duration connectTimeout, Duration readTimeout) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(readTimeout);
        RestClient.Builder builder = RestClient.builder().requestFactory(requestFactory);
        if (baseUrl != null && !baseUrl.isBlank()) {
            builder.baseUrl(baseUrl);
        }
        return builder;
    }
}
