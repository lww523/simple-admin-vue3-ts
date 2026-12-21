package com.example.admin.vo;

import lombok.Data;

// 获取验证码接口返回：uuid + code（6 位明文，前端页面上显示给用户照着输）
@Data
public class CaptchaVO {

    // 验证码标识：登录时带上，后端用它从 Redis 里取验证码比对
    private String uuid;

    // 验证码明文（6 位数字）：前端登录页展示用
    private String code;
}
