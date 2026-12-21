// ===== 任务模块类型（任务管理页，xxl-job 的任务信息） =====

// 任务（字段名与后端 JobInfoVO.java 一一对应）
// 注意：xxl-job 的任务 id 字段叫 id（不是 jobId，jobId 后端没有，已删）
export interface JobVO {
  id?: number // xxl-job 的任务 id（启动/停止/执行一次用这个）
  jobGroup?: number // 执行器ID（后端 Integer）
  jobDesc?: string // 任务描述
  scheduleType?: string // 调度类型（CRON/FIXED_RATE/NONE）
  scheduleConf?: string // 调度配置（cron 表达式）
  executorHandler?: string // 任务handler（@XxlJob 里的名字）
  executorParam?: string // 任务参数
  triggerStatus?: number // 调度状态：0-停止，1-运行
  author?: string // 负责人
  triggerLastTime?: number // 上次调度时间（毫秒时间戳）
  triggerNextTime?: number // 下次调度时间（毫秒时间戳）
}
