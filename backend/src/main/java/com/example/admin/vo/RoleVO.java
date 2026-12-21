package com.example.admin.vo;

import lombok.Data;

import java.util.List;

// 角色 返回给前端的数据
@Data
public class RoleVO {

    private Long roleId;

    private String roleName;

    // 所属部门ID（角色=部门 1:1）
    private Long deptId;

    // 所属部门名称（列表显示用）
    private String deptName;

    // 菜单ID列表（编辑回显用，列表页不填）
    private List<Long> menuIds;
}
