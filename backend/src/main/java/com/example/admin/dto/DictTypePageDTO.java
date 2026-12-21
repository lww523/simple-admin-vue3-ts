package com.example.admin.dto;

import lombok.Data;

// 字典类型 分页查询参数
@Data
public class DictTypePageDTO {

    // 页码（默认1）
    private Integer pageNum = 1;

    // 每页条数（默认10）
    private Integer pageSize = 10;

    // 字典名称（模糊搜索）
    private String dictName;

    // 字典类型（模糊搜索）
    private String dictType;

    // 状态（精确匹配 0正常 1停用）
    private Integer status;
}
