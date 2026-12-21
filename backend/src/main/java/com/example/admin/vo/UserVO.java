package com.example.admin.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

// 用户 返回给前端的数据（不带 password，密码永远不出后端）
@Data
public class UserVO {

    // 用户ID
    private Long userId;

    // 账号
    private String userName;

    // 所属部门ID（和角色解耦：用户直接挂部门；编辑回显用）
    private Long deptId;

    // 角色ID列表（编辑回显用）
    private List<Long> roleIds;

    // 部门名称列表（列表页显示：用户自己挂的部门）
    private List<String> deptNames;

    // 岗位ID列表（编辑回显用）
    private List<Long> postIds;

    // 岗位名称列表（列表页显示）
    private List<String> postNames;

    // 创建时间
    private LocalDateTime createTime;
}
