package io.github.mofishless.vela.core.exception;

/**
 * 通用业务异常。
 * <p>
 * 由全局异常处理器统一捕获并映射为 HTTP 400 与友好错误响应，不应携带内部堆栈或敏感信息。
 */
public class BizException extends RuntimeException {

    /**
     * 使用错误描述创建业务异常。
     *
     * @param message 面向调用方的业务错误提示
     */
    public BizException(String message) {
        super(message);
    }

    /**
     * 使用错误描述与根因创建业务异常。
     *
     * @param message 面向调用方的业务错误提示
     * @param cause   底层原因异常
     */
    public BizException(String message, Throwable cause) {
        super(message, cause);
    }
}
