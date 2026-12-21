// ===== 角色模块类型（角色管理页） =====

// 角色（列表行/详情共用，后端 RoleVO：详情接口 GET /role/{id} 返回同一个类）
export interface RoleVO {
  roleId: number
  roleName: string
  deptId?: number | null // 所属部门ID（角色=部门 1:1）
  deptName?: string // 所属部门名称（列表显示用）
  menuIds?: number[] // 菜单ID列表（编辑回显用，列表页不填）
}

// 角色表单 = 角色信息 + 勾选的菜单
export interface RoleForm {
  roleId?: number | null
  roleName: string
  deptId?: number | null
  menuIds?: number[]
}
