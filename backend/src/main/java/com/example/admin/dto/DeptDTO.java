package com.example.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//部门 新增/修改 请求参数（树形：parentId 0=顶级）
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeptDTO {

    // 部门ID（修改时必传）
    private Long deptId;

    // 部门名称
    private String deptName;

    // 父部门ID（0=顶级，新增时可不传后端默认 0）
    private Long parentId;
}
