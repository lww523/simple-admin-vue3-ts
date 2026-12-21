package com.example.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.admin.entity.SysUserRole;

/**
 * 用户-角色关联表 Service 接口
 * 中间表没有单一主键，操作时用 QueryWrapper，不用 getById 这类方法
 */
public interface SysUserRoleService extends IService<SysUserRole> {
}
