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

@AutoConfiguration
@EnableConfigurationProperties(VelaDataProperties.class)
public class VelaDataAutoConfiguration {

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

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @ConditionalOnClass({RestControllerAdvice.class, DuplicateKeyException.class})
    public DataExceptionHandler velaDataExceptionHandler() {
        return new DataExceptionHandler();
    }
}
