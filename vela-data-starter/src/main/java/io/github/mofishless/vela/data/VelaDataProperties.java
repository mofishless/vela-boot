package io.github.mofishless.vela.data;

import com.mybatisflex.core.dialect.DbType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Getter
@Setter
@ConfigurationProperties(prefix = "vela.data")
public class VelaDataProperties {

    private DataPermissionProperties dataPermission = new DataPermissionProperties();

    @Getter
    @Setter
    public static class DataPermissionProperties {
        private boolean enabled = false;
        private DbType dbType = DbType.POSTGRE_SQL;
        private List<String> tables = List.of();
        private String createdByColumn = "created_by";
        private String createdOrgNoColumn = "created_org_no";
        private String idColumn = "id";
    }
}
