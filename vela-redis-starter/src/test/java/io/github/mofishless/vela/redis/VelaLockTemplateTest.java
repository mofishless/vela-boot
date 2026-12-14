package io.github.mofishless.vela.redis;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VelaLockTemplateTest {

    @Mock
    private RedissonClient redissonClient;

    @Mock
    private RLock lock;

    @Test
    void acquiresAndReleasesLockAroundAction() throws Exception {
        when(redissonClient.getLock("order:1")).thenReturn(lock);
        when(lock.tryLock(3000L, TimeUnit.MILLISECONDS)).thenReturn(true);
        when(lock.isHeldByCurrentThread()).thenReturn(true);

        VelaLockTemplate template = new VelaLockTemplate(redissonClient);
        String result = template.execute("order:1", Duration.ofSeconds(3), () -> "done");

        assertThat(result).isEqualTo("done");
        verify(lock).unlock();
    }

    @Test
    void throwsLockAcquisitionExceptionWhenTimeout() throws Exception {
        when(redissonClient.getLock("order:2")).thenReturn(lock);
        when(lock.tryLock(1000L, TimeUnit.MILLISECONDS)).thenReturn(false);

        VelaLockTemplate template = new VelaLockTemplate(redissonClient);

        assertThatThrownBy(() -> template.execute("order:2", Duration.ofSeconds(1), () -> "never"))
                .isInstanceOf(LockAcquisitionException.class);
    }
}
