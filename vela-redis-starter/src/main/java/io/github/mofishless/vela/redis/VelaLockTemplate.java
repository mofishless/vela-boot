package io.github.mofishless.vela.redis;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.ClassUtils;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public class VelaLockTemplate {

    private static final boolean SPRING_TX_PRESENT = ClassUtils.isPresent(
            "org.springframework.transaction.support.TransactionSynchronizationManager",
            VelaLockTemplate.class.getClassLoader()
    );

    private final RedissonClient redissonClient;

    public VelaLockTemplate(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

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
