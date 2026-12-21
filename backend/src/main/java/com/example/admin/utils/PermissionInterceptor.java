package com.example.admin.utils;

import com.example.admin.annotation.RequiresPermi;
import com.example.admin.common.Result;
import com.example.admin.service.SysMenuService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 按钮权限拦截器：负责"接口级权限校验"
 *
 * 流程（在 JWT 拦截器之后执行，UserHolder 里已有 userId）：
 *   ① 方法上没标 @RequiresPermi → 不需要按钮权限，直接放行（如列表查询）
 *   ② 标了 @RequiresPermi("file:delete") → 查当前用户所有按钮权限
 *   ③ 权限里有 file:delete → 放行；没有 → 返回 403 拒绝
 *
 * 这就是"后端权限管理"：即使绕过前端直接调接口，没权限一样被拦
 */
@Data
@AllArgsConstructor

public class PermissionInterceptor implements HandlerInterceptor {

    ///因为没有被spring管理所以不能用@Autowired注入sysMenuService 要靠有参构造 利用外面new 传进来
    private final SysMenuService sysMenuService;

//    public PermissionInterceptor(SysMenuService sysMenuService) {
//        this.sysMenuService = sysMenuService;
//    }

    @Override
    // handler 是目标处理器
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 跨域预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 静态资源 / 非 Controller 方法：没有注解可读，放行
        // 当前请求是不是要交给 Controller 方法处理
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        // 把object类型的handler转换成 HandlerMethod 类型
        //把“目标处理器”确认成“Controller 方法 (HandlerMethod)强转 HandlerMethod就是指向要执行的controller层方法的差不多意思
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        // 方法上没标 @RequiresPermi → 这个接口不需要按钮权限，放行

        //getMethodAnnotation()找这个controller方法上的指代注解 看方法上有没有@RequiresPermi
        //如果有这个指定注解  requiresPermi就有值
        RequiresPermi requiresPermi = handlerMethod.getMethodAnnotation(RequiresPermi.class);

        // 如果controller层里的方法没有关键字说明不是权限内的 直接放行直接走
        if (requiresPermi == null) {
            return true;
        }

        // 标了注解：查当前用户的所有按钮权限，看有没有注解要求的那个
        Long userId = UserHolder.getUserId();
        // 超管放行：admin 是 userId=1，拥有全部权限
        if (userId != null && userId == 1L) {
            return true;
        }

        // 那当前userId 去查menu表里权限 perms是完整的
        //通过mapper层的多表联查 查到该角色加入的按钮权限
        List<String> perms = sysMenuService.getPermsByUserId(userId);
        // 拿controller方法上的关键字的值
        String need = requiresPermi.value();
        // 看在不在这个角色的按钮权限里
        if (perms != null && perms.contains(need)) {
            return true;
        }

        // 没有权限：返回 403（业务码），前端拦截器会弹"没有权限执行该操作"
        response.setStatus(200);
        response.setContentType("application/json;charset=UTF-8");
        ObjectMapper mapper = new ObjectMapper();
        response.getWriter().write(mapper.writeValueAsString(Result.error(403, "没有权限执行该操作")));
        return false;
    }
}
