import request from './request'
import type { Result, PageQuery, PageResult, RoleVO, RoleForm } from '@/types'

// 角色提交体 RoleForm（角色信息 + 勾选的菜单/部门/岗位）定义在 src/types/index.ts

// 角色列表（下拉框用）：GET /role/list
export function getRoleList(): Promise<Result<RoleVO[]>> {
  return request.get<RoleVO[]>('/role/list')
}

// 角色分页：GET /role/page，参数 { pageNum, pageSize, roleName? }
// 两个条件都要 Page和roleName 
export function getRolePage(params: PageQuery & { roleName?: string }): Promise<Result<PageResult<RoleVO>>> {
  return request.get<PageResult<RoleVO>>('/role/page', { params })
}

// 角色详情：GET /role/{id}（回显 menuIds/deptIds/postIds）
// 角色详情（编辑回显）：GET /role/{roleId}，后端返回的也是 RoleVO
export function getRoleById(id: number): Promise<Result<RoleVO>> {
  return request.get<RoleVO>(`/role/${id}`)
}

// 新增角色：POST /role/add
export function addRole(data: RoleForm): Promise<Result<null>> {
  return request.post<null>('/role/add', data)
}

// 修改角色：PUT /role/update
export function updateRole(data: RoleForm): Promise<Result<null>> {
  return request.put<null>('/role/update', data)
}

// 删除角色：DELETE /role/delete/{id}
export function deleteRole(id: number): Promise<Result<null>> {
  return request.delete<null>(`/role/delete/${id}`)
}
