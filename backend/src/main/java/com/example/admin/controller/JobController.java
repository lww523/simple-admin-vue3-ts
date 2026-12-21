package com.example.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.admin.annotation.RequiresPermi;
import com.example.admin.common.Result;
import com.example.admin.dto.JobPageDTO;
import com.example.admin.service.JobInfoService;
import com.example.admin.vo.JobInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "定时任务（xxl-job）")
@RestController
@RequestMapping("/job")
public class JobController {

    @Resource
    private JobInfoService jobInfoService;

    // 任务列表分页（Service 查表转 VO）
    @Operation(summary = "任务分页列表", description = "查 xxl_job 库的任务表")
    @GetMapping("/page")
    public Result<Page<JobInfoVO>> page(JobPageDTO dto) {
        return Result.success(jobInfoService.page(dto));
    }


    // 启动任务（Service 内：登录拿 cookie → 带 cookie 调 admin）
    @Operation(summary = "启动任务", description = "调 xxl-job admin 接口，返回执行结果消息")
    @PostMapping("/start/{id}")
    @RequiresPermi("job:start")
    public Result<String> start(@PathVariable Integer id) {
        return Result.success(jobInfoService.start(id));
    }

    // 停止任务
    @Operation(summary = "停止任务", description = "调 xxl-job admin 接口，返回执行结果消息")
    @PostMapping("/stop/{id}")
    @RequiresPermi("job:stop")
    public Result<String> stop(@PathVariable Integer id) {
        return Result.success(jobInfoService.stop(id));
    }

    // 执行一次
    @Operation(summary = "执行一次任务", description = "调 xxl-job admin 接口，返回执行结果消息")
    @PostMapping("/trigger/{id}")
    @RequiresPermi("job:trigger")
    public Result<String> trigger(@PathVariable Integer id) {
        return Result.success(jobInfoService.trigger(id));
    }
}
