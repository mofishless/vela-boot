package io.github.mofishless.vela.s3;

import io.github.mofishless.vela.core.result.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 对象存储 Web 异常处理器，将存储侧异常分别映射为 HTTP 404、409 与 502。
 */
@Slf4j
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE + 100)
public class S3ExceptionHandler {

    /**
     * 处理目标对象不存在异常。
     *
     * @param exception 对象不存在异常
     * @return HTTP 404 及统一失败响应
     */
    @ExceptionHandler(S3NotFoundException.class)
    public ResponseEntity<R<Void>> handleNotFound(S3NotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(R.fail("文件不存在或已删除"));
    }

    /**
     * 处理 {@code createOnly} 写入冲突异常。
     *
     * @param exception 前置条件失败异常
     * @return HTTP 409 及统一失败响应
     */
    @ExceptionHandler(S3PreconditionFailedException.class)
    public ResponseEntity<R<Void>> handlePreconditionFailed(S3PreconditionFailedException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(R.fail(exception.getMessage()));
    }

    /**
     * 处理其余对象存储连接或服务端故障异常。
     *
     * @param exception 存储异常
     * @return HTTP 502 及脱敏后的错误提示
     */
    @ExceptionHandler(S3Exception.class)
    public ResponseEntity<R<Void>> handleS3(S3Exception exception) {
        log.warn("S3 error: {}", exception.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(R.fail(exception.getMessage()));
    }
}
