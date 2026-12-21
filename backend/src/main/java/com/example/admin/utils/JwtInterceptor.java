package com.example.admin.utils;

import com.example.admin.common.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.concurrent.TimeUnit;

 // 除了登录 别的都要token
 // 解析成功后把 userId 存进 UserHolder，业务代码里直接 UserHolder.getUserId()
 // Redis 白名单：token 必须在 Redis 里才放行（退出登录=删 key=立即失效）；每次请求续期（滑动过期）
@Data
@AllArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    // token 在 Redis 的存活时间
    private static final long TOKEN_TTL_SECONDS = 10000;

    private final StringRedisTemplate stringRedisTemplate;


    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 跨域预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 从请求头拿 token
        String token = request.getHeader("token");
        try {
            Long userId = JwtUtil.getUserId(token);

            //  查 Redis token
            String key = "login:token:" + token;
            if (!stringRedisTemplate.hasKey(key)) {
                return write401(response, "未登录或token已失效");
            }

            //  续期
            stringRedisTemplate.expire(key, TOKEN_TTL_SECONDS, TimeUnit.SECONDS);

            // 存进 UserHolder，当前请求内能拿到当前登录用户Id
            UserHolder.setUserId(userId);
            // 同时存用户名（审计字段 create_by/update_by 自动填充用）
            UserHolder.setUserName(JwtUtil.getUserName(token));
            return true;
        } catch (Exception e) {
            //返回code是401
            //write401是一个封装的函数 最后是Result.error(401, msg)给前端然后 return false
            return write401(response, "未登录或token已过期");
        }
    }

    // 返回业务码 401（HTTP 保持 200，由前端 axios 拦截器统一处理）
    private boolean write401(HttpServletResponse response, String msg) throws Exception {
        response.setStatus(200);
        response.setContentType("application/json;charset=UTF-8");
        ObjectMapper mapper = new ObjectMapper();
        response.getWriter().write(mapper.writeValueAsString(Result.error(401, msg)));
        return false;
    }

     //请求结束（成功或失败都会执行）：清掉 UserHolder
     @Override
     public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
         UserHolder.remove();
     }
}
