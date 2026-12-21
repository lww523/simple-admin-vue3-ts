package com.example.admin.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.admin.entity.JobInfo;

// 指定走 xxl_job 数据源（任务表在 xxl_job 库，不在主库 kuang_jia）
@DS("xxl_job")
public interface JobInfoMapper extends BaseMapper<JobInfo> {
}
