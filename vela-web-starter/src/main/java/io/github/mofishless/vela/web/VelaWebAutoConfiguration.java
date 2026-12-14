package io.github.mofishless.vela.web;

import com.alibaba.ttl.threadpool.TtlExecutors;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * {@code vela-web-starter} 自动装配类。
 * <p>
 * 提供 Jackson {@code Long -> String} 序列化定制、全局异常处理器、可选 CORS 映射、
 * 默认基于虚拟线程且支持 TTL 上下文透传的异步执行器，以及可按配置开关的定时调度支持。
 */
@AutoConfiguration
@EnableConfigurationProperties(VelaWebProperties.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class VelaWebAutoConfiguration {

    /**
     * 注册全局 {@code Long}/{@code long} 转字符串序列化定制器，避免 JavaScript 超过 {@code 2^53} 时精度丢失。
     *
     * @return Jackson 构建器定制器
     */
    @Bean
    @ConditionalOnProperty(prefix = "vela.web", name = "long-to-string", havingValue = "true", matchIfMissing = true)
    public Jackson2ObjectMapperBuilderCustomizer velaLongToStringCustomizer() {
        return builder -> builder
                .serializerByType(Long.class, ToStringSerializer.instance)
                .serializerByType(Long.TYPE, ToStringSerializer.instance);
    }

    /**
     * 注册全局兜底异常处理器。
     *
     * @return 全局异常处理器实例
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "vela.web", name = "global-exception-handler", havingValue = "true", matchIfMissing = true)
    public GlobalExceptionHandler velaGlobalExceptionHandler() {
        return new GlobalExceptionHandler();
    }

    /**
     * 当显式开启 {@code vela.web.cors.enabled=true} 时注册全局跨域配置。
     *
     * @param properties Web 配置属性
     * @return Spring MVC 配置器
     */
    @Bean
    @ConditionalOnProperty(prefix = "vela.web.cors", name = "enabled", havingValue = "true")
    public WebMvcConfigurer velaCorsConfigurer(VelaWebProperties properties) {
        VelaWebProperties.CorsProperties cors = properties.getCors();
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping(cors.getPathPattern())
                        .allowedOriginPatterns(cors.getAllowedOriginPatterns().toArray(String[]::new))
                        .allowedMethods(cors.getAllowedMethods().toArray(String[]::new))
                        .allowedHeaders(cors.getAllowedHeaders().toArray(String[]::new))
                        .exposedHeaders(cors.getExposedHeaders().toArray(String[]::new))
                        .maxAge(cors.getMaxAge());
            }
        };
    }

    /**
     * 异步执行器配置，经 TTL 包装以自动透传 {@code UserContext}。
     */
    @Configuration(proxyBeanMethods = false)
    @EnableAsync
    @ConditionalOnProperty(prefix = "vela.web.async", name = "enabled", havingValue = "true", matchIfMissing = true)
    static class AsyncConfiguration {

        /**
         * 注册默认异步执行器 {@code velaAsyncExecutor}。
         * <p>
         * 默认启用 Java 21 虚拟线程（{@link SimpleAsyncTaskExecutor#setVirtualThreads(boolean)}）；
         * 当配置 {@code vela.web.async.virtual-threads=false} 时回退到有界平台线程池。
         *
         * @param properties Web 配置属性
         * @return 经 TTL 包装的异步执行器
         */
        @Bean("velaAsyncExecutor")
        @ConditionalOnMissingBean(name = "velaAsyncExecutor")
        public Executor velaAsyncExecutor(VelaWebProperties properties) {
            VelaWebProperties.AsyncProperties async = properties.getAsync();
            if (async.isVirtualThreads()) {
                SimpleAsyncTaskExecutor virtualExecutor = new SimpleAsyncTaskExecutor(async.getThreadNamePrefix());
                virtualExecutor.setVirtualThreads(true);
                if (async.getConcurrencyLimit() > 0) {
                    virtualExecutor.setConcurrencyLimit(async.getConcurrencyLimit());
                }
                return TtlExecutors.getTtlExecutor(virtualExecutor);
            }
            ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
            executor.setThreadNamePrefix(async.getThreadNamePrefix());
            executor.setCorePoolSize(async.getCorePoolSize());
            executor.setMaxPoolSize(async.getMaxPoolSize());
            executor.setQueueCapacity(async.getQueueCapacity());
            executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
            executor.initialize();
            return TtlExecutors.getTtlExecutor(executor);
        }
    }

    /**
     * 可按配置项 {@code vela.scheduling.enabled=true} 开关的定时调度配置。
     */
    @Configuration(proxyBeanMethods = false)
    @EnableScheduling
    @ConditionalOnProperty(prefix = "vela.scheduling", name = "enabled", havingValue = "true")
    static class SchedulingConfiguration {
    }
}
