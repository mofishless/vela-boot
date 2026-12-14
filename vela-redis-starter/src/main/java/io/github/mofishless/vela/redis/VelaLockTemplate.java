package io.github.mofishless.vela.redis;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.ClassUtils;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 基于 Redisson 的事务感知分布式锁模板。
 * <p>
 * 特性：
 * <ul>
 *   <li>不显式指定 {@code leaseTime}，由 Redisson Watchdog 自动续期，防止长耗时操作提前丢锁；</li>
 *   <li>若当前处于活跃 Spring 事务中，自动延迟到事务 {@code afterCompletion} 阶段再释放锁，
 *       避免“锁已释放但数据库事务尚未提交”导致的并发脏读。</li>
 * </ul>
 */
public class VelaLockTemplate {

    private static final boolean SPRING_TX_PRESENT = ClassUtils.isPresent(
            "org.springframework.transaction.support.TransactionSynchronizationManager",
            VelaLockTemplate.class.getClassLoader()
    );

    private final RedissonClient redissonClient;

    /**
     * 构造分布式锁模板。
     *
     * @param redissonClient Redisson 客户端
     */
    public VelaLockTemplate(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

    /**
     * 在分布式锁保护下执行带返回值的业务逻辑。
     *
     * @param lockKey  分布式锁键名
     * @param waitTime 获取锁的最大等待时间
     * @param action   加锁后执行的业务逻辑
     * @param <T>      返回值类型
     * @return 业务逻辑执行结果
     * @throws LockAcquisitionException 等待超时或线程被中断导致加锁失败时抛出
     */
    public <T> T execute(String lockKey, Duration waitTime, Supplier<T> action) {
        RLock lock = redissonClient.getLock(lockKey);
        try {
            if (!lock.tryLock(waitTime.toMillis(), TimeUnit.MILLISECONDS)) {
                throw new LockAcquisitionException("操作正在处理中，请稍后重试");
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new LockAcquisitionException("获取分布式锁被中断", interrupted);
        }

        boolean deferred = SPRING_TX_PRESENT && deferUnlockUntilTransactionCompletion(lock);
        try {
            return action.get();
        } finally {
            if (!deferred) {
                unlockSafely(lock);
            }
        }
    }

    /**
     * 在分布式锁保护下执行无返回值的业务逻辑。
     *
     * @param lockKey  分布式锁键名
     * @param waitTime 获取锁的最大等待时间
     * @param action   加锁后执行的业务逻辑
     * @throws LockAcquisitionException 等待超时或线程被中断导致加锁失败时抛出
     */
    public void run(String lockKey, Duration waitTime, Runnable action) {
        execute(lockKey, waitTime, () -> {
            action.run();
            return null;
        });
    }

    private boolean deferUnlockUntilTransactionCompletion(RLock lock) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()
                || !TransactionSynchronizationManager.isActualTransactionActive()) {
            return false;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                unlockSafely(lock);
            }
        });
        return true;
    }

    private void unlockSafely(RLock lock) {
        if (lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }
}
