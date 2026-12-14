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

/**
 * 服务端中转对象传输客户端（封装同步 {@link S3Client}）。
 * <p>
 * 提供小文件字节上传、已知长度流式上传、流式下载、元数据探测与幂等删除，并统一完成入参白名单校验与异常脱敏。
 */
public class S3Transfer {

    private static final int BUFFER_SIZE = 8192;

    private final S3Client client;
    private final String bucket;
    private final String endpoint;
    private final boolean configured;

    /**
     * 构造服务端对象传输客户端。
     *
     * @param client     AWS SDK 同步 S3 客户端
     * @param properties S3 配置属性
     */
    public S3Transfer(S3Client client, VelaS3Properties properties) {
        this.client = client;
        this.bucket = properties.getBucket();
        this.endpoint = properties.getEndpoint();
        this.configured = properties.hasCredentials();
    }

    /**
     * 上传内存字节数组。
     *
     * @param key         对象键
     * @param content     文件内容字节数组
     * @param contentType 内容 MIME 类型，可为空
     * @return 上传完成后的对象元数据
     */
    public S3Object upload(String key, byte[] content, String contentType) {
        if (content == null) {
            throw S3Exception.invalid("上传内容");
        }
        return upload(key, new ByteArrayInputStream(content), content.length, contentType);
    }

    /**
     * 流式上传已知字节长度的内容（不将整个内容缓存在内存，调用方负责关闭入参流）。
     *
     * @param key           对象键
     * @param content       输入流
     * @param contentLength 内容总字节数
     * @param contentType   内容 MIME 类型，可为空
     * @return 上传完成后的对象元数据
     */
    public S3Object upload(String key, InputStream content, long contentLength, String contentType) {
        return upload(key, content, contentLength, new S3PutOptions(contentType, Map.of(), false));
    }

    /**
     * 流式上传并附带自定义对象元数据或 {@code createOnly} 写入约束。
     *
     * @param key           对象键
     * @param content       输入流
     * @param contentLength 内容总字节数
     * @param options       上传附加选项
     * @return 上传完成后的对象元数据
     * @throws S3PreconditionFailedException 当开启 {@code createOnly} 且目标对象已存在时抛出
     */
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

    /**
     * 流式下载对象并写出到目标输出流（调用方负责关闭 {@code target}）。
     *
     * @param key    对象键
     * @param target 目标输出流
     * @return 下载对象的元数据
     * @throws IOException         写出 {@code target} 失败时原样抛出
     * @throws S3NotFoundException 目标对象不存在时抛出
     */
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

    /**
     * 读取对象元数据（HEAD 请求），不传输对象内容。
     *
     * @param key 对象键
     * @return 对象元数据
     * @throws S3NotFoundException 目标对象不存在时抛出
     */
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

    /**
     * 幂等删除指定对象（目标对象不存在同样视为成功）。
     *
     * @param key 对象键
     */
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
