package io.github.mofishless.vela.auth;

import cn.dev33.satoken.stp.StpUtil;
import io.github.mofishless.vela.core.context.ContextUser;
import io.github.mofishless.vela.core.context.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

public class UserContextInterceptor implements HandlerInterceptor {

    private final SessionContextCache sessionContextCache;
    private final ContextUserProvider contextUserProvider;

    public UserContextInterceptor(SessionContextCache sessionContextCache, ContextUserProvider contextUserProvider) {
        this.sessionContextCache = sessionContextCache;
        this.contextUserProvider = contextUserProvider;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        try {
            if (!StpUtil.isLogin()) {
                return true;
            }
            ContextUser contextUser = sessionContextCache.getCurrent();
            if ((contextUser == null || contextUser.getUserId() == null) && contextUserProvider != null) {
                contextUser = contextUserProvider.loadByUserId(StpUtil.getLoginIdAsLong());
                if (contextUser != null) {
                    sessionContextCache.saveCurrent(contextUser);
                }
            }
            if (contextUser != null) {
                UserContext.set(contextUser);
            }
        } catch (Exception ignored) {
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception exception) {
        UserContext.clear();
    }
}
