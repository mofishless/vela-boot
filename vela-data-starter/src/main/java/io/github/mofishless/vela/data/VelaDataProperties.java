package io.github.mofishless.vela.data;

import com.mybatisflex.core.dialect.DbType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * {@code vela-data-starter} 外部化配置属性，前缀为 {@code vela.data}。
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "vela.data")
public class VelaDataProperties {

    /** 方言级行数据权限配置。 */
    private DataPermissionProperties dataPermission = new DataPermissionProperties();

    /**
     * 行级数据权限方言配置属性。
     */
    @Getter
    @Setter
    public static class DataPermissionProperties {
        /** 是否启用方言级数据权限拦截，默认关闭，由业务显式开启。 */
        private boolean enabled = false;
        /** 目标数据库方言类型，默认 PostgreSQL。 */
        private DbType dbType = DbType.POSTGRE_SQL;
        /** 受数据权限控制的表名列表（不区分大小写）。 */
        private List<String> tables = List.of();
        /** 创建人列名称，默认 {@code created_by}。 */
        private String createdByColumn = "created_by";
        /** 创建人所属组织编码列名称，默认 {@code created_org_no}。 */
        private String createdOrgNoColumn = "created_org_no";
        /** 主键列名称，无任何权限时用于拼接恒空条件，默认 {@code id}。 */
        private String idColumn = "id";
    }
}
