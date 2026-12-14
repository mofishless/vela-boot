package io.github.mofishless.vela.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.github.mofishless.vela.core.exception.BizException;
import io.github.mofishless.vela.core.exception.DataConflictException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

class VelaWebAutoConfigurationTest {

    private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    JacksonAutoConfiguration.class,
                    VelaWebAutoConfiguration.class
            ));

    @Test
    void serializesLongAsStringExceptAnnotatedCounts() {
        contextRunner.run(context -> {
            ObjectMapper mapper = context.getBean(ObjectMapper.class);
            String json = mapper.writeValueAsString(new SampleDto(9007199254740993L, 42L));

            assertThat(json).contains("\"id\":\"9007199254740993\"");
            assertThat(json).contains("\"totalCount\":42");
        });
    }

    @Test
    void registersGlobalExceptionHandlerAndAsyncExecutorByDefault() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(GlobalExceptionHandler.class);
            assertThat(context).hasBean("velaAsyncExecutor");

            GlobalExceptionHandler handler = context.getBean(GlobalExceptionHandler.class);
            var bizResponse = handler.handleBiz(new BizException("invalid state"));
            var conflictResponse = handler.handleConflict(new DataConflictException("stale version"));

            assertThat(bizResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(bizResponse.getBody()).isNotNull();
            assertThat(bizResponse.getBody().error()).isEqualTo("invalid state");
            assertThat(conflictResponse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        });
    }

    record SampleDto(
            Long id,
            @JsonSerialize(using = JsonCountSerializer.class)
            Long totalCount
    ) {
    }
}
