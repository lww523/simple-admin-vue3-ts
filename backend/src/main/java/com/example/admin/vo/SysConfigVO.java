package com.example.admin.vo;

import lombok.Data;

import java.time.LocalDateTime;

// 参数 返回VO
@Data
public class SysConfigVO {

    // 参数ID
    private Long configId;

    // 参数名称
    private String configName;

    // 参数键
    private String configKey;

    // 参数值
    private String configValue;

    // 备注
    private String remark;

    // 创建时间
    private LocalDateTime createTime;
}
