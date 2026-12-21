// ===== 部门模块类型（部门管理页） =====

// 部门（树形：parentId 0=顶级，children 子部门）
export interface DeptVO {
  deptId: number
  deptName: string
  parentId?: number | null
  children?: DeptVO[]
}

// 部门表单（新增/编辑共用：主键新增时为空，parentId 空=顶级）
export interface DeptForm {
  deptId?: number | null
  deptName: string
  parentId?: number | null
}
