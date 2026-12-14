package io.github.mofishless.vela.web;

import io.github.mofishless.vela.core.exception.BizException;
import io.github.mofishless.vela.core.exception.DataConflictException;
import io.github.mofishless.vela.core.result.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * 全局兜底异常处理器，将常见 Web、参数校验与业务异常统一转换为 {@link R} 响应体。
 * <p>
 * 优先级设置为 {@link Ordered#LOWEST_PRECEDENCE}，确保认证、数据访问、对象存储等模块级异常处理器
 * 能够优先匹配特定异常，而不被兜底的 {@link Exception} 处理方法拦截。
 */
@Slf4j
@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
public class GlobalExceptionHandler {

    /**
     * 处理业务异常。
     *
     * @param exception 业务异常
     * @return HTTP 400 及业务错误提示
     */
    @ExceptionHandler(BizException.class)
    public ResponseEntity<R<Void>> handleBiz(BizException exception) {
        log.warn("Business exception: {}", exception.getMessage());
        return ResponseEntity.badRequest().body(R.fail(exception.getMessage()));
    }

    /**
     * 处理数据版本或并发冲突异常。
     *
     * @param exception 数据冲突异常
     * @return HTTP 409 及冲突提示
     */
    @ExceptionHandler(DataConflictException.class)
    public ResponseEntity<R<Void>> handleConflict(DataConflictException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(R.fail(exception.getMessage()));
    }

    /**
     * 处理 Bean Validation 请求体参数校验失败异常。
     *
     * @param exception 参数校验异常
     * @return HTTP 400 及首条字段校验错误信息
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<R<Void>> handleValidation(MethodArgumentNotValidException exception) {
        FieldError fieldError = exception.getBindingResult().getFieldError();
        String message = fieldError == null ? "请求参数不合法" : fieldError.getDefaultMessage();
        return ResponseEntity.badRequest().body(R.fail(message));
    }

    /**
     * 处理 JSON 解析失败或请求体不可读异常。
     *
     * @param exception 消息不可读异常
     * @return HTTP 400 及格式错误提示
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<R<Void>> handleNotReadable(HttpMessageNotReadableException exception) {
        return ResponseEntity.badRequest().body(R.fail("请求体格式错误，请检查 JSON"));
    }

    /**
     * 处理查询参数或路径参数类型转换失败异常。
     *
     * @param exception 参数类型不匹配异常
     * @return HTTP 400 及参数名错误提示
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<R<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        return ResponseEntity.badRequest().body(R.fail("请求参数类型不正确: " + exception.getName()));
    }

    /**
     * 处理不支持的 HTTP 请求方法异常。
     *
     * @param exception 方法不支持异常
     * @return HTTP 405 及错误提示
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<R<Void>> handleMethodNotAllowed(HttpRequestMethodNotSupportedException exception) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(R.fail("请求方法不支持"));
    }

    /**
     * 处理上传文件超出 Servlet Multipart 限制异常。
     *
     * @param exception 文件超限异常
     * @return HTTP 400 及超限提示
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<R<Void>> handleMaxUploadSize(MaxUploadSizeExceededException exception) {
        return ResponseEntity.badRequest().body(R.fail("文件大小超过限制"));
    }

    /**
     * 兜底处理未捕获的系统异常，避免向调用方泄漏堆栈或内部细节。
     *
     * @param exception 未预期异常
     * @return HTTP 500 及通用错误提示
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<R<Void>> handleUnknown(Exception exception) {
        log.error("Unhandled internal server error", exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(R.fail("服务器内部错误，请稍后重试"));
    }
}
