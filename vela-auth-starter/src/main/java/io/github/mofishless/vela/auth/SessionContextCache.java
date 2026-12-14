package io.github.mofishless.vela.auth;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import io.github.mofishless.vela.core.context.ContextUser;

public class SessionContextCache {

    private final String sessionKey;

    public SessionContextCache(String sessionKey) {
        this.sessionKey = sessionKey;
    }

    public void saveCurrent(ContextUser contextUser) {
        if (contextUser == null) {
            return;
        }
        StpUtil.getSession().set(sessionKey, contextUser.serialize());
    }

    public ContextUser getCurrent() {
        SaSession session = StpUtil.getSession(false);
        if (session == null) {
            return null;
        }
        return ContextUser.deserialize(session.getString(sessionKey));
    }

    public ContextUser getByLoginId(Object loginId) {
        SaSession session = StpUtil.getSessionByLoginId(loginId, false);
        if (session == null) {
            return null;
        }
        return ContextUser.deserialize(session.getString(sessionKey));
    }

    public void evictByLoginId(Object loginId) {
        SaSession session = StpUtil.getSessionByLoginId(loginId, false);
        if (session != null) {
            session.delete(sessionKey);
        }
    }
}
