package com.example.admin.controller;

import com.example.admin.annotation.RequiresPermi;
import com.example.admin.common.Result;
import com.example.admin.dto.DeptDTO;
import com.example.admin.service.SysDeptService;
import com.example.admin.vo.DeptVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


 //部门管理
@Tag(name = "部门管理")
@RestController
@RequestMapping("/dept")
public class DeptController {

    @Autowired
    private SysDeptService sysDeptService;

    // 部门列表（平级，下拉框用）
    @Operation(summary = "部门列表", description = "平级列表，下拉框用")
    @GetMapping("/list")
    public Result<List<DeptVO>> listAll() {
        return Result.success(sysDeptService.listAll());
    }

    // 部门树（树形，部门管理页/上级部门选择用，任意层级）
    @Operation(summary = "部门树", description = "树形，任意层级，部门管理页/上级部门选择用")
    @GetMapping("/tree")
    public Result<List<DeptVO>> tree() {
        return Result.success(sysDeptService.tree());
    }

    // 新增
    @Operation(summary = "新增部门", description = "不传上级默认顶级")
    @PostMapping("/add")
    @RequiresPermi("system:dept:add")
    public Result<Void> add(@RequestBody DeptDTO dto) {
        sysDeptService.add(dto);
        return Result.success();
    }

    // 修改
    @Operation(summary = "修改部门", description = "上级部门不能是自己")
    @PutMapping("/update")
    @RequiresPermi("system:dept:edit")
    public Result<Void> update(@RequestBody DeptDTO dto) {
        sysDeptService.update(dto);
        return Result.success();
    }

    // 删除
    @Operation(summary = "删除部门", description = "有子部门不能删")
    @DeleteMapping("/delete/{deptId}")
    @RequiresPermi("system:dept:delete")
    public Result<Void> delete(@PathVariable Long deptId) {
        sysDeptService.delete(deptId);
        return Result.success();
    }
}
