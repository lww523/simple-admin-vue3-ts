package com.example.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.admin.entity.SysMenu;
import com.example.admin.vo.MenuVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

// 菜单权限表 Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    /**
     * 查某用户所有按钮权限（menu_type='F' 的 perms）
     * 三张表连环：用户-角色(sys_user_role) → 角色-菜单(sys_role_menu) → 菜单里取 perms
     * DISTINCT：一个用户多个角色可能重复拿到同一权限，去重
     */
    @Select("SELECT DISTINCT m.perms FROM sys_menu m " +
            "JOIN sys_role_menu rm ON rm.menu_id = m.menu_id " +
            "JOIN sys_user_role ur ON ur.role_id = rm.role_id " +
            "WHERE ur.user_id = #{userId} AND m.menu_type = 'F' AND m.perms IS NOT NULL")
    List<String> selectPermsByUserId(@Param("userId") Long userId);



}
