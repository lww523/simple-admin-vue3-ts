package com.example.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.admin.annotation.RequiresPermi;
import com.example.admin.common.Result;
import com.example.admin.dto.DictTypeDTO;
import com.example.admin.dto.DictTypePageDTO;
import com.example.admin.service.SysDictTypeService;
import com.example.admin.vo.DictTypeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 字典类型管理
@Tag(name = "字典类型管理")
@RestController
@RequestMapping("/dict/type")
public class DictTypeController {

    @Autowired
    private SysDictTypeService sysDictTypeService;

    // 类型分页列表（含筛选）
    @Operation(summary = "字典类型分页", description = "按类型名/编码可选筛选")
    @GetMapping("/page")
    public Result<Page<DictTypeVO>> page(DictTypePageDTO dictTypePageDTO) {
        return Result.success(sysDictTypeService.page(dictTypePageDTO));
    }

    // 新增类型
    @Operation(summary = "新增字典类型", description = "字典编码不能重复")
    @PostMapping("/add")
    @RequiresPermi("dict:add")
    public Result<Void> add(@RequestBody DictTypeDTO dto) {
        sysDictTypeService.add(dto);
        return Result.success();
    }

    // 修改类型
    @Operation(summary = "修改字典类型")
    @PutMapping("/update")
    @RequiresPermi("dict:edit")
    public Result<Void> update(@RequestBody DictTypeDTO dto) {
        sysDictTypeService.update(dto);
        return Result.success();
    }

    // 删除类型（有数据时后端拦截）
    @Operation(summary = "删除字典类型", description = "类型下还有数据时不能删")
    @DeleteMapping("/delete/{dictId}")
    @RequiresPermi("dict:delete")
    public Result<Void> delete(@PathVariable Long dictId) {
        sysDictTypeService.delete(dictId);
        return Result.success();
    }
}
