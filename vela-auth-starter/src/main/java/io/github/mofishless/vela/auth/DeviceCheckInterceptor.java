package io.github.mofishless.vela.auth;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.stp.StpUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

/**
 * 多端设备类型隔离拦截器。
 * <p>
 * 校验当前登录 Token 签发时的设备类型（{@link StpUtil#getLoginDeviceType()}）是否在允许集合内，
 * 避免后台 Web 端与桌面/移动端 Token 互相越权调用；同时自动放行 CORS 预检请求。
 */
public class DeviceCheckInterceptor implements HandlerInterceptor {

    private final Set<String> allowedDevices;
    private final String deniedMessage;

    /**
     * 构造设备校验拦截器。
     *
     * @param allowedDevices 允许访问的设备类型集合
     * @param deniedMessage  设备类型不匹配时的错误消息
     */
    public DeviceCheckInterceptor(Set<String> allowedDevices, String deniedMessage) {
        this.allowedDevices = Set.copyOf(allowedDevices);
        this.deniedMessage = deniedMessage;
    }

    /**
     * 校验登录状态及 Token 设备类型，不匹配时抛出 {@link NotLoginException} 交由异常处理器返回 401。
     *
     * @param request  当前 HTTP 请求
     * @param response 当前 HTTP 响应
     * @param handler  目标处理器
     * @return 校验通过返回 {@code true}
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (CorsUtils.isPreFlightRequest(request)) {
            return true;
        }
        StpUtil.checkLogin();
        String device = StpUtil.getLoginDeviceType();
        if (!allowedDevices.contains(device)) {
            throw NotLoginException.newInstance(StpUtil.TYPE, deniedMessage, StpUtil.getTokenValue(), null);
        }
        return true;
    }
}
