// ===== 岗位模块类型（岗位管理页） =====

// 岗位（列表行/下拉）
export interface PostVO {
  postId: number
  postName: string
  deptId?: number
}

// 岗位表单（新增/编辑共用：主键新增时为空）
export interface PostForm {
  postId?: number | null
  postName: string
  deptId?: number | null
}
