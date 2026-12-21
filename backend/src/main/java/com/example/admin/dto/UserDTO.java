package com.example.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


 //用户 新增/修改 请求参数（Controller 接收，Service 再转成实体）
// 前端只能传这些字段，其他字段传了也进不来
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {

    // 用户ID（修改时必传，新增可不传）
    private Long userId;

    // 账号
    private String userName;

    // 所属部门ID（和角色解耦：用户直接挂部门）
    private Long deptId;

    // 密码（新增必传；个人页面改密码时 = 原密码，用于校验）
    private String password;

    // 新密码（个人页面改密码时传：先校验 password(原密码) 通过后存这个）
    private String newPassword;

    // 勾选的角色ID列表（角色=部门，勾角色就是选部门）
    private List<Long> roleIds;

    // 勾选的岗位ID列表（账号可以绑多个岗位）
    private List<Long> postIds;
}
