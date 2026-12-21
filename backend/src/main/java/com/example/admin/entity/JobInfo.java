package com.example.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// xxl-job 任务表（调度中心的 jobinfo）
@Data
@TableName("xxl_job_info")
@AllArgsConstructor
@NoArgsConstructor
public class JobInfo {

    // 任务ID（主键）
    @TableId(type = IdType.AUTO)
    private Integer id;

    // 执行器主键ID（属于哪个执行器分组）
    private Integer jobGroup;

    // 任务描述
    private String jobDesc;

    // 创建时间
    private LocalDateTime addTime;

    // 更新时间
    private LocalDateTime updateTime;

    // 负责人
    private String author;

    // 报警邮件
    private String alarmEmail;

    // 调度类型（CRON/FIXED_RATE/NONE）
    private String scheduleType;

    // 调度配置（cron 表达式）
    private String scheduleConf;

    // 调度过期策略
    private String misfireStrategy;

    // 执行器路由策略
    private String executorRouteStrategy;

    // 执行器任务handler（@XxlJob 里的任务名，如 demoJobHandler）
    private String executorHandler;

    // 执行器任务参数
    private String executorParam;

    // 阻塞处理策略
    private String executorBlockStrategy;

    // 任务执行超时时间（秒）
    private Integer executorTimeout;

    // 失败重试次数
    private Integer executorFailRetryCount;

    // GLUE类型（任务模式）
    private String glueType;

    // 调度状态：0-停止，1-运行
    private Integer triggerStatus;

    // 上次调度时间（毫秒时间戳）
    private Long triggerLastTime;

    // 下次调度时间（毫秒时间戳）
    private Long triggerNextTime;
}
