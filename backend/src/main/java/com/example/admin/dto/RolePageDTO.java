package com.example.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 角色 分页查询参数

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RolePageDTO {

    // 页码，从 1 开始
    private Integer pageNum;

    // 每页条数
    private Integer pageSize;

    // 角色名关键字，可空
    private String roleName;
}
