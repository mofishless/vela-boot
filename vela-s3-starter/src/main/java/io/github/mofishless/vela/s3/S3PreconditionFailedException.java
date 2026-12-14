package io.github.mofishless.vela.s3;

public final class S3PreconditionFailedException extends S3Exception {

    S3PreconditionFailedException(String message) {
        super(message);
    }
}
