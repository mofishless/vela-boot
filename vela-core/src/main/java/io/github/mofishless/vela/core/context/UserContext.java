package io.github.mofishless.vela.core.context;

import com.alibaba.ttl.TransmittableThreadLocal;
import io.github.mofishless.vela.core.exception.BizException;

import java.util.Map;

public final class UserContext {

    public static final String WILDCARD_PERMISSION = "*";

    private static final TransmittableThreadLocal<ContextUser> CONTEXT = new TransmittableThreadLocal<>();

    private UserContext() {
    }

    public static void set(ContextUser contextUser) {
        CONTEXT.set(contextUser);
    }

    public static ContextUser get() {
        return CONTEXT.get();
    }

    public static Long getUserId() {
        ContextUser contextUser = CONTEXT.get();
        return contextUser == null ? null : contextUser.getUserId();
    }

    public static long requireUserId() {
        ContextUser contextUser = CONTEXT.get();
        if (contextUser == null || contextUser.getUserId() == null) {
            throw new BizException("登录状态异常，请重新登录");
        }
        return contextUser.getUserId();
    }

    public static String getUsername() {
        ContextUser contextUser = CONTEXT.get();
        return contextUser == null ? null : contextUser.getUsername();
    }

    public static String getNickname() {
        ContextUser contextUser = CONTEXT.get();
        return contextUser == null ? null : contextUser.getNickname();
    }

    public static String getOrgNo() {
        ContextUser contextUser = CONTEXT.get();
        return contextUser == null ? null : contextUser.getOrgNo();
    }

    public static String getAttribute(String key) {
        ContextUser contextUser = CONTEXT.get();
        if (contextUser == null || key == null) {
            return null;
        }
        Map<String, String> attributes = contextUser.getAttributes();
        return attributes == null ? null : attributes.get(key);
    }

    public static boolean hasRole(String roleCode) {
        ContextUser contextUser = CONTEXT.get();
        return contextUser != null
                && contextUser.getRoles() != null
                && roleCode != null
                && contextUser.getRoles().contains(roleCode);
    }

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

    public static boolean hasPermission(String permission) {
        ContextUser contextUser = CONTEXT.get();
        if (contextUser == null || contextUser.getPermissions() == null || permission == null) {
            return false;
        }
        return contextUser.getPermissions().contains(WILDCARD_PERMISSION)
                || contextUser.getPermissions().contains(permission);
    }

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

    public static void clear() {
        CONTEXT.remove();
    }
}
