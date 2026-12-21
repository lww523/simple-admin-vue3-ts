package com.example.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.admin.annotation.RequiresPermi;
import com.example.admin.common.Result;
import com.example.admin.dto.PostDTO;
import com.example.admin.dto.PostPageDTO;
import com.example.admin.service.SysPostService;
import com.example.admin.vo.PostVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


  // 岗位管理
@Tag(name = "岗位管理")
@RestController
@RequestMapping("/post")
public class PostController {

    @Autowired
    private SysPostService sysPostService;

    // 岗位列表（下拉框用，可按部门筛选，deptId 可空）
    @Operation(summary = "岗位列表", description = "下拉框用，可按部门筛选，deptId 可空")
    @GetMapping("/list")
    public Result<List<PostVO>> list(@RequestParam(required = false) Long deptId) {
        return Result.success(sysPostService.listAll(deptId));
    }

    // 分页查询
    @Operation(summary = "岗位分页", description = "按岗位名/部门可选筛选")
    @GetMapping("/page")
    public Result<Page<PostVO>> page(PostPageDTO dto) {
        return Result.success(sysPostService.page(dto));
    }

    // 新增
    @Operation(summary = "新增岗位", description = "同一部门下岗位名不能重复")
    @PostMapping("/add")
    @RequiresPermi("system:post:add")
    public Result<Void> add(@RequestBody PostDTO dto) {
        sysPostService.add(dto);
        return Result.success();
    }

    // 修改
    @Operation(summary = "修改岗位")
    @PutMapping("/update")
    @RequiresPermi("system:post:edit")
    public Result<Void> update(@RequestBody PostDTO dto) {
        sysPostService.update(dto);
        return Result.success();
    }

    // 删除
    @Operation(summary = "删除岗位")
    @DeleteMapping("/delete/{postId}")
    @RequiresPermi("system:post:delete")
    public Result<Void> delete(@PathVariable Long postId) {
        sysPostService.delete(postId);
        return Result.success();
    }
}
