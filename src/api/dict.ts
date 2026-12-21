import request from './request'
import type { Result, PageQuery, PageResult, DictTypeVO, DictDataVO, DictTypeForm, DictDataForm } from '@/types'

// ===== 字典类型 =====

// 字典类型 分页：GET /dict/type/page，参数 { pageNum, pageSize, dictName?, dictType?, status? }
// status 用 number | null：下拉"全部"清空时值是 null
export function getDictTypePage(params: PageQuery & { dictName?: string; dictType?: string; status?: number | null }): Promise<Result<PageResult<DictTypeVO>>> {
  return request.get<PageResult<DictTypeVO>>('/dict/type/page', { params })
}

// 新增字典类型：POST /dict/type/add（主键 dictId 新增时为空 → 用 DictTypeForm）
export function addDictType(data: DictTypeForm): Promise<Result<null>> {
  return request.post<null>('/dict/type/add', data)
}

// 修改字典类型：PUT /dict/type/update（DictTypeForm）
export function updateDictType(data: DictTypeForm): Promise<Result<null>> {
  return request.put<null>('/dict/type/update', data)
}

// 删除字典类型：DELETE /dict/type/delete/{dictId}
export function deleteDictType(dictId: number): Promise<Result<null>> {
  return request.delete<null>(`/dict/type/delete/${dictId}`)
}

// ===== 字典数据 =====

// 字典数据 分页：GET /dict/data/page，参数 { dictType, pageNum, pageSize, dictLabel? }
export function getDictDataPage(params: PageQuery & { dictType: string; dictLabel?: string }): Promise<Result<PageResult<DictDataVO>>> {
  return request.get<PageResult<DictDataVO>>('/dict/data/page', { params })
}

// 某个类型下的全部数据（下拉框用）：GET /dict/data/{dictType}
export function getDictDataByType(dictType: string): Promise<Result<DictDataVO[]>> {
  return request.get<DictDataVO[]>(`/dict/data/${dictType}`)
}

// 新增字典数据：POST /dict/data/add（主键 dictDataId 新增时为空 → 用 DictDataForm）
export function addDictData(data: DictDataForm): Promise<Result<null>> {
  return request.post<null>('/dict/data/add', data)
}

// 修改字典数据：PUT /dict/data/update（DictDataForm）
export function updateDictData(data: DictDataForm): Promise<Result<null>> {
  return request.put<null>('/dict/data/update', data)
}

// 删除字典数据：DELETE /dict/data/delete/{dictDataId}
export function deleteDictData(dictDataId: number): Promise<Result<null>> {
  return request.delete<null>(`/dict/data/delete/${dictDataId}`)
}
