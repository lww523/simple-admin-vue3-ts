package com.example.admin.controller;

import com.example.admin.annotation.RequiresPermi;
import com.example.admin.common.Result;
import com.example.admin.dto.MenuDTO;
import com.example.admin.service.SysMenuService;
import com.example.admin.vo.MenuVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//菜单管理

@Tag(name = "菜单管理")
@RestController
@RequestMapping("/menu")
public class MenuController {

    @Autowired
    private SysMenuService sysMenuService;

    // 菜单树（管理页树表格 / 角色权限勾选共用）
    @Operation(summary = "菜单树", description = "管理页树表格 / 角色权限勾选共用")
    @GetMapping("/tree")
    public Result<List<MenuVO>> tree() {
        return Result.success(sysMenuService.tree());
    }

    // 新增
    @Operation(summary = "新增菜单", description = "目录/菜单/按钮，type 字段区分")
    @PostMapping("/add")
    @RequiresPermi("system:menu:add")
    public Result<Void> add(@RequestBody MenuDTO dto) {
        sysMenuService.add(dto);
        return Result.success();
    }

    //修改
    @Operation(summary = "修改菜单")
    @PutMapping("/update")
    @RequiresPermi("system:menu:edit")
    public Result<Void> update(@RequestBody MenuDTO dto) {
        sysMenuService.update(dto);
        return Result.success();
    }

    // 删除
    @Operation(summary = "删除菜单", description = "有子菜单不能删，会先清理角色-菜单关联")
    @DeleteMapping("/delete/{menuId}")
    @RequiresPermi("system:menu:delete")
    public Result<Void> delete(@PathVariable Long menuId) {
        sysMenuService.delete(menuId);
        return Result.success();
    }


}
