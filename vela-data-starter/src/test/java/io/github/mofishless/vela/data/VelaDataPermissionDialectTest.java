package io.github.mofishless.vela.data;

import com.mybatisflex.core.dialect.DbType;
import com.mybatisflex.core.query.CPI;
import com.mybatisflex.core.query.QueryWrapper;
import io.github.mofishless.vela.core.context.ContextUser;
import io.github.mofishless.vela.core.context.DataScope;
import io.github.mofishless.vela.core.context.UserContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class VelaDataPermissionDialectTest {

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    void appendsDataScopeConditionsForConfiguredTables() {
        VelaDataProperties.DataPermissionProperties props = new VelaDataProperties.DataPermissionProperties();
        props.setEnabled(true);
        props.setDbType(DbType.POSTGRE_SQL);
        props.setTables(List.of("sys_order"));
        VelaDataPermissionDialect dialect = new VelaDataPermissionDialect(props);

        UserContext.set(ContextUser.builder()
                .userId(99L)
                .dataScope(new DataScope(false, true, Set.of("0001"), Set.of("0002")))
                .build());

        QueryWrapper query = QueryWrapper.create().select().from("sys_order");
        String sql = dialect.forSelectByQuery(query).toLowerCase();

        assertThat(sql).contains("\"created_by\" = ?");
        assertThat(sql).contains("\"created_org_no\" = ?");
        assertThat(sql).contains("\"created_org_no\" like ?");
        assertThat(CPI.getValueArray(query)).containsExactlyInAnyOrder(99L, "0001", "0002%");
    }

    @Test
    void skipsUnconfiguredTables() {
        VelaDataProperties.DataPermissionProperties props = new VelaDataProperties.DataPermissionProperties();
        props.setEnabled(true);
        props.setTables(List.of("sys_order"));
        VelaDataPermissionDialect dialect = new VelaDataPermissionDialect(props);

        UserContext.set(ContextUser.builder().userId(99L).dataScope(DataScope.none()).build());

        QueryWrapper query = QueryWrapper.create().select().from("sys_config");
        String sql = dialect.forSelectByQuery(query).toLowerCase();

        assertThat(sql).doesNotContain("where");
    }
}
