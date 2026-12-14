package io.github.mofishless.vela.auth;

import io.github.mofishless.vela.core.context.ContextUser;

@FunctionalInterface
public interface ContextUserProvider {

    ContextUser loadByUserId(long userId);
}
