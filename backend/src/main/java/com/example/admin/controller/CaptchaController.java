package com.example.admin.controller;

import com.example.admin.common.Result;
import com.example.admin.vo.CaptchaVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

// 登录验证码（简易版）：生成 6 位数字验证码 → 存 Redis 30 秒 → 返回给前端页面显示
// 演示时：点前端"获取验证码"按钮，页面上直接显示 6 位数字，照着输即可
@Slf4j
@Tag(name = "登录验证码")
@RestController
@RequestMapping("/captcha")
public class CaptchaController {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    // 获取验证码：返回 uuid + code（验证码明文返回给前端页面显示）
    @Operation(summary = "获取验证码", description = "生成 6 位数字验证码存 Redis（30 秒过期），接口返回 uuid + code，前端登录页直接显示；登录时带上 uuid+code")
    @GetMapping("/get")
    public Result<CaptchaVO> get() {
        // 生成 6 位随机数字
        String code = String.format("%06d", new Random().nextInt(1000000));

        //  用 uuid 当 Redis key 的一部分：captcha:{uuid} = code
        String uuid = UUID.randomUUID().toString().replace("-", "");

        //  存 Redis：30 秒过期
        stringRedisTemplate.opsForValue().set("captcha:" + uuid, code, 30, TimeUnit.SECONDS);

        // 打印 6 位验证码本身，运行窗口也能看（前端页面也会显示）
        log.info("验证码：{}", code);

        //  uuid + code 都给前端
        CaptchaVO vo = new CaptchaVO();
        vo.setUuid(uuid);
        vo.setCode(code);
        return Result.success(vo);
    }
}
