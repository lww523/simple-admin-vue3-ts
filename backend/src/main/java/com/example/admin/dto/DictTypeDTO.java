package com.example.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 字典类型 新增/修改 请求参数
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DictTypeDTO {

    // 类型ID（修改时必传）
    private Long dictId;

    // 类型显示名，如：用户状态
    private String dictName;

    // 类型编码，如：user_status
    private String dictType;

    // 状态（0正常 1停用）
    private Integer status;

}
