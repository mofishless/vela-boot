package io.github.mofishless.vela.auth;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.stp.StpUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

public class DeviceCheckInterceptor implements HandlerInterceptor {

    private final Set<String> allowedDevices;
    private final String deniedMessage;

    public DeviceCheckInterceptor(Set<String> allowedDevices, String deniedMessage) {
        this.allowedDevices = Set.copyOf(allowedDevices);
        this.deniedMessage = deniedMessage;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (CorsUtils.isPreFlightRequest(request)) {
            return true;
        }
        StpUtil.checkLogin();
        String device = StpUtil.getLoginDevice();
        if (!allowedDevices.contains(device)) {
            throw NotLoginException.newInstance(StpUtil.TYPE, deniedMessage, StpUtil.getTokenValue(), null);
        }
        return true;
    }
}
