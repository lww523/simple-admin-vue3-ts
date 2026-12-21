import type { MenuNode } from '@/types'

// 把菜单树拍平成 path → isFixed 的映射
// 页签固定判断：打开页签时根据 tag.path 查这个映射，isFixed===1 表示固定页签不能关闭

export function buildFixedMap(menus: MenuNode[]): Record<string, number> {
  const map: Record<string, number> = {}
  // 这个是先循环父节点 然后发现父节点里有children 然后开递归把父节点下级都找出来 
  // 然后下一次for循环就是第二个父节点
  function walk(list: MenuNode[]) {
    for (const m of list) {
      // 兜底 如果没写isFixed值的就设置0 因为后端设置 只有菜单 设置了能切换1 0 按钮目录恒等于0
      if (m.path) map[m.path] = m.isFixed || 0
      if (m.children && m.children.length) walk(m.children)
    }
  }

  walk(menus)
  return map
}
