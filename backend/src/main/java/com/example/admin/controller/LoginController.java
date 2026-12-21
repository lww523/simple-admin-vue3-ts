package com.example.admin.controller;

import com.example.admin.common.Result;
import com.example.admin.dto.LoginDTO;
import com.example.admin.service.SysUserService;
import com.example.admin.vo.LoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;


 //登录接口
@Tag(name = "登录")
@RestController
public class LoginController {

    @Autowired
    private SysUserService sysUserService;

    @Operation(summary = "登录", description = "先调 /captcha/get 拿 uuid，验证码看后端运行窗口，登录失败返回 401 由前端跳登录页")
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginDTO dto) {
        return Result.success(sysUserService.login(dto));
    }

    @Operation(summary = "退出登录", description = "删掉 Redis 里的 token，立即失效")
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        sysUserService.logout(request.getHeader("token"));
        return Result.success();
    }

}
