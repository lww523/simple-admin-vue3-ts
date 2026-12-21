// ===== 文件模块类型（文件管理页） =====

// 文件（列表行）
// 字段与后端 SysFileVO.java 一一对应（fileUrl 后端没有，已删）
export interface FileVO {
  fileId: number
  fileName: string
  fileType?: string
  fileSize?: number
  url?: string // 访问地址（/uploads/存储名，前端直接拼在 8080 后面就能预览/下载）
  createTime?: string
}

// 文件表单（重命名用：只改 fileName）
export interface FileForm {
  fileId?: number | null
  fileName: string
}
