package com.example.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 菜单 新增/修改 请求参数
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MenuDTO {

    // 菜单ID（修改时必传）
    private Long menuId;

    // 父菜单ID，0 = 顶级
    private Long parentId;

    // 菜单名
    private String title;

    // 路由地址
    private String path;

    // 前端页面文件地址（目录写 Layout）
    private String component;

    // 菜单类型：M=目录 C=菜单 F=按钮
    private String menuType;

    // 菜单图标组件名（如 User、Setting，前端按名取图标组件）
    private String icon;

    // 权限标识（按钮专用，如 file:upload）
    private String perms;

    // 是否固定页签（0=可关闭，1=固定不能关闭）
    private Integer isFixed;

    // 是否缓存页面（0=不缓存，1=缓存，仅菜单C有效）
    private Integer isCache;
}
