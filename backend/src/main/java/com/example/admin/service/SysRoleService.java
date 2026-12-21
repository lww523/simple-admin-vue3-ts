package com.example.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.admin.dto.RoleDTO;
import com.example.admin.dto.RolePageDTO;
import com.example.admin.entity.SysRole;
import com.example.admin.vo.RoleVO;

import java.util.List;

/**
 * 角色表 Service 接口
 */
public interface SysRoleService extends IService<SysRole> {

    /** 角色列表（下拉框用） */
    List<RoleVO> listAll();

    /** 分页查询 */
    Page<RoleVO> page(RolePageDTO dto);

    /** 角色详情（编辑回显用，带 menuIds） */
    RoleVO getRoleById(Long roleId);

    /** 新增 */
    void add(RoleDTO dto);

    /** 修改 */
    void update(RoleDTO dto);

    /** 删除（连带清理关联表） */
    void delete(Long roleId);
}
