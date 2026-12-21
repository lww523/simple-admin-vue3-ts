package com.example.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.admin.annotation.RequiresPermi;
import com.example.admin.common.Result;
import com.example.admin.dto.ConfigDTO;
import com.example.admin.dto.ConfigPageDTO;
import com.example.admin.service.SysConfigService;
import com.example.admin.vo.SysConfigVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

// 参数管理
@Tag(name = "参数管理")
@RestController
@RequestMapping("/config")
public class ConfigController {

    @Autowired
    private SysConfigService sysConfigService;

    // 新增参数（保存时自动写 Redis）
    @Operation(summary = "新增参数", description = "configKey 不能重复，保存时自动写 Redis")
    @PostMapping("/add")
    @RequiresPermi("config:add")
    public Result<Void> add(@RequestBody ConfigDTO dto) {
        sysConfigService.add(dto);
        return Result.success();
    }

    // 分页列表
    @Operation(summary = "参数分页", description = "按参数名/键可选筛选")
    @GetMapping("/list")
    public Result<Page<SysConfigVO>> page(ConfigPageDTO dto) {
        return Result.success(sysConfigService.page(dto));
    }

    // 修改参数（保存时自动写 Redis）
    @Operation(summary = "修改参数", description = "保存时自动写 Redis")
    @PutMapping("/update")
    @RequiresPermi("config:edit")
    public Result<Void> update(@RequestBody ConfigDTO dto) {
        sysConfigService.update(dto);
        return Result.success();
    }

    // 删除参数（同步删 Redis key）
    @Operation(summary = "删除参数", description = "同步删 Redis 里的 key")
    @DeleteMapping("/delete/{configId}")
    @RequiresPermi("config:delete")
    public Result<Void> delete(@PathVariable Long configId) {
        sysConfigService.delete(configId);
        return Result.success();
    }

    // 手动同步：把所有参数全量写一遍 Redis
    @Operation(summary = "手动同步 Redis", description = "把所有参数全量写一遍 Redis")
    @PostMapping("/syncRedis")
    @RequiresPermi("config:sync")
    public Result<Void> syncRedis() {
        sysConfigService.syncRedis();
        return Result.success();
    }
}
