package com.example.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 菜单权限表（树形）

@Data
@TableName("sys_menu")
@AllArgsConstructor
@NoArgsConstructor
public class SysMenu {

    // 菜单ID
    @TableId(type = IdType.AUTO)
    private Long menuId;

    // 父菜单ID（0=顶级）
    private Long parentId;

    // 菜单标题（对应路由title）
    private String title;

    // 路由路径
    private String path;

    // 前端组件路径（为空表示是目录）
    private String component;

    // 菜单类型：M=目录 C=菜单 F=按钮
    private String menuType;

    // 菜单图标组件名（如 User、Setting，前端按名取图标组件）
    private String icon;

    // 权限标识（按钮专用，如 file:upload）
    private String perms;

    // 是否固定页签（0=可关闭，1=固定不能关闭）
    private Integer isFixed;

    // 是否缓存页面（0=不缓存，1=缓存，仅菜单C有效；勾选后 keep-alive 保存页面输入值）
    private Integer isCache;
}
