package io.github.mofishless.vela.auth;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ConfigurationProperties(prefix = "vela.auth")
public class VelaAuthProperties {

    private boolean enabled = true;

    private boolean loginInterceptorEnabled = true;

    private boolean userContextInterceptorEnabled = true;

    private String sessionContextKey = "vela:context-user";

    private List<String> excludePaths = new ArrayList<>(List.of(
            "/api/auth/login",
            "/api/public/**",
            "/error",
            "/favicon.ico",
            "/actuator/**"
    ));

    private List<DeviceRule> deviceRules = new ArrayList<>();

    @Getter
    @Setter
    public static class DeviceRule {
        private List<String> includePaths = List.of("/**");
        private List<String> excludePaths = List.of();
        private List<String> allowedDevices = List.of();
        private String deniedMessage = "当前登录态设备类型不匹配";
    }
}
