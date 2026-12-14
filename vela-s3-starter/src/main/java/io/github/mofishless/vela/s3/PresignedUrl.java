package io.github.mofishless.vela.s3;

import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * S3 预签名访问地址封装。
 * <p>
 * {@link #toString()} 故意隐藏查询串中的签名参数，防止临时凭证意外泄漏到日志中。
 *
 * @param url       完整预签名访问地址
 * @param method    HTTP 方法（通常为 {@code PUT} 或 {@code GET}）
 * @param expiresAt 过期时间戳
 * @param headers   客户端发起请求时须原样携带的请求头（键名小写，不含 {@code host} 与 {@code content-length}）
 */
public record PresignedUrl(URI url, String method, Instant expiresAt, Map<String, String> headers) {

    /**
     * 紧凑构造器，将请求头归一化为非空不可变映射。
     */
    public PresignedUrl {
        headers = headers == null ? Map.of() : Map.copyOf(headers);
    }

    /**
     * 返回不含查询串签名的脱敏字符串表示。
     *
     * @return 脱敏摘要
     */
    @Override
    public String toString() {
        return "PresignedUrl[method=" + method + ", path=" + url.getRawPath()
                + ", expiresAt=" + expiresAt + ", headers=" + headers + "]";
    }

    static Map<String, String> headersOf(Map<String, List<String>> allHeaders) {
        Map<String, String> headers = new LinkedHashMap<>();
        allHeaders.forEach((name, values) -> {
            if (name.equalsIgnoreCase("host") || name.equalsIgnoreCase("content-length") || values.isEmpty()) {
                return;
            }
            headers.put(name.toLowerCase(Locale.ROOT), String.join(",", values));
        });
        return headers;
    }
}
