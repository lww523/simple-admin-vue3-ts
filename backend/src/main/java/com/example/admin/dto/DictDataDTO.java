package com.example.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 字典数据 新增/修改 请求参数
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DictDataDTO {

    // 数据ID（修改时必传）
    private Long dictDataId;

    // 归属类型编码（如：user_status）
    private String dictType;

    // 显示值，如：启用
    private String dictLabel;

    // 存储值，如：1
    private String dictValue;

    // 排序（小的在前）
    private Integer sort;
}
