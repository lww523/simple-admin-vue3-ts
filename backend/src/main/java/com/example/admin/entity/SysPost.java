package com.example.admin.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

//岗位表（平铺）
@Data
@TableName("sys_post")
@AllArgsConstructor
@NoArgsConstructor
public class SysPost {

    // 岗位ID
    @TableId(type = IdType.AUTO)
    private Long postId;

    // 岗位名称
    private String postName;

    // 所属部门ID（一个部门下多个岗位）
    private Long deptId;

    // 删除标志：0存在 1删除（逻辑删除，只改这列不真删）
    @TableLogic(value = "0", delval = "1")
    private Integer delFlag;

    // 创建人（自动填充：插入时取当前登录人）
    // mybatis-plus里 打开一个配置 config里的MyMetaObjectHandler 就会在Mybatis-plus的Insert update方法自动填充字段
    // FieldFill.INSERT
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    // 创建时间（自动填充：插入时填当前时间）
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    // 更新人（自动填充：插入/更新都填当前登录人）
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    // 更新时间（自动填充：插入/更新都填当前时间）
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
