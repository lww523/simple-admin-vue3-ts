package com.example.admin.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger 接口文档配置
 * 访问地址：http://localhost:8080/swagger-ui/index.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        // 文档标题、描述、版本
        Info info = new Info()
                .title("简易后台管理框架接口文档")
                .description("lww123456")
                .version("1.0.0");

        // 全局认证：每个接口都能带 token 请求头（右上角 Authorize 按钮填）
        String schemeName = "tokenHeader";
        SecurityScheme securityScheme = new SecurityScheme()
                .type(SecurityScheme.Type.APIKEY)
                .in(SecurityScheme.In.HEADER)
                .name("token")
                .description("登录成功返回的 token，复制到这里");

        return new OpenAPI()
                .info(info)
                .addSecurityItem(new SecurityRequirement().addList(schemeName))
                .components(new Components().addSecuritySchemes(schemeName, securityScheme));
    }
}
