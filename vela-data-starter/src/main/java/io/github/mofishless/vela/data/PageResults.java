package io.github.mofishless.vela.data;

import com.mybatisflex.core.paginate.Page;
import io.github.mofishless.vela.core.result.PageResult;

/**
 * MyBatis-Flex {@link Page} 与 {@link PageResult} 转换工具类。
 */
public final class PageResults {

    private PageResults() {
    }

    /**
     * 将 MyBatis-Flex 分页对象转换为统一分页响应对象。
     *
     * @param page MyBatis-Flex 分页结果
     * @param <T>  记录元素类型
     * @return 统一分页响应对象
     */
    public static <T> PageResult<T> of(Page<T> page) {
        return PageResult.of(page.getTotalRow(), page.getPageNumber(), page.getPageSize(), page.getRecords());
    }
}
