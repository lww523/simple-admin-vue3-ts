package com.example.admin.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

// 菜单 树形返回（管理页树表格 / 角色权限勾选 / 侧边栏共用）
@Data
public class MenuVO {

    private Long menuId;

    private Long parentId;

    // 菜单名
    private String title;

    // 路由地址
    private String path;

    // 前端页面文件地址
    private String component;

    // 菜单类型：M=目录 C=菜单 F=按钮（前端侧边栏过滤 F、指令判权限用）
    private String menuType;

    // 菜单图标组件名（如 User、Setting，前端按名取图标组件）
    private String icon;

    // 权限标识（按钮专用，如 file:upload）
    private String perms;

    // 是否固定页签（0=可关闭，1=固定不能关闭）
    private Integer isFixed;

    // 是否缓存页面（0=不缓存，1=缓存，仅菜单C有效）
    private Integer isCache;

    // 子菜单
    private List<MenuVO> children = new ArrayList<>();
}
