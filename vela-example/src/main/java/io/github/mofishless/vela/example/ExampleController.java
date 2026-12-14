package io.github.mofishless.vela.example;

import cn.dev33.satoken.stp.StpUtil;
import io.github.mofishless.vela.auth.SessionContextCache;
import io.github.mofishless.vela.core.context.ContextUser;
import io.github.mofishless.vela.core.context.UserContext;
import io.github.mofishless.vela.core.result.R;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 参考应用接口，演示登录签发、用户上下文读取、参数校验与响应序列化。
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ExampleController {

    private final SessionContextCache sessionContextCache;
    private final ItemConverter itemConverter;

    /**
     * 模拟登录并写入 {@link ContextUser} 会话快照。
     *
     * @return 签发的 Sa-Token 令牌字符串
     */
    @PostMapping("/auth/login")
    public R<String> login() {
        StpUtil.login(1001L, "web");
        sessionContextCache.saveCurrent(ContextUser.builder()
                .userId(1001L)
                .username("demo")
                .nickname("Demo User")
                .orgNo("0001")
                .roles(List.of("admin"))
                .permissions(List.of("*"))
                .build());
        return R.ok(StpUtil.getTokenValue());
    }

    /**
     * 返回当前登录用户上下文快照。
     *
     * @return 当前用户身份快照
     */
    @GetMapping("/me")
    public R<ContextUser> me() {
        return R.ok(UserContext.get());
    }

    /**
     * 创建示例条目，验证 Bean Validation、MapStruct 转换与 Jackson 序列化规则。
     *
     * @param param 新建条目入参
     * @return 条目响应对象
     */
    @PostMapping("/items")
    public R<ItemResult> createItem(@Valid @RequestBody ItemParam param) {
        return R.ok(itemConverter.toResult(param, 9007199254740993L, 12L));
    }
}
