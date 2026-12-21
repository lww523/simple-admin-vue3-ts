package com.example.admin.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 全局异常捕获器里要用e.getCode()
@Getter
@AllArgsConstructor
public class BusinessException extends RuntimeException {

    // 业务错误码：固定 500（前端只认 200 成功，其他都弹 msg）
    private final Integer code = 500;

    public BusinessException(String msg) {
        // 把错误信息 给RuntimeException
        super(msg);
    }
}
