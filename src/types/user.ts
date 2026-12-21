// ===== 用户模块类型（用户管理页） =====

// 用户列表行 / 用户详情共用（后端 UserVO：详情接口 GET /user/{id} 返回同一个类）
export interface UserVO {
  userId: number
  userName: string
  deptId?: number | null // 所属部门ID（和角色解耦，编辑回显用）
  roleIds: number[] // 角色ID列表（编辑回显用）
  deptNames?: string[] // 部门名称列表（列表页显示）
  postIds?: number[] // 岗位ID列表（编辑回显用）
  postNames?: string[] // 岗位名称列表（列表页显示）
  createTime?: string
}

// 用户表单（新增/编辑共用：主键新增时为空）
export interface UserForm {
  userId?: number | null
  userName: string
  deptId?: number | null // 所属部门（树选择）
  password?: string
  roleIds: number[]
  postIds: number[]
}
