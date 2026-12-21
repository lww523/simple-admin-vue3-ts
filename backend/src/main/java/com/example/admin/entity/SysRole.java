package com.example.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

//角色表
@Data
@TableName("sys_role")
@AllArgsConstructor
@NoArgsConstructor
public class SysRole {

    // 角色ID
    @TableId(type = IdType.AUTO)
    private Long roleId;

    // 角色名称
    private String roleName;

    // 所属部门ID（角色=部门 1:1，一个角色只属于一个部门）
    private Long deptId;

    // 创建时间
    private LocalDateTime createTime;
}
