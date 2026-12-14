package io.github.mofishless.vela.data;

import com.mybatisflex.annotation.AbstractUpdateListener;
import io.github.mofishless.vela.core.context.UserContext;

public class AuditUpdateListener extends AbstractUpdateListener<BaseEntity> {

    @Override
    public void doUpdate(BaseEntity entity) {
        Long userId = UserContext.getUserId();
        if (userId != null) {
            entity.setUpdatedBy(userId);
        }
    }
}
