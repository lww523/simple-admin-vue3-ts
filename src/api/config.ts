import request from './request'
import type { Result, PageQuery, PageResult, ConfigVO, ConfigForm } from '@/types'

// 参数分页列表：GET /config/list，参数 { pageNum, pageSize, configName?, configKey? }
export function getConfigPage(params: PageQuery & { configName?: string; configKey?: string }): Promise<Result<PageResult<ConfigVO>>> {
  return request.get<PageResult<ConfigVO>>('/config/list', { params })
}

// 新增参数：POST /config/add（主键 configId 新增时为空 → 用 ConfigForm）
export function addConfig(data: ConfigForm): Promise<Result<null>> {
  return request.post<null>('/config/add', data)
}

// 修改参数：PUT /config/update（ConfigForm）
export function updateConfig(data: ConfigForm): Promise<Result<null>> {
  return request.put<null>('/config/update', data)
}

// 删除参数：DELETE /config/delete/{configId}
export function deleteConfig(configId: number): Promise<Result<null>> {
  return request.delete<null>(`/config/delete/${configId}`)
}

// 手动写入Redis（全量同步）：POST /config/syncRedis
export function syncConfigRedis(): Promise<Result<null>> {
  return request.post<null>('/config/syncRedis')
}
