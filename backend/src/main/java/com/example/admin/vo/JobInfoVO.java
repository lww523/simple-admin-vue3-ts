package com.example.admin.vo;

import lombok.Data;

// 任务展示对象（只暴露前端需要的字段）
@Data
public class JobInfoVO {

    // 任务ID
    private Integer id;

    // 执行器ID
    private Integer jobGroup;

    // 任务描述
    private String jobDesc;

    // 调度类型（CRON/FIXED_RATE/NONE）
    private String scheduleType;

    // 调度配置（cron 表达式）
    private String scheduleConf;

    // 任务handler（@XxlJob 里的名字）
    private String executorHandler;

    // 任务参数
    private String executorParam;

    // 调度状态：0-停止，1-运行
    private Integer triggerStatus;

    // 负责人
    private String author;

    // 上次调度时间（毫秒时间戳）
    private Long triggerLastTime;

    // 下次调度时间（毫秒时间戳）
    private Long triggerNextTime;
}
