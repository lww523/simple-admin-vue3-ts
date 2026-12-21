package com.example.admin.common;

import lombok.Data;


@Data
public class AuthException extends RuntimeException {

    // 登录错误 固定401 给登陆用
    private final Integer code = 401;

    public AuthException(String msg) {
        super(msg);
    }
}
