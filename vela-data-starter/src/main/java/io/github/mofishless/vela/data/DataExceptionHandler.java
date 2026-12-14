package io.github.mofishless.vela.data;

import io.github.mofishless.vela.core.result.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 数据访问层 Web 异常处理器，将数据库唯一键冲突转换为友好的 HTTP 400 响应。
 */
@Slf4j
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE + 100)
public class DataExceptionHandler {

    /**
     * 处理数据库唯一索引冲突异常。
     *
     * @param exception 唯一键冲突异常
     * @return HTTP 400 及唯一键冲突提示
     */
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<R<Void>> handleDuplicateKey(DuplicateKeyException exception) {
        log.warn("Duplicate key violation: {}", exception.getMessage());
        return ResponseEntity.badRequest().body(R.fail("数据已存在，请检查唯一字段"));
    }
}
