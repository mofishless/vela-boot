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

/**
 * {@code vela-auth-starter} 自动装配类。
 * <p>
 * 自动注册 {@link SessionContextCache}、{@link AuthExceptionHandler}、登录/设备隔离/用户上下文拦截器链，
 * 并在容器存在 {@link RedissonClient} 且引入 {@code sa-token-redisson} 时自动装配分布式会话 DAO。
 */
@AutoConfiguration
@EnableConfigurationProperties(VelaAuthProperties.class)
@ConditionalOnProperty(prefix = "vela.auth", name = "enabled", havingValue = "true", matchIfMissing = true)
public class VelaAuthAutoConfiguration {

    /**
     * 注册会话用户上下文缓存工具。
     *
     * @param properties 认证模块配置属性
     * @return 会话快照缓存操作对象
     */
    @Bean
    @ConditionalOnMissingBean
    public SessionContextCache velaSessionContextCache(VelaAuthProperties properties) {
        return new SessionContextCache(properties.getSessionContextKey());
    }

    /**
     * 注册认证鉴权异常处理器。
     *
     * @return 认证异常处理器实例
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @ConditionalOnClass(RestControllerAdvice.class)
    public AuthExceptionHandler velaAuthExceptionHandler() {
        return new AuthExceptionHandler();
    }

    /**
     * 按顺序注册登录校验、设备隔离与用户上下文拦截器链。
     *
     * @param properties          认证模块配置属性
     * @param sessionContextCache 会话快照缓存工具
     * @param contextUserProvider 可选的回源用户加载扩展点
     * @return Spring MVC 拦截器配置器
     */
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

    /**
     * 可选 Redisson 会话存储自动装配，仅在 classpath 同时存在 Redisson 与 {@code sa-token-redisson} 时激活。
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass({RedissonClient.class, SaTokenDaoForRedisson.class})
    static class RedissonDaoConfiguration {

        /**
         * 注册基于 Redisson 的 {@link SaTokenDao} 实现。
         *
         * @param redissonClient Redisson 客户端
         * @return Redisson 版 SaTokenDao
         */
        @Bean
        @ConditionalOnBean(RedissonClient.class)
        @ConditionalOnMissingBean(SaTokenDao.class)
        public SaTokenDao velaSaTokenDaoForRedisson(RedissonClient redissonClient) {
            return new SaTokenDaoForRedisson(redissonClient);
        }
    }
}
