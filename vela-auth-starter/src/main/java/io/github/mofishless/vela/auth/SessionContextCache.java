package io.github.mofishless.vela.auth;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import io.github.mofishless.vela.core.context.ContextUser;

/**
 * SaSession 中的 {@link ContextUser} 快照缓存读写工具。
 * <p>
 * 统一以 JSON 字符串载体读写，避免自定义对象经 Redis 序列化往返后退化为无类型 {@code Map}。
 */
public class SessionContextCache {

    private final String sessionKey;

    /**
     * 构造会话快照缓存操作对象。
     *
     * @param sessionKey SaSession 内使用的键名
     */
    public SessionContextCache(String sessionKey) {
        this.sessionKey = sessionKey;
    }

    /**
     * 将身份快照写入当前登录用户的 SaSession。
     *
     * @param contextUser 用户身份快照，为 {@code null} 时忽略
     */
    public void saveCurrent(ContextUser contextUser) {
        if (contextUser == null) {
            return;
        }
        StpUtil.getSession().set(sessionKey, contextUser.serialize());
    }

    /**
     * 从当前登录用户的 SaSession 读取身份快照（不会隐式创建会话）。
     *
     * @return 身份快照；会话不存在或快照缺失时返回 {@code null}
     */
    public ContextUser getCurrent() {
        SaSession session = StpUtil.getSession(false);
        if (session == null) {
            return null;
        }
        return ContextUser.deserialize(session.getString(sessionKey));
    }

    /**
     * 根据登录 ID 从对应 SaSession 读取身份快照，常用于 {@code StpInterface} 权限读取加速。
     *
     * @param loginId Sa-Token 登录 ID
     * @return 身份快照；会话不存在或快照缺失时返回 {@code null}
     */
    public ContextUser getByLoginId(Object loginId) {
        SaSession session = StpUtil.getSessionByLoginId(loginId, false);
        if (session == null) {
            return null;
        }
        return ContextUser.deserialize(session.getString(sessionKey));
    }

    /**
     * 主动清除指定登录 ID 的身份快照，通常在角色、权限或数据范围变更后调用以立即失效旧缓存。
     *
     * @param loginId Sa-Token 登录 ID
     */
    public void evictByLoginId(Object loginId) {
        SaSession session = StpUtil.getSessionByLoginId(loginId, false);
        if (session != null) {
            session.delete(sessionKey);
        }
    }
}
