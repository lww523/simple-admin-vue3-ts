package com.example.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//登录请求参数
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginDTO {

    // 账号
    private String userName;

    // 密码
    private String password;

    // 验证码标识（点"获取验证码"后端返回的 uuid，作为 Redis key 的一部分）
    private String uuid;

    // 验证码（用户从后端运行窗口看到的 6 位数字）
    private String code;
}
