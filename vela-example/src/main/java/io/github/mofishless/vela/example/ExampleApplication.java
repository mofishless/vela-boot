package io.github.mofishless.vela.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * {@code vela-boot} 最小可运行参考应用入口。
 */
@SpringBootApplication
public class ExampleApplication {

    /**
     * 启动参考应用。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(ExampleApplication.class, args);
    }
}
