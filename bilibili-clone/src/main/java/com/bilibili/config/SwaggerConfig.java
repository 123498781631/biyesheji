package com.bilibili.config;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.oas.annotations.EnableOpenApi;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;

/**
 * Swagger配置类
 */
@Configuration
@EnableOpenApi
public class SwaggerConfig {

    /**
     * 创建API文档配置
     */
    @Bean
    public Docket createRestApi() {
        return new Docket(DocumentationType.OAS_30)
                .apiInfo(apiInfo())
                .select()
                // 扫描所有控制器类
                .apis(RequestHandlerSelectors.basePackage("com.bilibili.controller"))
                .paths(PathSelectors.any())
                .build();
    }

    /**
     * API文档基本信息
     */
    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("Bilibili Clone API文档")
                .description("B站视频平台后端API文档，包含用户、视频、评论、点赞、关注、收藏、观看历史、推荐等功能")
                .contact(new Contact("Bilibili Clone Team", "http://localhost:8081", "admin@example.com"))
                .version("1.0.0")
                .build();
    }
}