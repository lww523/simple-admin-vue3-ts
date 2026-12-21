package com.example.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.admin.annotation.RequiresPermi;
import com.example.admin.common.Result;
import com.example.admin.dto.RoleDTO;
import com.example.admin.dto.RolePageDTO;
import com.example.admin.service.SysRoleService;
import com.example.admin.vo.RoleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 角色管理
@Tag(name = "角色管理")
@RestController
@RequestMapping("/role")
public class RoleController {

    @Autowired
    private SysRoleService sysRoleService;

    // 角色列表（用户表单的角色下拉框用）
    @Operation(summary = "角色列表", description = "用户表单的角色下拉框用")
    @GetMapping("/list")
    public Result<List<RoleVO>> list() {
        return Result.success(sysRoleService.listAll());
    }

    // 分页查询
    @Operation(summary = "角色分页", description = "按角色名可选筛选")
    @GetMapping("/page")
    public Result<Page<RoleVO>> page(RolePageDTO dto) {
        return Result.success(sysRoleService.page(dto));
    }

    // 角色详情（编辑渲染弹窗用，带 menuIds）
    @Operation(summary = "角色详情", description = "编辑回显用，带已分配的 menuIds")
    @GetMapping("/{roleId}")
    public Result<RoleVO> getRoleById(@PathVariable Long roleId) {
        return Result.success(sysRoleService.getRoleById(roleId));
    }

    // 新增
    @Operation(summary = "新增角色", description = "可同时分配菜单 menuIds")
    @PostMapping("/add")
    @RequiresPermi("system:role:add")
    public Result<Void> add(@RequestBody RoleDTO dto) {
        sysRoleService.add(dto);
        return Result.success();
    }

    // 修改
    @Operation(summary = "修改角色", description = "可重新分配菜单（先删旧再插新）")
    @PutMapping("/update")
    @RequiresPermi("system:role:edit")
    public Result<Void> update(@RequestBody RoleDTO dto) {
        sysRoleService.update(dto);
        return Result.success();
    }

    // 删除
    @Operation(summary = "删除角色", description = "连带清理角色-菜单、用户-角色关联")
    @DeleteMapping("/delete/{roleId}")
    @RequiresPermi("system:role:delete")
    public Result<Void> delete(@PathVariable Long roleId) {
        sysRoleService.delete(roleId);
        return Result.success();
    }
}
