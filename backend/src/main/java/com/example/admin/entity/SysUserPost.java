package com.example.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 用户-岗位关联表（联合主键，无单一主键）
// 操作时用 QueryWrapper，不用 selectById 这类方法
@Data
@TableName("sys_user_post")
@AllArgsConstructor
@NoArgsConstructor
public class SysUserPost {

    // 用户ID
    private Long userId;

    // 岗位ID
    private Long postId;
}
