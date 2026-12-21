package com.example.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

 // 角色 新增/修改 请求参数
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoleDTO {

    // 角色ID（修改时必传）
    private Long roleId;

    // 角色名
    private String roleName;

    // 所属部门ID（角色=部门 1:1）
    private Long deptId;

    // 勾选的菜单ID列表（角色权限，修改时传）
    private List<Long> menuIds;
}
