package io.github.mofishless.vela.s3;

import io.github.mofishless.vela.core.result.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE + 100)
public class S3ExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(S3ExceptionHandler.class);

    @ExceptionHandler(S3NotFoundException.class)
    public ResponseEntity<R<Void>> handleNotFound(S3NotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(R.fail("文件不存在或已删除"));
    }

    @ExceptionHandler(S3PreconditionFailedException.class)
    public ResponseEntity<R<Void>> handlePreconditionFailed(S3PreconditionFailedException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(R.fail(exception.getMessage()));
    }

    @ExceptionHandler(S3Exception.class)
    public ResponseEntity<R<Void>> handleS3(S3Exception exception) {
        log.warn("S3 error: {}", exception.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(R.fail(exception.getMessage()));
    }
}
