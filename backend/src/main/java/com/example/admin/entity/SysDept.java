package com.example.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 部门表（树形）
@Data
@TableName("sys_dept")
@AllArgsConstructor
@NoArgsConstructor
public class SysDept {

    // 部门ID
    @TableId(type = IdType.AUTO)
    private Long deptId;

    // 部门名称
    private String deptName;

    // 父部门ID（0=顶级，可任意层级）
    private Long parentId;

    // 创建时间
    private LocalDateTime createTime;
}
