package com.example.admin.vo;

import lombok.Data;

// 字典类型 返回（页面左侧列表用）
@Data
public class DictTypeVO {

    private Long dictId;

    private String dictName;

    private String dictType;

    // 状态（0正常 1停用）
    private Integer status;
}
