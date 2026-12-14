package io.github.mofishless.vela.data;

import com.mybatisflex.core.dialect.DialectFactory;
import com.mybatisflex.spring.boot.MyBatisFlexCustomizer;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * {@code vela-data-starter} 自动装配类。
 * <p>
 * 在开启 {@code vela.data.data-permission.enabled=true} 时向 MyBatis-Flex 注册数据权限方言，
 * 并在 Servlet Web 环境下注册数据访问层异常处理器。
 */
@AutoConfiguration
@EnableConfigurationProperties(VelaDataProperties.class)
public class VelaDataAutoConfiguration {

    /**
     * 注册 MyBatis-Flex 数据权限方言定制器。
     *
     * @param properties 数据模块配置属性
     * @return MyBatis-Flex 定制器
     */
    @Bean
    @ConditionalOnClass(MyBatisFlexCustomizer.class)
    @ConditionalOnProperty(prefix = "vela.data.data-permission", name = "enabled", havingValue = "true")
    @ConditionalOnMissingBean(name = "velaDataPermissionCustomizer")
    public MyBatisFlexCustomizer velaDataPermissionCustomizer(VelaDataProperties properties) {
        VelaDataProperties.DataPermissionProperties dataPermission = properties.getDataPermission();
        return globalConfig -> DialectFactory.registerDialect(
                dataPermission.getDbType(),
                new VelaDataPermissionDialect(dataPermission)
        );
    }

    /**
     * 注册数据访问层异常处理器。
     *
     * @return 数据访问异常处理器
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @ConditionalOnClass({RestControllerAdvice.class, DuplicateKeyException.class})
    public DataExceptionHandler velaDataExceptionHandler() {
        return new DataExceptionHandler();
    }
}
