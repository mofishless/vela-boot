package io.github.mofishless.vela.redis;

import io.github.mofishless.vela.core.exception.BizException;

public class LockAcquisitionException extends BizException {

    public LockAcquisitionException(String message) {
        super(message);
    }

    public LockAcquisitionException(String message, Throwable cause) {
        super(message, cause);
    }
}
