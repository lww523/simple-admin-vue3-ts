package com.example.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.admin.annotation.RequiresPermi;
import com.example.admin.common.Result;
import com.example.admin.dto.UserDTO;
import com.example.admin.dto.UserPageDTO;
import com.example.admin.service.SysUserService;
import com.example.admin.vo.MenuVO;
import com.example.admin.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 用户管理：Controller 只接收 DTO / 路径参数，逻辑全在 Service
@Tag(name = "用户管理")
@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private SysUserService sysUserService;

    @Operation(summary = "用户分页列表", description = "按部门/账号/手机号可选筛选，管理员看全部，普通用户看自己部门")
    @GetMapping("/page")
    //返回当前页数据 mybatis-plus的page类返回值
    public Result<Page<UserVO>> getUserPage(UserPageDTO dto) {
        return Result.success(sysUserService.page(dto));
    }

    // 当前登录用户的菜单树（前端侧边栏用）
    @Operation(summary = "当前登录用户的菜单树", description = "前端侧边栏用，按角色返回菜单/按钮树")
    @GetMapping("/menus")
    public Result<List<MenuVO>> getUserMenus() {
        return Result.success(sysUserService.getUserMenus());
    }

    @Operation(summary = "用户详情", description = "编辑回显用，带 roleIds/postIds")
    @GetMapping("/{userId}")
    public Result<UserVO> getUserById(@PathVariable Long userId) {
        return Result.success(sysUserService.getUserById(userId));
    }

    // 当前登录用户个人信息（个人页面）：账号+角色+岗位
    @Operation(summary = "当前登录用户个人信息", description = "个人页面：账号+角色+岗位")
    @GetMapping("/profile")
    public Result<UserVO> getProfile() {
        return Result.success(sysUserService.getProfile());
    }

    // 个人资料保存：只能改自己（账号/密码），后端校验 userId == 当前登录用户
    @Operation(summary = "保存个人信息", description = "只能改自己，角色/岗位不可改")
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody UserDTO dto) {
        sysUserService.updateProfile(dto);
        return Result.success();
    }

    // 管理员重置指定用户密码为 123456（超管 ['*'] 有 system:user:reset 权限）
    @Operation(summary = "重置密码", description = "管理员把指定用户密码重置为 123456")
    @PutMapping("/resetPwd/{userId}")
    @RequiresPermi("system:user:reset")
    public Result<Void> resetPassword(@PathVariable Long userId) {
        sysUserService.resetPassword(userId);
        return Result.success();
    }

    @Operation(summary = "新增用户", description = "密码传明文，后端 BCrypt 加密入库，可带角色/岗位")
    @PostMapping("/add")
    @RequiresPermi("system:user:add")
    public Result<Void> add(@RequestBody UserDTO dto) {
        sysUserService.add(dto);
        return Result.success();
    }

    @Operation(summary = "修改用户", description = "密码不传则不动，可重新绑定角色/岗位")
    @PutMapping("/update")
    @RequiresPermi("system:user:edit")
    public Result<Void> update(@RequestBody UserDTO dto) {
        sysUserService.update(dto);
        return Result.success();
    }

    @Operation(summary = "删除用户", description = "连带删除角色/岗位绑定")
    @DeleteMapping("/delete/{userId}")
    @RequiresPermi("system:user:delete")
    public Result<Void> delete(@PathVariable Long userId) {
        sysUserService.delete(userId);
        return Result.success();
    }
}
