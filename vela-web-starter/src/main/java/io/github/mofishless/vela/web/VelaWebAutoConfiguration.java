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
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@AutoConfiguration
@EnableConfigurationProperties(VelaWebProperties.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class VelaWebAutoConfiguration {

    @Bean
    @ConditionalOnProperty(prefix = "vela.web", name = "long-to-string", havingValue = "true", matchIfMissing = true)
    public Jackson2ObjectMapperBuilderCustomizer velaLongToStringCustomizer() {
        return builder -> builder
                .serializerByType(Long.class, ToStringSerializer.instance)
                .serializerByType(Long.TYPE, ToStringSerializer.instance);
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "vela.web", name = "global-exception-handler", havingValue = "true", matchIfMissing = true)
    public GlobalExceptionHandler velaGlobalExceptionHandler() {
        return new GlobalExceptionHandler();
    }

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

    @Configuration(proxyBeanMethods = false)
    @EnableAsync
    @ConditionalOnProperty(prefix = "vela.web.async", name = "enabled", havingValue = "true", matchIfMissing = true)
    static class AsyncConfiguration {

        @Bean("velaAsyncExecutor")
        @ConditionalOnMissingBean(name = "velaAsyncExecutor")
        public Executor velaAsyncExecutor(VelaWebProperties properties) {
            VelaWebProperties.AsyncProperties async = properties.getAsync();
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

    @Configuration(proxyBeanMethods = false)
    @EnableScheduling
    @ConditionalOnProperty(prefix = "vela.scheduling", name = "enabled", havingValue = "true")
    static class SchedulingConfiguration {
    }
}
