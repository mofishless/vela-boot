package io.github.mofishless.vela.core.result;

/**
 * 统一 HTTP 接口响应封装。
 *
 * @param success 是否处理成功
 * @param data    业务响应数据，失败或无返回体时为 {@code null}
 * @param error   失败时的错误提示信息，成功时为 {@code null}
 * @param notice  附加的成功提示信息，可为 {@code null}
 * @param warning 不影响主流程结果的告警信息，可为 {@code null}
 * @param <T>     响应数据类型
 */
public record R<T>(boolean success, T data, String error, String notice, String warning) {

    /**
     * 构造携带业务数据的成功响应。
     *
     * @param data 业务数据
     * @param <T>  业务数据类型
     * @return 成功响应对象
     */
    public static <T> R<T> ok(T data) {
        return new R<>(true, data, null, null, null);
    }

    /**
     * 构造携带业务数据与告警提示的成功响应。
     *
     * @param data    业务数据
     * @param warning 不影响主流程结果的告警信息
     * @param <T>     业务数据类型
     * @return 成功响应对象
     */
    public static <T> R<T> ok(T data, String warning) {
        return new R<>(true, data, null, null, warning);
    }

    /**
     * 构造携带业务数据、成功提示与告警信息的成功响应。
     *
     * @param data    业务数据
     * @param notice  附加提示信息
     * @param warning 不影响主流程结果的告警信息
     * @param <T>     业务数据类型
     * @return 成功响应对象
     */
    public static <T> R<T> ok(T data, String notice, String warning) {
        return new R<>(true, data, null, notice, warning);
    }

    /**
     * 构造无业务数据的成功响应。
     *
     * @param <T> 业务数据类型
     * @return 成功响应对象
     */
    public static <T> R<T> ok() {
        return new R<>(true, null, null, null, null);
    }

    /**
     * 构造失败响应。
     *
     * @param message 面向调用方的错误提示信息
     * @param <T>     业务数据类型
     * @return 失败响应对象
     */
    public static <T> R<T> fail(String message) {
        return new R<>(false, null, message, null, null);
    }
}
