package io.github.mofishless.vela.web;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Getter
@Setter
@ConfigurationProperties(prefix = "vela.web")
public class VelaWebProperties {

    private boolean longToString = true;

    private boolean globalExceptionHandler = true;

    private CorsProperties cors = new CorsProperties();

    private AsyncProperties async = new AsyncProperties();

    @Getter
    @Setter
    public static class CorsProperties {
        private boolean enabled = false;
        private String pathPattern = "/**";
        private List<String> allowedOriginPatterns = List.of("*");
        private List<String> allowedMethods = List.of("*");
        private List<String> allowedHeaders = List.of("*");
        private List<String> exposedHeaders = List.of("Authorization");
        private long maxAge = 3600L;
    }

    @Getter
    @Setter
    public static class AsyncProperties {
        private boolean enabled = true;
        private String threadNamePrefix = "vela-async-";
        private int corePoolSize = 2;
        private int maxPoolSize = 4;
        private int queueCapacity = 200;
    }
}
