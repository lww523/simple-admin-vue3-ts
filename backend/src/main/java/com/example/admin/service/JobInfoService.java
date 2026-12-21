package com.example.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.admin.dto.JobPageDTO;
import com.example.admin.vo.JobInfoVO;

public interface JobInfoService {

    /** 任务分页（查 xxl_job_info 表 → 转 VO） */
    Page<JobInfoVO> page(JobPageDTO dto);

    /** 启动任务（登录拿 cookie → 带 cookie 调 admin） */
    String start(Integer id);

    /** 停止任务 */
    String stop(Integer id);

    /** 执行一次 */
    String trigger(Integer id);
}
