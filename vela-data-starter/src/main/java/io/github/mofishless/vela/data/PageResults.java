package io.github.mofishless.vela.data;

import com.mybatisflex.core.paginate.Page;
import io.github.mofishless.vela.core.result.PageResult;

public final class PageResults {

    private PageResults() {
    }

    public static <T> PageResult<T> of(Page<T> page) {
        return PageResult.of(page.getTotalRow(), page.getPageNumber(), page.getPageSize(), page.getRecords());
    }
}
