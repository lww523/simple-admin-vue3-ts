package com.example.admin.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口按钮权限标注：写在 Controller 方法上
 * 例：@RequiresPermi("file:delete") 表示"这个接口需要 file:delete 权限才能调"
 * PermissionInterceptor 拦截器看到注解 → 校验当前用户有没有这个权限 → 没有返回 403
 */
@Target(ElementType.METHOD)           // 只能标在方法上
@Retention(RetentionPolicy.RUNTIME)   // 运行期保留（拦截器反射能读到）
public @interface RequiresPermi {

    /** 需要的权限标识，如 "file:delete" */
    String value();
}
