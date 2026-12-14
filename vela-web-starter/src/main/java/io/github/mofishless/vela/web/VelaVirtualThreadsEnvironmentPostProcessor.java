package io.github.mofishless.vela.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.util.Map;

/**
 * 默认开启 Java 21 虚拟线程的环境后置处理器。
 * <p>
 * 将 {@code spring.threads.virtual.enabled=true} 以最低优先级追加到 Spring {@link ConfigurableEnvironment}，
 * 使内置 Servlet 容器（Tomcat 等）、Spring 异步与调度执行器默认运行在虚拟线程上。
 * 业务应用仍可通过 {@code application.yml}、环境变量 {@code SPRING_THREADS_VIRTUAL_ENABLED=false}
 * 或命令行参数随时覆盖关闭。
 */
public class VelaVirtualThreadsEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    /** 默认属性源名称。 */
    public static final String PROPERTY_SOURCE_NAME = "velaDefaultVirtualThreads";

    /** Spring Boot 虚拟线程总开关配置键。 */
    public static final String VIRTUAL_THREADS_PROPERTY = "spring.threads.virtual.enabled";

    /**
     * 在环境准备阶段以最低优先级注入默认虚拟线程配置。
     *
     * @param environment 当前应用环境
     * @param application 当前 Spring 应用实例
     */
    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        if (!environment.getPropertySources().contains(PROPERTY_SOURCE_NAME)) {
            environment.getPropertySources().addLast(
                    new MapPropertySource(PROPERTY_SOURCE_NAME, Map.of(VIRTUAL_THREADS_PROPERTY, Boolean.TRUE))
            );
        }
    }

    /**
     * 返回最低优先级，确保不干扰高优先级配置源加载。
     *
     * @return {@link Ordered#LOWEST_PRECEDENCE}
     */
    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
