package com.example.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.admin.annotation.RequiresPermi;
import com.example.admin.common.Result;
import com.example.admin.dto.DictDataDTO;
import com.example.admin.dto.DictDataPageDTO;
import com.example.admin.service.SysDictDataService;
import com.example.admin.vo.DictDataVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 字典数据管理
@Tag(name = "字典数据管理")
@RestController
@RequestMapping("/dict/data")
public class DictDataController {

    @Autowired
    private SysDictDataService sysDictDataService;

    // 查某个类型编码下的数据（页面右侧列表 / 前端下拉框共用）★
    @Operation(summary = "按类型查字典数据", description = "页面右侧列表 / 前端下拉框共用")
    @GetMapping("/{dictType}")
    public Result<List<DictDataVO>> listByType(@PathVariable String dictType) {
        return Result.success(sysDictDataService.listByType(dictType));
    }

    // 新增数据
    @Operation(summary = "新增字典数据", description = "同类型下显示值不能重复，同时写 Redis")
    @PostMapping("/add")
    @RequiresPermi("dict:data:add")
    public Result<Void> add(@RequestBody DictDataDTO dto) {
        sysDictDataService.add(dto);
        return Result.success();
    }

    // 修改数据
    @Operation(summary = "修改字典数据", description = "改了 value 会先删旧 Redis key 再写新的")
    @PutMapping("/update")
    @RequiresPermi("dict:data:edit")
    public Result<Void> update(@RequestBody DictDataDTO dto) {
        sysDictDataService.update(dto);
        return Result.success();
    }

    // 删除数据
    @Operation(summary = "删除字典数据", description = "同步删 Redis 里的那一项")
    @DeleteMapping("/delete/{dictDataId}")
    @RequiresPermi("dict:data:delete")
    public Result<Void> delete(@PathVariable Long dictDataId) {
        sysDictDataService.delete(dictDataId);
        return Result.success();
    }

    @Operation(summary = "字典数据分页", description = "按类型编码筛选分页")
    @GetMapping("/page")
    public Result<Page<DictDataVO>> pageByType(DictDataPageDTO dto) {
        return Result.success(sysDictDataService.pageByType(dto));
    }
}
