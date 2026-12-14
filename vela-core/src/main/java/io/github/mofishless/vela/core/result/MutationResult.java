package io.github.mofishless.vela.core.result;

/**
 * 写操作结果封装，用于服务层同时返回主结果及不影响主提交的附带提示或告警。
 *
 * @param data    主操作返回的数据
 * @param notice  附加提示信息，可为 {@code null}
 * @param warning 附带告警信息，可为 {@code null}
 * @param <T>     返回数据类型
 */
public record MutationResult<T>(T data, String notice, String warning) {

    /**
     * 构造包含数据与告警信息的写操作结果。
     *
     * @param data    主操作返回的数据
     * @param warning 附带告警信息
     * @param <T>     返回数据类型
     * @return 写操作结果对象
     */
    public static <T> MutationResult<T> of(T data, String warning) {
        return new MutationResult<>(data, null, warning);
    }

    /**
     * 构造包含数据、提示与告警信息的写操作结果。
     *
     * @param data    主操作返回的数据
     * @param notice  附加提示信息
     * @param warning 附带告警信息
     * @param <T>     返回数据类型
     * @return 写操作结果对象
     */
    public static <T> MutationResult<T> of(T data, String notice, String warning) {
        return new MutationResult<>(data, notice, warning);
    }
}
