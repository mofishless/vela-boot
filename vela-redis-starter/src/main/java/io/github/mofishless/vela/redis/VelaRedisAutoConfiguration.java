package io.github.mofishless.vela.redis;

import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * {@code vela-redis-starter} 自动装配类。
 * <p>
 * 当容器中存在 {@link RedissonClient} 时自动注册 {@link VelaLockTemplate}。
 */
@AutoConfiguration
@ConditionalOnClass(RedissonClient.class)
public class VelaRedisAutoConfiguration {

    /**
     * 注册事务感知分布式锁模板。
     *
     * @param redissonClient Redisson 客户端
     * @return 分布式锁模板实例
     */
    @Bean
    @ConditionalOnBean(RedissonClient.class)
    @ConditionalOnMissingBean
    public VelaLockTemplate velaLockTemplate(RedissonClient redissonClient) {
        return new VelaLockTemplate(redissonClient);
    }
}
