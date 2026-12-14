package io.github.mofishless.vela.auth;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * {@code vela-auth-starter} 外部化配置属性，前缀为 {@code vela.auth}。
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "vela.auth")
public class VelaAuthProperties {

    /** 是否启用认证自动装配，默认开启。 */
    private boolean enabled = true;

    /** 是否注册全局登录鉴权拦截器（{@link CorsAwareSaInterceptor}），默认开启。 */
    private boolean loginInterceptorEnabled = true;

    /** 是否注册用户上下文加载拦截器（{@link UserContextInterceptor}），默认开启。 */
    private boolean userContextInterceptorEnabled = true;

    /** 保存在 SaSession 中用于存放 {@code ContextUser} JSON 的键名。 */
    private String sessionContextKey = "vela:context-user";

    /** 全局登录拦截器放行的匿名访问路径列表。 */
    private List<String> excludePaths = new ArrayList<>(List.of(
            "/api/auth/login",
            "/api/public/**",
            "/error",
            "/favicon.ico",
            "/actuator/**"
    ));

    /** 按路径前缀配置的多端设备类型隔离规则列表。 */
    private List<DeviceRule> deviceRules = new ArrayList<>();

    /**
     * 单条多端设备类型校验规则。
     */
    @Getter
    @Setter
    public static class DeviceRule {
        /** 需要校验设备类型的路径模式列表。 */
        private List<String> includePaths = List.of("/**");
        /** 排除校验的路径模式列表。 */
        private List<String> excludePaths = List.of();
        /** 允许访问的 Sa-Token 设备类型列表（如 {@code web}、{@code client}）。 */
        private List<String> allowedDevices = List.of();
        /** 设备类型不匹配时抛出的错误提示。 */
        private String deniedMessage = "当前登录态设备类型不匹配";
    }
}
