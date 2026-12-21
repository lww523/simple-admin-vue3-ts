package com.example.admin.dto;

import lombok.Data;

// 字典数据 分页查询参数
@Data
public class DictDataPageDTO {

    // 归属类型编码（点击跳转带过来，如：user_status）
    private String dictType;

    // 页码（默认1）
    private Integer pageNum = 1;

    // 每页条数（默认10）
    private Integer pageSize = 10;

    // 字典显示值（模糊搜索，如：启用）
    private String dictLabel;
}
