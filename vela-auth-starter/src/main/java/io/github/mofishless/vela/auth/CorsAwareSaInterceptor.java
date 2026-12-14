package io.github.mofishless.vela.auth;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.cors.CorsUtils;

public class CorsAwareSaInterceptor extends SaInterceptor {

    public CorsAwareSaInterceptor() {
        super(handle -> StpUtil.checkLogin());
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (CorsUtils.isPreFlightRequest(request)) {
            return true;
        }
        return super.preHandle(request, response, handler);
    }
}
