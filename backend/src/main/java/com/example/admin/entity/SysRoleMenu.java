package com.example.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//角色-菜单关联表（联合主键，无单一主键）
//操作时用 QueryWrapper，不用 selectById 这类方法
@Data
@TableName("sys_role_menu")
@AllArgsConstructor
@NoArgsConstructor
public class SysRoleMenu {
    // 角色ID
    private Long roleId;
    // 菜单ID
    private Long menuId;
}
