package io.github.mofishless.vela.s3;

import software.amazon.awssdk.awscore.exception.AwsServiceException;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;

public class S3Transfer {

    private static final int BUFFER_SIZE = 8192;

    private final S3Client client;
    private final String bucket;
    private final String endpoint;
    private final boolean configured;

    public S3Transfer(S3Client client, VelaS3Properties properties) {
        this.client = client;
        this.bucket = properties.getBucket();
        this.endpoint = properties.getEndpoint();
        this.configured = properties.hasCredentials();
    }

    public S3Object upload(String key, byte[] content, String contentType) {
        if (content == null) {
            throw S3Exception.invalid("上传内容");
        }
        return upload(key, new ByteArrayInputStream(content), content.length, contentType);
    }

    public S3Object upload(String key, InputStream content, long contentLength, String contentType) {
        return upload(key, content, contentLength, new S3PutOptions(contentType, Map.of(), false));
    }

    public S3Object upload(String key, InputStream content, long contentLength, S3PutOptions options) {
        requireConfigured();
        S3Signer.requireKey(key);
        if (content == null || contentLength < 0) {
            throw S3Exception.invalid("上传内容或其长度");
        }
        if (options == null) {
            throw S3Exception.invalid("上传选项");
        }
        if (!S3Validation.contentType(options.contentType())) {
            throw S3Exception.invalid("Content-Type");
        }
        var request = PutObjectRequest.builder().bucket(bucket).key(key);
        if (options.contentType() != null && !options.contentType().isBlank()) {
            request.contentType(options.contentType());
        }
        request.metadata(options.metadata());
        if (options.createOnly()) {
            request.ifNoneMatch("*");
        }
        try {
            var response = client.putObject(request.build(), RequestBody.fromInputStream(content, contentLength));
            return new S3Object(key, response.eTag(), contentLength, blankToNull(options.contentType()), options.metadata());
        } catch (AwsServiceException error) {
            if (S3Exception.isPreconditionFailed(error)) {
                throw S3Exception.preconditionFailed("上传", key);
            }
            throw S3Exception.rejected("上传", key, error);
        } catch (SdkException error) {
            throw S3Exception.unreachable("上传", endpoint, S3Exception.rootCauseType(error));
        } catch (RuntimeException error) {
            throw S3Exception.unexpected("上传", key, error);
        }
    }

    public S3Object download(String key, OutputStream target) throws IOException {
        requireConfigured();
        S3Signer.requireKey(key);
        if (target == null) {
            throw S3Exception.invalid("输出流");
        }
        try (ResponseInputStream<GetObjectResponse> stream =
                     client.getObject(GetObjectRequest.builder().bucket(bucket).key(key).build())) {
            var response = stream.response();
            byte[] buffer = new byte[BUFFER_SIZE];
            int read;
            while (true) {
                try {
                    read = stream.read(buffer);
                } catch (IOException error) {
                    throw S3Exception.unreachable("下载", endpoint, "IOException");
                }
                if (read == -1) {
                    break;
                }
                target.write(buffer, 0, read);
            }
            return new S3Object(key, response.eTag(), response.contentLength(), response.contentType(), response.metadata());
        } catch (NoSuchKeyException error) {
            throw new S3NotFoundException("文件不存在: key=" + key);
        } catch (AwsServiceException error) {
            throw S3Exception.rejected("下载", key, error);
        } catch (SdkException error) {
            throw S3Exception.unreachable("下载", endpoint, S3Exception.rootCauseType(error));
        } catch (S3Exception error) {
            throw error;
        } catch (RuntimeException error) {
            throw S3Exception.unexpected("下载", key, error);
        }
    }

    public S3Object stat(String key) {
        requireConfigured();
        S3Signer.requireKey(key);
        try {
            HeadObjectResponse response =
                    client.headObject(HeadObjectRequest.builder().bucket(bucket).key(key).build());
            return new S3Object(key, response.eTag(), response.contentLength(), response.contentType(), response.metadata());
        } catch (NoSuchKeyException error) {
            throw new S3NotFoundException("文件不存在: key=" + key);
        } catch (AwsServiceException error) {
            throw S3Exception.rejected("读取元数据", key, error);
        } catch (SdkException error) {
            throw S3Exception.unreachable("读取元数据", endpoint, S3Exception.rootCauseType(error));
        } catch (RuntimeException error) {
            throw S3Exception.unexpected("读取元数据", key, error);
        }
    }

    public void delete(String key) {
        requireConfigured();
        S3Signer.requireKey(key);
        try {
            client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(key).build());
        } catch (AwsServiceException error) {
            throw S3Exception.rejected("删除", key, error);
        } catch (SdkException error) {
            throw S3Exception.unreachable("删除", endpoint, S3Exception.rootCauseType(error));
        } catch (RuntimeException error) {
            throw S3Exception.unexpected("删除", key, error);
        }
    }

    private void requireConfigured() {
        if (!configured) {
            throw S3Exception.missingCredentials();
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
