package io.github.mofishless.vela.auth;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.cors.CorsUtils;

/**
 * 放行 CORS 预检请求的 Sa-Token 登录与注解鉴权拦截器。
 * <p>
 * 浏览器跨源 {@code OPTIONS} 预检请求不携带凭据，若直接执行 {@code StpUtil.checkLogin()} 会返回 401，
 * 导致真实请求在浏览器侧直接失败；本拦截器对预检请求直接放行，由 Spring MVC 处理跨域响应头。
 */
public class CorsAwareSaInterceptor extends SaInterceptor {

    /**
     * 构造默认要求登录且支持 Sa-Token 注解鉴权的拦截器。
     */
    public CorsAwareSaInterceptor() {
        super(handle -> StpUtil.checkLogin());
    }

    /**
     * 放行 CORS 预检请求，其余请求交由父类执行登录与注解鉴权。
     *
     * @param request  当前 HTTP 请求
     * @param response 当前 HTTP 响应
     * @param handler  目标处理器
     * @return 校验通过返回 {@code true}
     * @throws Exception 登录或权限校验失败时抛出 Sa-Token 异常
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (CorsUtils.isPreFlightRequest(request)) {
            return true;
        }
        return super.preHandle(request, response, handler);
    }
}
