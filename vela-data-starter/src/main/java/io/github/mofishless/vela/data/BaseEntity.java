package io.github.mofishless.vela.data;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 业务实体公共审计基类。
 * <p>
 * 子类继承本类并在 {@code @Table} 上挂载 {@link AuditInsertListener} 与 {@link AuditUpdateListener} 后，
 * 持久化时会自动填充创建人、更新人与创建人所属组织编码。
 */
@Data
public abstract class BaseEntity {

    /** 创建人用户 ID（系统任务无登录上下文时为 {@code null}）。 */
    private Long createdBy;

    /** 最后更新人用户 ID。 */
    private Long updatedBy;

    /** 创建人所属组织编码，用作数据权限归属依据。 */
    private String createdOrgNo;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 最后更新时间。 */
    private LocalDateTime updatedAt;
}
