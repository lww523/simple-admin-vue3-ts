import * as ElementPlusIconsVue from '@element-plus/icons-vue'

// 菜单/页签图标解析：
// 1. 优先用菜单自己存的 icon 字段（图标组件名，如 'User'）——新建菜单时在菜单管理里选择
// 2. 老菜单没有 icon 字段 → 按菜单名（title）查兜底表
// 3. 都查不到 → 默认图标

// 兜底表：老数据没存 icon 时，按菜单名对应一个图标
const iconMap: Record<string, string> = {
  系统管理: 'Setting',
  用户管理: 'User',
  角色管理: 'UserFilled',
  菜单管理: 'Menu',
  部门管理: 'Grid',
  岗位管理: 'List',
  字典管理: 'Tickets',
  文件管理: 'Folder',
  参数管理: 'Tools',
  定时任务管理: 'Timer',
  定时任务管理1: 'Timer',
  任务管理: 'Calendar',
  测试1: 'Histogram'
}

const DEFAULT_ICON = 'Document'

// title：菜单名（老数据兜底）；icon：菜单自己存的图标组件名（新数据优先）
export function getMenuIcon(title: string | undefined, icon?: string): any {
  // 优先用icon
  const name = icon || iconMap[title || ''] || DEFAULT_ICON
  return (ElementPlusIconsVue as any)[name] || (ElementPlusIconsVue as any)[DEFAULT_ICON]
}
