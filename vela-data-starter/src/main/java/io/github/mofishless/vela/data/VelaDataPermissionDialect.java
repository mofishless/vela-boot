package io.github.mofishless.vela.data;

import com.mybatisflex.core.dialect.DbType;
import com.mybatisflex.core.dialect.KeywordWrap;
import com.mybatisflex.core.dialect.LimitOffsetProcessor;
import com.mybatisflex.core.dialect.OperateType;
import com.mybatisflex.core.dialect.impl.CommonsDialectImpl;
import com.mybatisflex.core.query.CPI;
import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.query.QueryTable;
import com.mybatisflex.core.query.QueryWrapper;
import io.github.mofishless.vela.core.context.ContextUser;
import io.github.mofishless.vela.core.context.DataScope;
import io.github.mofishless.vela.core.context.UserContext;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 基于 MyBatis-Flex 方言扩展的行级数据权限实现。
 * <p>
 * 仅拦截命中 {@code vela.data.data-permission.tables} 的 {@link OperateType#SELECT} 查询，
 * 直接读取 {@link UserContext} 中的 {@link DataScope} 快照并零查库拼接过滤条件；
 * 系统内部无登录上下文查询不追加过滤条件，缺失快照时按无权限拼接恒空条件兜底。
 */
@Slf4j
public class VelaDataPermissionDialect extends CommonsDialectImpl {

    private final Set<String> scopedTables;
    private final String createdByColumn;
    private final String createdOrgNoColumn;
    private final String idColumn;

    /**
     * 根据配置构建数据权限方言实例。
     *
     * @param properties 数据权限方言配置属性
     */
    public VelaDataPermissionDialect(VelaDataProperties.DataPermissionProperties properties) {
        super(resolveKeywordWrap(properties.getDbType()), resolveLimitOffsetProcessor(properties.getDbType()));
        this.scopedTables = properties.getTables() == null
                ? Set.of()
                : properties.getTables().stream()
                .filter(name -> name != null && !name.isBlank())
                .map(name -> name.trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toUnmodifiableSet());
        this.createdByColumn = properties.getCreatedByColumn();
        this.createdOrgNoColumn = properties.getCreatedOrgNoColumn();
        this.idColumn = properties.getIdColumn();
    }

    /**
     * 在 SELECT SQL 构建前按用户数据权限范围追加过滤条件。
     *
     * @param queryWrapper 待构建的查询包装器
     * @param operateType  当前 SQL 操作类型
     */
    @Override
    public void prepareAuth(QueryWrapper queryWrapper, OperateType operateType) {
        if (operateType != OperateType.SELECT || scopedTables.isEmpty()) {
            return;
        }
        ContextUser contextUser = UserContext.get();
        if (contextUser == null) {
            return;
        }
        QueryTable matchedTable = findScopedTable(queryWrapper);
        if (matchedTable == null) {
            return;
        }
        Long userId = contextUser.getUserId();
        DataScope cachedScope = contextUser.getDataScope();
        if (cachedScope == null) {
            log.warn("Missing DataScope snapshot in UserContext, denying access: userId={}", userId);
            cachedScope = DataScope.none();
        }
        final DataScope scope = cachedScope;
        if (scope.all()) {
            return;
        }
        String tableRef = matchedTable.getAlias() != null && !matchedTable.getAlias().isBlank()
                ? matchedTable.getAlias()
                : matchedTable.getName();
        QueryColumn createdBy = new QueryColumn(tableRef, createdByColumn);
        QueryColumn createdOrgNo = new QueryColumn(tableRef, createdOrgNoColumn);
        QueryColumn id = new QueryColumn(tableRef, idColumn);

        queryWrapper.and(condition -> {
            boolean any = false;
            if (scope.includeSelf() && userId != null) {
                condition.or(createdBy.eq(userId));
                any = true;
            }
            for (String orgNo : scope.orgNoEquals()) {
                condition.or(createdOrgNo.eq(orgNo));
                any = true;
            }
            for (String prefix : scope.orgNoPrefixes()) {
                condition.or(createdOrgNo.likeLeft(prefix));
                any = true;
            }
            if (!any) {
                condition.or(id.eq(-1L));
            }
        });
    }

    private QueryTable findScopedTable(QueryWrapper queryWrapper) {
        List<QueryTable> tables = CPI.getQueryTables(queryWrapper);
        if (tables == null || tables.isEmpty()) {
            return null;
        }
        for (QueryTable table : tables) {
            if (table.getName() != null && scopedTables.contains(table.getName().toLowerCase(Locale.ROOT))) {
                return table;
            }
        }
        return null;
    }

    private static KeywordWrap resolveKeywordWrap(DbType dbType) {
        if (dbType == DbType.MYSQL || dbType == DbType.MARIADB) {
            return KeywordWrap.BACK_QUOTE;
        }
        return KeywordWrap.DOUBLE_QUOTATION;
    }

    private static LimitOffsetProcessor resolveLimitOffsetProcessor(DbType dbType) {
        if (dbType == DbType.MYSQL || dbType == DbType.MARIADB) {
            return LimitOffsetProcessor.MYSQL;
        }
        return LimitOffsetProcessor.POSTGRESQL;
    }
}
