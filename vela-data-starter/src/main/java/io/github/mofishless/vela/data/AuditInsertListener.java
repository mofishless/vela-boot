package io.github.mofishless.vela.data;

import com.mybatisflex.annotation.AbstractInsertListener;
import io.github.mofishless.vela.core.context.ContextUser;
import io.github.mofishless.vela.core.context.UserContext;

/**
 * MyBatis-Flex 插入审计监听器。
 * <p>
 * 在实体执行 INSERT 前从 {@link UserContext} 自动回填 {@code createdBy}、{@code updatedBy}
 * 与 {@code createdOrgNo}；若字段已有显式值则不覆盖，无登录上下文时保持原值。
 */
public class AuditInsertListener extends AbstractInsertListener<BaseEntity> {

    /**
     * 在插入前填充审计字段。
     *
     * @param entity 待插入实体
     */
    @Override
    public void doInsert(BaseEntity entity) {
        ContextUser contextUser = UserContext.get();
        if (contextUser == null) {
            return;
        }
        Long userId = contextUser.getUserId();
        if (userId != null) {
            if (entity.getCreatedBy() == null) {
                entity.setCreatedBy(userId);
            }
            if (entity.getUpdatedBy() == null) {
                entity.setUpdatedBy(userId);
            }
        }
        String orgNo = contextUser.getOrgNo();
        if (orgNo != null && entity.getCreatedOrgNo() == null) {
            entity.setCreatedOrgNo(orgNo);
        }
    }
}
