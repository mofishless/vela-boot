package io.github.mofishless.vela.core.context;

import com.alibaba.ttl.TransmittableThreadLocal;
import io.github.mofishless.vela.core.exception.BizException;

import java.util.Map;

/**
 * 基于 {@link TransmittableThreadLocal} 的当前登录用户上下文工具类。
 * <p>
 * 在虚拟线程或经 TTL 包装的线程池执行异步任务时，能够自动将父线程的用户上下文透传至子任务。
 * 请求结束时必须调用 {@link #clear()} 清理，防止线程复用导致上下文串用。
 */
public final class UserContext {

    /** 通配权限标识，命中任意权限校验。 */
    public static final String WILDCARD_PERMISSION = "*";

    private static final TransmittableThreadLocal<ContextUser> CONTEXT = new TransmittableThreadLocal<>();

    private UserContext() {
    }

    /**
     * 设置当前线程的用户上下文快照。
     *
     * @param contextUser 用户身份快照
     */
    public static void set(ContextUser contextUser) {
        CONTEXT.set(contextUser);
    }

    /**
     * 获取当前线程的用户上下文快照。
     *
     * @return 用户身份快照，未登录或未设置时返回 {@code null}
     */
    public static ContextUser get() {
        return CONTEXT.get();
    }

    /**
     * 获取当前登录用户 ID。
     *
     * @return 用户 ID，未登录时返回 {@code null}
     */
    public static Long getUserId() {
        ContextUser contextUser = CONTEXT.get();
        return contextUser == null ? null : contextUser.getUserId();
    }

    /**
     * 获取当前登录用户 ID，若未登录则抛出业务异常。
     *
     * @return 当前登录用户 ID
     * @throws BizException 当前上下文中不存在登录用户时抛出
     */
    public static long requireUserId() {
        ContextUser contextUser = CONTEXT.get();
        if (contextUser == null || contextUser.getUserId() == null) {
            throw new BizException("登录状态异常，请重新登录");
        }
        return contextUser.getUserId();
    }

    /**
     * 获取当前登录用户名。
     *
     * @return 用户名，未登录时返回 {@code null}
     */
    public static String getUsername() {
        ContextUser contextUser = CONTEXT.get();
        return contextUser == null ? null : contextUser.getUsername();
    }

    /**
     * 获取当前登录用户昵称。
     *
     * @return 昵称，未登录时返回 {@code null}
     */
    public static String getNickname() {
        ContextUser contextUser = CONTEXT.get();
        return contextUser == null ? null : contextUser.getNickname();
    }

    /**
     * 获取当前登录用户所属组织编码。
     *
     * @return 组织编码，未登录或无组织时返回 {@code null}
     */
    public static String getOrgNo() {
        ContextUser contextUser = CONTEXT.get();
        return contextUser == null ? null : contextUser.getOrgNo();
    }

    /**
     * 读取当前登录用户的扩展属性。
     *
     * @param key 扩展属性键名
     * @return 对应属性值，不存在或未登录时返回 {@code null}
     */
    public static String getAttribute(String key) {
        ContextUser contextUser = CONTEXT.get();
        if (contextUser == null || key == null) {
            return null;
        }
        Map<String, String> attributes = contextUser.getAttributes();
        return attributes == null ? null : attributes.get(key);
    }

    /**
     * 判断当前登录用户是否拥有指定角色。
     *
     * @param roleCode 角色编码
     * @return 拥有该角色时返回 {@code true}，否则返回 {@code false}
     */
    public static boolean hasRole(String roleCode) {
        ContextUser contextUser = CONTEXT.get();
        return contextUser != null
                && contextUser.getRoles() != null
                && roleCode != null
                && contextUser.getRoles().contains(roleCode);
    }

    /**
     * 判断当前登录用户是否拥有任意一个指定角色。
     *
     * @param roleCodes 角色编码数组
     * @return 至少命中一个角色时返回 {@code true}，否则返回 {@code false}
     */
    public static boolean hasAnyRoles(String... roleCodes) {
        if (roleCodes == null) {
            return false;
        }
        for (String roleCode : roleCodes) {
            if (hasRole(roleCode)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断当前登录用户是否拥有指定权限标识（支持通配权限 {@link #WILDCARD_PERMISSION}）。
     *
     * @param permission 权限标识
     * @return 拥有该权限时返回 {@code true}，否则返回 {@code false}
     */
    public static boolean hasPermission(String permission) {
        ContextUser contextUser = CONTEXT.get();
        if (contextUser == null || contextUser.getPermissions() == null || permission == null) {
            return false;
        }
        return contextUser.getPermissions().contains(WILDCARD_PERMISSION)
                || contextUser.getPermissions().contains(permission);
    }

    /**
     * 判断当前登录用户是否拥有任意一个指定权限标识。
     *
     * @param permissions 权限标识数组
     * @return 至少命中一个权限时返回 {@code true}，否则返回 {@code false}
     */
    public static boolean hasAnyPermissions(String... permissions) {
        if (permissions == null) {
            return false;
        }
        for (String permission : permissions) {
            if (hasPermission(permission)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 清除当前线程的用户上下文。
     */
    public static void clear() {
        CONTEXT.remove();
    }
}
