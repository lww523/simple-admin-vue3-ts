// ===== 菜单模块类型（菜单管理页 + 侧边栏 + 路由守卫共用） =====

// 菜单类型：M=目录（只做导航不渲染页面） C=页面（有 component） F=按钮（权限标识）
//在这里写了 那页面用MenuType 只有 M C F 这三个值
export type MenuType = 'M' | 'C' | 'F'

// 菜单树节点（后端 /user/menus、/menu/tree 返回的就是这棵树）
// 带问号的属性 在创建MenuNode用的时候可以不加
// 字段与后端 MenuVO.java 一一对应
export interface MenuNode {
  menuId: number
  menuType: MenuType
  parentId?: number | null
  title?: string
  path?: string
  component?: string | null
  // 菜单图标组件名（如 User、Setting，前端按名取图标组件）
  icon?: string
  perms?: string
  // 是否固定页签（0=可关，1=固定）：后端 /menu/tree 返回 is_fixed
  isFixed?: number
  // 是否缓存页面（0=不缓存，1=缓存，仅菜单C有效）：勾选后 keep-alive 保存输入值
  isCache?: number
  children?: MenuNode[]
}

// 菜单管理行（菜单管理表格行，title 必填）
// 注意：菜单管理页实际用 MenuNode（/menu/tree 返回 MenuVO，字段与 MenuNode 一致）
// MenuVO 类型已删（前端无人引用，与 MenuNode 重复）

// 菜单表单（新增/编辑共用：主键新增时为空）
// 字段与后端 MenuDTO.java 一一对应（后端没有 sort，已删）
export interface MenuForm {
  menuId?: number | null
  parentId?: number | null
  menuType: MenuType
  title: string
  path?: string
  component?: string
  // 菜单图标组件名（如 User、Setting）
  icon?: string
  perms?: string
  // 是否固定页签（0=可关，1=固定）
  isFixed?: number
  // 是否缓存页面（0=不缓存，1=缓存，仅菜单C有效）
  isCache?: number
}
