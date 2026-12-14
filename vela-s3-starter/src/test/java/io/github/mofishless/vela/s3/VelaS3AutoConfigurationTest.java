package io.github.mofishless.vela.s3;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class VelaS3AutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(VelaS3AutoConfiguration.class));

    @Test
    void backsOffByDefaultWhenDisabled() {
        contextRunner.run(context -> {
            assertThat(context).doesNotHaveBean(S3Transfer.class);
            assertThat(context).doesNotHaveBean(S3Signer.class);
        });
    }

    @Test
    void signsPresignedUrlsWhenEnabledWithCredentials() {
        contextRunner
                .withPropertyValues(
                        "vela.s3.enabled=true",
                        "vela.s3.endpoint=http://127.0.0.1:9000",
                        "vela.s3.public-endpoint=https://files.example.com",
                        "vela.s3.bucket=vela-assets",
                        "vela.s3.access-key=test-access",
                        "vela.s3.secret-key=test-secret"
                )
                .run(context -> {
                    S3Signer signer = context.getBean(S3Signer.class);
                    PresignedUrl upload = signer.signUpload("avatars/u1.png", "image/png");
                    PresignedUrl download = signer.signDownload("avatars/u1.png", "测试报告.pdf");

                    assertThat(upload.method()).isEqualTo("PUT");
                    assertThat(upload.url().toString()).startsWith("https://files.example.com/vela-assets/avatars/u1.png");
                    assertThat(upload.toString()).doesNotContain("X-Amz-Signature");
                    assertThat(download.method()).isEqualTo("GET");
                    assertThat(download.url().toString()).contains("response-content-disposition");
                });
    }
}
