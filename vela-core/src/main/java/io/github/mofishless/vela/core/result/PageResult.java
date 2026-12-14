package io.github.mofishless.vela.core.result;

import java.util.List;

/**
 * 通用分页查询结果封装。
 * <p>
 * {@code total}、{@code page}、{@code size} 使用 {@code int}，配合全局 {@code Long -> String} 序列化策略，
 * 避免分页计数在 JSON 中被转换为字符串。
 *
 * @param total   总记录数
 * @param page    当前页码（通常从 1 开始）
 * @param size    每页条数
 * @param records 当前页数据列表（不可变拷贝）
 * @param <T>     记录元素类型
 */
public record PageResult<T>(int total, int page, int size, List<T> records) {

    /**
     * 紧凑构造器，保证 {@code records} 始终为非空不可变列表。
     */
    public PageResult {
        records = records == null ? List.of() : List.copyOf(records);
    }

    /**
     * 由 {@code long} 类型分页参数构建分页结果。
     *
     * @param total   总记录数
     * @param page    当前页码
     * @param size    每页条数
     * @param records 当前页数据列表
     * @param <T>     记录元素类型
     * @return 分页结果对象
     * @throws ArithmeticException 当分页数值超出 {@code int} 表示范围时抛出
     */
    public static <T> PageResult<T> of(long total, long page, long size, List<T> records) {
        return new PageResult<>(Math.toIntExact(total), Math.toIntExact(page), Math.toIntExact(size), records);
    }
}
