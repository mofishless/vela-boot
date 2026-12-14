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

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ExampleController {

    private final SessionContextCache sessionContextCache;
    private final ItemConverter itemConverter;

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

    @GetMapping("/me")
    public R<ContextUser> me() {
        return R.ok(UserContext.get());
    }

    @PostMapping("/items")
    public R<ItemResult> createItem(@Valid @RequestBody ItemParam param) {
        return R.ok(itemConverter.toResult(param, 9007199254740993L, 12L));
    }
}
