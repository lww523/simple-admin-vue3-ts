// ===== 字典模块类型（字典管理页：左侧类型 + 右侧数据） =====

// 字典类型（左侧列表行）
export interface DictTypeVO {
  dictId: number
  dictName: string
  dictType: string
  status?: number
}

// 字典数据（右侧列表行/下拉，后端 DictDataVO 这 5 个字段都有）
export interface DictDataVO {
  dictDataId: number // 后端必有（主键）
  dictType: string // 后端必有（归属类型编码）
  dictLabel: string
  dictValue: string
  sort?: number
}

// 字典类型表单（新增/编辑共用：主键新增时为空）
export interface DictTypeForm {
  dictId?: number | null
  dictName: string
  dictType: string
  status?: number
}

// 字典数据表单（新增/编辑共用：主键新增时为空）
export interface DictDataForm {
  dictDataId?: number | null
  dictType?: string
  dictLabel: string
  dictValue: string
  sort?: number
}
