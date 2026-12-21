package com.example.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.admin.annotation.RequiresPermi;
import com.example.admin.common.Result;
import com.example.admin.dto.FilePageDTO;
import com.example.admin.dto.FileUpdateDTO;
import com.example.admin.service.SysFileService;
import com.example.admin.vo.SysFileVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

// 文件管理
@Tag(name = "文件管理")
@RestController
@RequestMapping("/file")
public class FileController {

    @Autowired
    private SysFileService sysFileService;

    // 上传文件（需要 file:upload 按钮权限）
    @Operation(summary = "上传文件", description = "multipart/form-data，字段名 file；同名自动加(1)")
    @PostMapping("/upload")
    @RequiresPermi("file:upload")
    //@RequestParam("file")是拿出里面的file属性就是key值
    public Result<SysFileVO> upload(@RequestParam("file") MultipartFile file) {
        return Result.success(sysFileService.upload(file));
    }

    // 分页列表
    @Operation(summary = "文件分页", description = "按文件名可选筛选")
    @GetMapping("/list")
    public Result<Page<SysFileVO>> page(FilePageDTO dto) {
        return Result.success(sysFileService.page(dto));
    }

    // 重命名（需要 file:update 按钮权限）
    @Operation(summary = "重命名文件", description = "只改显示名，磁盘文件不动")
    @PutMapping("/update")
    @RequiresPermi("file:update")
    public Result<Void> update(@RequestBody FileUpdateDTO dto) {
        sysFileService.update(dto);
        return Result.success();
    }

    // 删除（需要 file:delete 按钮权限）
    @Operation(summary = "删除文件", description = "先删磁盘文件再删库记录")
    @DeleteMapping("/delete/{fileId}")
    @RequiresPermi("file:delete")
    public Result<Void> delete(@PathVariable Long fileId) {
        sysFileService.delete(fileId);
        return Result.success();
    }

    // 下载：文件流不走 Result（需要 file:download 按钮权限）
    @Operation(summary = "下载文件", description = "文件流返回，不走 Result 包装；预览可直接访问 /uploads/xxx")
    @GetMapping("/download/{fileId}")
    @RequiresPermi("file:download")
    public ResponseEntity<byte[]> download(@PathVariable Long fileId) {
        return sysFileService.download(fileId);
    }
}
