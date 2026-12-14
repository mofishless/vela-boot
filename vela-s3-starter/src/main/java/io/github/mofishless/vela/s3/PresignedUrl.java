package io.github.mofishless.vela.s3;

import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public record PresignedUrl(URI url, String method, Instant expiresAt, Map<String, String> headers) {

    public PresignedUrl {
        headers = headers == null ? Map.of() : Map.copyOf(headers);
    }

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
