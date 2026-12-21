// ===== 系统参数模块类型（参数配置页） =====

// 系统参数（列表行）
// 字段与后端 SysConfigVO.java 一一对应（含 createTime）
export interface ConfigVO {
  configId: number
  configName: string
  configKey: string
  configValue: string
  remark?: string
  createTime?: string // 创建时间（页面有"创建时间"列）
}

// 参数表单（新增/编辑共用：主键新增时为空）
export interface ConfigForm {
  configId?: number | null
  configName: string
  configKey: string
  configValue: string
  remark?: string
}
