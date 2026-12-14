package io.github.mofishless.vela.core.context;

import java.util.Set;

/**
 * 行级数据权限范围值对象，表示用户多角色合并后的可见数据范围。
 *
 * @param all           是否可访问全部数据
 * @param includeSelf   是否包含本人创建的数据（按 {@code created_by} 过滤）
 * @param orgNoEquals   精确匹配的组织编码集合（按 {@code created_org_no = ?} 过滤）
 * @param orgNoPrefixes 前缀匹配的组织编码集合（按 {@code created_org_no LIKE 'prefix%'} 过滤）
 */
public record DataScope(
        boolean all,
        boolean includeSelf,
        Set<String> orgNoEquals,
        Set<String> orgNoPrefixes
) {

    /**
     * 紧凑构造器，将集合归一化为非空不可变集合。
     */
    public DataScope {
        orgNoEquals = orgNoEquals == null ? Set.of() : Set.copyOf(orgNoEquals);
        orgNoPrefixes = orgNoPrefixes == null ? Set.of() : Set.copyOf(orgNoPrefixes);
    }

    /**
     * 创建全量可见的数据范围（不做任何数据权限过滤）。
     *
     * @return 全量数据范围
     */
    public static DataScope ofAll() {
        return new DataScope(true, false, Set.of(), Set.of());
    }

    /**
     * 创建空数据范围（无任何授权，查询应返回空集）。
     *
     * @return 空数据范围
     */
    public static DataScope none() {
        return new DataScope(false, false, Set.of(), Set.of());
    }

    /**
     * 创建仅本人数据可见的数据范围。
     *
     * @return 仅本人数据范围
     */
    public static DataScope selfOnly() {
        return new DataScope(false, true, Set.of(), Set.of());
    }

    /**
     * 判断是否存在至少一条具体的可见过滤条件。
     *
     * @return 若存在本人或组织过滤条件则返回 {@code true}，否则返回 {@code false}
     */
    public boolean hasAnyCondition() {
        return includeSelf || !orgNoEquals.isEmpty() || !orgNoPrefixes.isEmpty();
    }
}
