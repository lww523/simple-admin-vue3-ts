package com.example.admin.dto;

import lombok.Data;

// 参数 分页查询参数
@Data
public class ConfigPageDTO {

    // 页码（默认1）
    private Integer pageNum = 1;

    // 每页条数（默认10）
    private Integer pageSize = 10;

    // 参数名称（可选，模糊）
    private String configName;

    // 参数键（可选，模糊）
    private String configKey;
}
