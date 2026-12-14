package io.github.mofishless.vela.auth;

import cn.dev33.satoken.stp.StpUtil;
import io.github.mofishless.vela.core.context.ContextUser;
import io.github.mofishless.vela.core.context.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 当前登录用户上下文装载与清理拦截器。
 * <p>
 * 请求进入时从 {@link SessionContextCache} 加载身份快照并写入 {@link UserContext}（TTL），
 * 若快照缺失且业务提供了 {@link ContextUserProvider}，则自动回源重建并回写会话；
 * 请求结束时统一清理 {@link UserContext}，防止线程复用导致数据串用。
 */
public class UserContextInterceptor implements HandlerInterceptor {

    private final SessionContextCache sessionContextCache;
    private final ContextUserProvider contextUserProvider;

    /**
     * 构造用户上下文拦截器。
     *
     * @param sessionContextCache 会话快照缓存操作对象
     * @param contextUserProvider 可选的回源加载扩展点，可为 {@code null}
     */
    public UserContextInterceptor(SessionContextCache sessionContextCache, ContextUserProvider contextUserProvider) {
        this.sessionContextCache = sessionContextCache;
        this.contextUserProvider = contextUserProvider;
    }

    /**
     * 请求前置处理：在已登录状态下装载 {@link UserContext}。
     *
     * @param request  当前 HTTP 请求
     * @param response 当前 HTTP 响应
     * @param handler  目标处理器
     * @return 恒返回 {@code true}（仅负责上下文加载，不拦截请求）
     */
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

    /**
     * 请求完成后清理当前线程的 {@link UserContext}。
     *
     * @param request   当前 HTTP 请求
     * @param response  当前 HTTP 响应
     * @param handler   目标处理器
     * @param exception 请求处理过程中抛出的异常，可为 {@code null}
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception exception) {
        UserContext.clear();
    }
}
