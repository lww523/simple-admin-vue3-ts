package com.example.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.admin.dto.MenuDTO;
import com.example.admin.entity.SysMenu;
import com.example.admin.vo.MenuVO;

import java.util.List;

/**
 * 菜单权限表 Service 接口
 */
public interface SysMenuService extends IService<SysMenu> {

    /** 菜单树（管理页树表格 / 角色权限勾选共用） */
    List<MenuVO> tree();

    /** 新增 */
    void add(MenuDTO dto);

    /** 修改 */
    void update(MenuDTO dto);

    /** 删除 */
    void delete(Long menuId);

    /** 查某用户的按钮权限集合（拦截器校验接口权限用） */
    List<String> getPermsByUserId(Long userId);


}
