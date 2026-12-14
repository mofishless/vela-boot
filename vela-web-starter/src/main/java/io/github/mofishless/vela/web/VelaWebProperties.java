package io.github.mofishless.vela.web;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * {@code vela-web-starter} 外部化配置属性，前缀为 {@code vela.web}。
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "vela.web")
public class VelaWebProperties {

    /** 是否将 JSON 中的 {@code Long}/{@code long} 全局序列化为字符串以防前端精度丢失，默认开启。 */
    private boolean longToString = true;

    /** 是否自动注册 {@link GlobalExceptionHandler}，默认开启。 */
    private boolean globalExceptionHandler = true;

    /** 跨域（CORS）配置。 */
    private CorsProperties cors = new CorsProperties();

    /** 异步执行器配置。 */
    private AsyncProperties async = new AsyncProperties();

    /**
     * CORS 跨域配置属性。
     */
    @Getter
    @Setter
    public static class CorsProperties {
        /** 是否启用内置 CORS 映射，默认关闭以由业务按需显式开启。 */
        private boolean enabled = false;
        /** 生效路径模式。 */
        private String pathPattern = "/**";
        /** 允许的源模式列表。 */
        private List<String> allowedOriginPatterns = List.of("*");
        /** 允许的 HTTP 方法列表。 */
        private List<String> allowedMethods = List.of("*");
        /** 允许的请求头列表。 */
        private List<String> allowedHeaders = List.of("*");
        /** 暴露给浏览器的响应头列表。 */
        private List<String> exposedHeaders = List.of("Authorization");
        /** 预检请求缓存时间（秒）。 */
        private long maxAge = 3600L;
    }

    /**
     * 异步任务执行器配置属性。
     */
    @Getter
    @Setter
    public static class AsyncProperties {
        /** 是否注册默认异步执行器 {@code velaAsyncExecutor}，默认开启。 */
        private boolean enabled = true;
        /** 是否优先使用 Java 21 虚拟线程执行异步任务，默认开启。 */
        private boolean virtualThreads = true;
        /** 线程名前缀。 */
        private String threadNamePrefix = "vela-async-";
        /** 虚拟线程模式下的并发上限，{@code -1} 表示不限制并发数。 */
        private int concurrencyLimit = -1;
        /** 平台线程池模式下的核心线程数（仅 {@code virtualThreads=false} 生效）。 */
        private int corePoolSize = 2;
        /** 平台线程池模式下的最大线程数（仅 {@code virtualThreads=false} 生效）。 */
        private int maxPoolSize = 4;
        /** 平台线程池模式下的有界队列容量（仅 {@code virtualThreads=false} 生效）。 */
        private int queueCapacity = 200;
    }
}
