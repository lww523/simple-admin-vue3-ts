package com.example.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

//用户表
@Data
@TableName("sys_user")
@AllArgsConstructor
@NoArgsConstructor
public class SysUser {

    // 用户ID
    @TableId(type = IdType.AUTO)
    private Long userId;

    // 登录账号
    private String userName;

    // 所属部门ID（和角色解耦，用户自己挂部门；0/NULL=未分配）
    private Long deptId;

    // 密码（BCrypt密文）
    private String password;

    // 创建时间
    private LocalDateTime createTime;
}
