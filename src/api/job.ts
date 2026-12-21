import request from './request'
import type { Result, PageQuery, PageResult, JobVO } from '@/types'

// 任务分页列表：GET /job/page，参数 { pageNum, pageSize, jobDesc? }
// get只有2个参数 这里的{ jobDesc?: string }意思是可以在PageQuery的基础上再加一个属性
export function getJobPage(params: PageQuery & { jobDesc?: string }): Promise<Result<PageResult<JobVO>>> {
  return request.get<PageResult<JobVO>>('/job/page', { params })
}

// 启动任务：POST /job/start/{id}
export function startJob(id: number): Promise<Result<null>> {
  return request.post<null>(`/job/start/${id}`)
}

// 停止任务：POST /job/stop/{id}
export function stopJob(id: number): Promise<Result<null>> {
  return request.post<null>(`/job/stop/${id}`)
}

// 执行一次（手动触发）：POST /job/trigger/{id}
export function triggerJob(id: number): Promise<Result<null>> {
  return request.post<null>(`/job/trigger/${id}`)
}
