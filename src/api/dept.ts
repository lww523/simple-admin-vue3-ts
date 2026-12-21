import request from './request'
import type { Result, DeptVO, DeptForm } from '@/types'

// 部门列表：GET /dept/list（平级，下拉框用）
export function getDeptList(): Promise<Result<DeptVO[]>> {
  return request.get<DeptVO[]>('/dept/list')
}

// 部门树：GET /dept/tree（树形，部门管理页/上级部门选择用）
export function getDeptTree(): Promise<Result<DeptVO[]>> {
  return request.get<DeptVO[]>('/dept/tree')
}

// 新增部门：POST /dept/add，参数 { deptName, parentId }（主键 deptId 新增时为空 → 用 DeptForm）
export function addDept(data: DeptForm): Promise<Result<null>> {
  return request.post<null>('/dept/add', data)
}

// 修改部门：PUT /dept/update，参数 { deptId, deptName, parentId }（DeptForm）
export function updateDept(data: DeptForm): Promise<Result<null>> {
  return request.put<null>('/dept/update', data)
}

// 删除部门：DELETE /dept/delete/{id}
export function deleteDept(id: number): Promise<Result<null>> {
  return request.delete<null>(`/dept/delete/${id}`)
}
