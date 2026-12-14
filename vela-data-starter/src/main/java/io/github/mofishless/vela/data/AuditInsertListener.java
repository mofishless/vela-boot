package io.github.mofishless.vela.data;

import com.mybatisflex.annotation.AbstractInsertListener;
import io.github.mofishless.vela.core.context.ContextUser;
import io.github.mofishless.vela.core.context.UserContext;

public class AuditInsertListener extends AbstractInsertListener<BaseEntity> {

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
