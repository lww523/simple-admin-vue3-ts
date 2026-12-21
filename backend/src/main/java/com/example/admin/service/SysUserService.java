package com.example.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.admin.dto.LoginDTO;
import com.example.admin.dto.UserDTO;
import com.example.admin.dto.UserPageDTO;
import com.example.admin.entity.SysUser;
import com.example.admin.vo.LoginVO;
import com.example.admin.vo.MenuVO;
import com.example.admin.vo.UserVO;

import java.util.List;

/**
 * 用户表 Service 接口
 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 登录：账号密码校验通过后生成 token，并写入 Redis（滑动过期）
     */
    LoginVO login(LoginDTO dto);

    /**
     * 退出登录：删掉 Redis 里的 token，立即失效
     */
    void logout(String token);

    /** 分页查询（返回 VO，不带密码） */
    Page<UserVO> page(UserPageDTO dto);

    /** 用户详情（编辑回显用，带 roleIds） */
    UserVO getUserById(Long userId);

    /** 当前登录用户的个人信息（个人页面：账号+角色+岗位，带 roleIds/postIds） */
    UserVO getProfile();

    /** 个人资料保存：只允许改自己（账号/密码），角色岗位不可改 */
    void updateProfile(UserDTO dto);

    /** 管理员重置指定用户密码为 123456 */
    void resetPassword(Long userId);

    /** 当前登录用户的菜单树（前端侧边栏用） */
    List<MenuVO> getUserMenus();

    /** 新增 */
    void add(UserDTO dto);

    /** 修改 */
    void update(UserDTO dto);

    /** 删除 */
    void delete(Long userId);
}
