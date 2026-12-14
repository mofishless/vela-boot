package io.github.mofishless.vela.core.context;

import com.alibaba.ttl.threadpool.TtlExecutors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;

class ContextUserTest {

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    void serializeAndDeserializeRoundTrip() {
        ContextUser original = ContextUser.builder()
                .userId(10001L)
                .username("alice")
                .nickname("Alice")
                .orgNo("0001")
                .roles(List.of("admin"))
                .permissions(List.of("*"))
                .dataScope(new DataScope(false, true, Set.of("0001"), Set.of("000100")))
                .attributes(Map.of("email", "alice@example.com"))
                .build();

        String json = original.serialize();
        ContextUser restored = ContextUser.deserialize(json);

        assertThat(restored).isEqualTo(original);
    }

    @Test
    void userContextPropagatesAcrossTtlExecutor() throws Exception {
        ContextUser user = ContextUser.builder()
                .userId(42L)
                .username("bob")
                .orgNo("0002")
                .permissions(List.of("order:read"))
                .attributes(Map.of("tenant", "t1"))
                .build();
        UserContext.set(user);

        ExecutorService rawExecutor = Executors.newSingleThreadExecutor();
        ExecutorService ttlExecutor = TtlExecutors.getTtlExecutorService(rawExecutor);
        try {
            Long capturedId = ttlExecutor.submit(UserContext::getUserId).get();
            String capturedTenant = ttlExecutor.submit(() -> UserContext.getAttribute("tenant")).get();
            boolean permitted = ttlExecutor.submit(() -> UserContext.hasPermission("order:read")).get();

            assertThat(capturedId).isEqualTo(42L);
            assertThat(capturedTenant).isEqualTo("t1");
            assertThat(permitted).isTrue();
        } finally {
            rawExecutor.shutdownNow();
        }
    }
}
