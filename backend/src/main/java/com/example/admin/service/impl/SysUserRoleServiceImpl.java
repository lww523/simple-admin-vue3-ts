package com.example.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.admin.entity.SysUserRole;
import com.example.admin.mapper.SysUserRoleMapper;
import com.example.admin.service.SysUserRoleService;
import org.springframework.stereotype.Service;

/**
 * 用户-角色关联表 Service 实现
 */
@Service
public class SysUserRoleServiceImpl extends ServiceImpl<SysUserRoleMapper, SysUserRole> implements SysUserRoleService {
}
