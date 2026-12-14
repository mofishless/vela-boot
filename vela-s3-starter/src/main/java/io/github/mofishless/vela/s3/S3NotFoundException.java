package io.github.mofishless.vela.s3;

public class S3NotFoundException extends S3Exception {

    public S3NotFoundException(String message) {
        super(message);
    }
}
