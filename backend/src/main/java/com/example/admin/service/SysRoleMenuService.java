package com.example.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.admin.entity.SysRoleMenu;

/**
 * 角色-菜单关联表 Service 接口
 * 中间表没有单一主键，操作时用 QueryWrapper，不用 getById 这类方法
 */
public interface SysRoleMenuService extends IService<SysRoleMenu> {
}
