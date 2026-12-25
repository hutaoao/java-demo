package com.hutao.backend.framework.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Knife4j / OpenAPI 文档配置。
 *
 * <p>访问地址：{@code http://localhost:9091/doc.html}。
 * 文档里的接口信息来自 Controller 上的 {@code @Tag} / {@code @Operation} 注解。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Configuration  // Spring：声明配置类
public class Knife4jConfig {

    /**
     * 接口文档基本信息。
     *
     * @return OpenAPI 配置
     */
    @Bean  // Spring：注册为 Bean，Knife4j 读取它来渲染文档
    public OpenAPI customOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("内容管理后台 API")
                .description("first-project 学习项目接口文档")
                .version("0.0.1-SNAPSHOT"));
    }
}
