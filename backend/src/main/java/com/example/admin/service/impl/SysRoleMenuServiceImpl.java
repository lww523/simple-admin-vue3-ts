package com.example.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.admin.entity.SysRoleMenu;
import com.example.admin.mapper.SysRoleMenuMapper;
import com.example.admin.service.SysRoleMenuService;
import org.springframework.stereotype.Service;

// 角色-菜单关联表 Service 实现

@Service
public class SysRoleMenuServiceImpl extends ServiceImpl<SysRoleMenuMapper, SysRoleMenu> implements SysRoleMenuService {
}
