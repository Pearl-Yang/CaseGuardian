package com.legal.government.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI/Swagger Configuration
 * API Documentation Configuration for JianGuanJia Legal Platform
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("检管家平台 API")
                        .title("JianGuanJia Legal Platform API")
                        .description("政法事业单位智能法治平台接口文档\n\n" +
                                "## 功能模块\n" +
                                "- **用户认证** - 用户登录、注册、权限管理\n" +
                                "- **案件管理** - 案件创建、查询、状态流转\n" +
                                "- **案件时效** - 案件期限监控、超期预警\n" +
                                "- **考核管理** - 承办人绩效考核、评分统计\n" +
                                "- **文书生成** - 智能文书生成、模板管理\n" +
                                "- **案卡回填** - NLP智能回填、人工校正\n" +
                                "- **AI助手** - 智能问答、案件分析\n" +
                                "- **数据驾驶舱** - 多维度数据统计\n\n" +
                                "## 认证说明\n" +
                                "- 大部分接口需要在请求头中携带认证Token\n" +
                                "- 使用 `/v1/auth/login` 接口获取Token\n" +
                                "- Token格式: `Authorization: Bearer <token>`")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("技术支持")
                                .email("support@jianguanjia.com")
                                .url("https://jianguanjia.com"))
                        .license(new License()
                                .name("专有协议")
                                .url("https://jianguanjia.com/license")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("本地开发环境"),
                        new Server()
                                .url("https://api.jianguanjia.com")
                                .description("生产环境")
                ));
    }
}
