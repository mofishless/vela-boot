package io.github.mofishless.vela.redis;

import io.github.mofishless.vela.core.exception.BizException;

/**
 * 分布式锁获取失败或等待被中断时抛出的异常。
 * <p>
 * 继承自 {@link BizException}，在 Web 场景下会被全局异常处理器直接转换为 HTTP 400 友好提示。
 */
public class LockAcquisitionException extends BizException {

    /**
     * 使用错误描述创建异常。
     *
     * @param message 错误提示信息
     */
    public LockAcquisitionException(String message) {
        super(message);
    }

    /**
     * 使用错误描述与根因创建异常。
     *
     * @param message 错误提示信息
     * @param cause   底层原因异常
     */
    public LockAcquisitionException(String message, Throwable cause) {
        super(message, cause);
    }
}
