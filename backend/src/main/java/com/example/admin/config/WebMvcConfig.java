package com.example.admin.config;

import com.example.admin.service.SysMenuService;
import com.example.admin.utils.JwtInterceptor;
import com.example.admin.utils.PermissionInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置：注册拦截器 + 静态资源映射
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    // 文件存储目录（磁盘，自动创建）
    private static final String UPLOAD_DIR = "D:/uploads/";

    @Autowired
    private SysMenuService sysMenuService;

    // Redis：JwtInterceptor 查 token 白名单 + 续期要用
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 顺序很重要：先 JWT（校验登录，把 userId 存进 UserHolder）→ 再权限（拿 userId 查权限）
        registry.addInterceptor(new JwtInterceptor(stringRedisTemplate))
                .addPathPatterns("/**")                   // 拦截所有接口
                .excludePathPatterns("/login", "/error",  // 登录接口放行
                        "/captcha/get",                   // 获取验证码放行
                        "/swagger-ui/**", "/swagger-ui.html",  // Swagger 页面放行
                        "/v3/api-docs/**", "/webjars/**", "/favicon.ico",  // Swagger 的接口数据/静态资源放行
                        "/uploads/**");                   // 文件预览/下载放行（不带 token 直接访问）

        // 按钮权限拦截器：方法上标了 @RequiresPermi 才校验，没标直接放行
        registry.addInterceptor(new PermissionInterceptor(sysMenuService))
                .addPathPatterns("/**");
    }

    // 静态资源映射：/uploads/xxx → D:/uploads/xxx（预览/下载免费送）
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + UPLOAD_DIR);
    }
}
