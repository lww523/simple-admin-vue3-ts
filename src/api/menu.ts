import request from './request'
import type { Result, MenuNode, MenuForm } from '@/types'

// 菜单树：GET /menu/tree（角色权限树、菜单管理表格用）
export function getMenuTree(): Promise<Result<MenuNode[]>> {
  return request.get<MenuNode[]>('/menu/tree')
}

// 新增菜单：POST /menu/add（主键 menuId 新增时为空 → 用 MenuForm）
export function addMenu(data: MenuForm): Promise<Result<null>> {
  return request.post<null>('/menu/add', data)
}

// 修改菜单：PUT /menu/update（行内固定页签切换只传 { menuId, isFixed }，所以用 Partial）
export function updateMenu(data: Partial<MenuForm>): Promise<Result<null>> {
  return request.put<null>('/menu/update', data)
}

// 删除菜单：DELETE /menu/delete/{id}
export function deleteMenu(id: number): Promise<Result<null>> {
  return request.delete<null>(`/menu/delete/${id}`)
}
