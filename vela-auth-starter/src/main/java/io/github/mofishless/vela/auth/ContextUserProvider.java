package io.github.mofishless.vela.auth;

import io.github.mofishless.vela.core.context.ContextUser;

/**
 * 用户身份快照回源加载扩展点（SPI）。
 * <p>
 * 当 SaSession 中的快照缺失、损坏或因权限变更被主动清理时，{@link UserContextInterceptor}
 * 会调用该接口按用户 ID 重新构建 {@link ContextUser} 并写回会话缓存。
 */
@FunctionalInterface
public interface ContextUserProvider {

    /**
     * 根据用户 ID 回源加载身份与数据权限快照。
     *
     * @param userId 登录用户 ID
     * @return 构建好的身份快照；若账号不存在或不可用返回 {@code null}
     */
    ContextUser loadByUserId(long userId);
}
