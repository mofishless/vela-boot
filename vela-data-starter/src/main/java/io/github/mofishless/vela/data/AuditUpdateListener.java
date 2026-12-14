package io.github.mofishless.vela.data;

import com.mybatisflex.annotation.AbstractUpdateListener;
import io.github.mofishless.vela.core.context.UserContext;

/**
 * MyBatis-Flex 更新审计监听器。
 * <p>
 * 在实体执行 UPDATE 前从 {@link UserContext} 自动刷新 {@code updatedBy}，不修改创建人快照字段。
 */
public class AuditUpdateListener extends AbstractUpdateListener<BaseEntity> {

    /**
     * 在更新前刷新最后更新人 ID。
     *
     * @param entity 待更新实体
     */
    @Override
    public void doUpdate(BaseEntity entity) {
        Long userId = UserContext.getUserId();
        if (userId != null) {
            entity.setUpdatedBy(userId);
        }
    }
}
