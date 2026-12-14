package io.github.mofishless.vela.auth;

import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.dao.SaTokenDaoForRedisson;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Set;

@AutoConfiguration
@EnableConfigurationProperties(VelaAuthProperties.class)
@ConditionalOnProperty(prefix = "vela.auth", name = "enabled", havingValue = "true", matchIfMissing = true)
public class VelaAuthAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public SessionContextCache velaSessionContextCache(VelaAuthProperties properties) {
        return new SessionContextCache(properties.getSessionContextKey());
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @ConditionalOnClass(RestControllerAdvice.class)
    public AuthExceptionHandler velaAuthExceptionHandler() {
        return new AuthExceptionHandler();
    }

    @Bean
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    public WebMvcConfigurer velaAuthWebMvcConfigurer(
            VelaAuthProperties properties,
            SessionContextCache sessionContextCache,
            ObjectProvider<ContextUserProvider> contextUserProvider) {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                if (properties.isLoginInterceptorEnabled()) {
                    registry.addInterceptor(new CorsAwareSaInterceptor())
                            .addPathPatterns("/**")
                            .excludePathPatterns(properties.getExcludePaths());
                }
                for (VelaAuthProperties.DeviceRule rule : properties.getDeviceRules()) {
                    if (rule.getAllowedDevices() == null || rule.getAllowedDevices().isEmpty()) {
                        continue;
                    }
                    var registration = registry.addInterceptor(
                                    new DeviceCheckInterceptor(Set.copyOf(rule.getAllowedDevices()), rule.getDeniedMessage()))
                            .addPathPatterns(rule.getIncludePaths());
                    if (rule.getExcludePaths() != null && !rule.getExcludePaths().isEmpty()) {
                        registration.excludePathPatterns(rule.getExcludePaths());
                    }
                }
                if (properties.isUserContextInterceptorEnabled()) {
                    registry.addInterceptor(
                                    new UserContextInterceptor(sessionContextCache, contextUserProvider.getIfAvailable()))
                            .addPathPatterns("/**");
                }
            }
        };
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass({RedissonClient.class, SaTokenDaoForRedisson.class})
    static class RedissonDaoConfiguration {

        @Bean
        @ConditionalOnBean(RedissonClient.class)
        @ConditionalOnMissingBean(SaTokenDao.class)
        public SaTokenDao velaSaTokenDaoForRedisson(RedissonClient redissonClient) {
            return new SaTokenDaoForRedisson(redissonClient);
        }
    }
}
