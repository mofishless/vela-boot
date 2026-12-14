package io.github.mofishless.vela.core.exception;

/**
 * 数据版本或并发状态冲突异常。
 * <p>
 * 由全局异常处理器统一映射为 HTTP 409，提示调用方刷新最新数据后重试。
 */
public class DataConflictException extends RuntimeException {

    /**
     * 使用冲突描述创建异常。
     *
     * @param message 面向调用方的冲突说明
     */
    public DataConflictException(String message) {
        super(message);
    }
}
