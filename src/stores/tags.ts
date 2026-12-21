/**
 * 多页签状态 store
 * visitedViews：访问过的页面标签 [{ path, title, query }]
 * 约定：路由变化时（Layout watch $route）调用 addView 添加标签
 */
import { defineStore } from 'pinia'
import type { RouteLocationNormalizedLoaded, LocationQuery } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { buildFixedMap } from '@/utils/menuFlat'

// 页签数据结构（TagsView 渲染 + Layout watch 添加）
// 只有stores 还有页签组件里用
export interface VisitedView {
  path: string
  title: string
  // query 必须存：带参数的路由（如 /dict/data?dictType=xxx）切回页签时参数不能丢
  // 直接用 vue-router 的 LocationQuery 类型（值可能是 string | null | 数组）
  query: LocationQuery
}

// tags类似身份证给这个仓库起名字 外面都是 const hh = useTagsStore（） 用hh了
export const useTagsStore = defineStore('tags', {
  state: () => ({
    // 已访问页面标签（内存态）
    // 首页常驻：初始化就带上，刷新页面后页签栏也始终有
    visitedViews: [
      { path: '/home', title: '首页', query: {} }
    ] as VisitedView[]
  }),

  // 某个组件用了fixedMap 然后第一次执行就发生了 
  // 然后写在getters 里面的userStore.menus一发生变化就会再去处理一下数据 
  // 实现不刷新页面 更新状态
  // getters里的数据依赖任意一个仓库里的state数据
  getters: {
    // 当前用户菜单树拍平的 path→isFixed 映射（isFixed===1 表示该页签固定不能关）
    //fixedMap的值就是这个map
    fixedMap() {
      const userStore = useUserStore()
      // utils里的方法 把当前用户有的动态菜单数组 做成一个map字典 每一个菜单的 fixed是1还是0
      // key是路由 value是toFixed值
      const map = buildFixedMap(userStore.menus || [])
      // 首页是静态路由 不在菜单树里 这里写死固定 首页页签永远不能关闭
      map['/home'] = 1
      return map
    }
  },

  actions: {
    // 路由变化时添加标签（无标题的路由如404不加）
    addView(route: RouteLocationNormalizedLoaded) {
      const title = (route.meta && route.meta.title) as string | undefined
      if (!title) return
      // 同 path 已有页签：不重复添加，但 query 可能变了，要覆盖更新
      const exist = this.visitedViews.find(v => v.path === route.path)
      if (exist) {
        exist.query = route.query || {}
        return
      }
      this.visitedViews.push({ path: route.path, title, query: route.query || {} })
    },

    // 关闭单个页签：固定页签不关
    delView(path: string) {
      if (this.fixedMap[path] === 1) return
      const i = this.visitedViews.findIndex(v => v.path === path)
      if (i > -1) this.visitedViews.splice(i, 1)
    },
    // 关闭左侧：删掉当前页签左边的所有页签，但固定页签保留
    closeLeft(path: string) {
      const i = this.visitedViews.findIndex(v => v.path === path)
      if (i > 0) {
        const fixed = this.fixedMap
        // v是当前元素 idx 当前元素下标 当前元素的path作为key去fixed里查value是1的 或者下标大于选中的下表
        this.visitedViews = this.visitedViews.filter((v, idx) => idx >= i || fixed[v.path] === 1)
      }
    },
    // 关闭右侧：删掉当前页签右边的所有页签，但固定页签保留
    closeRight(path: string) {
      const i = this.visitedViews.findIndex(v => v.path === path)
      if (i > -1 && i < this.visitedViews.length - 1) {
        const fixed = this.fixedMap
        this.visitedViews = this.visitedViews.filter((v, idx) => idx <= i || fixed[v.path] === 1)
      }
    },
    // 关闭其他：只保留当前页签 + 所有固定页签（固定页签常驻，保证至少留一个）
    closeOthers(path: string) {
      const fixed = this.fixedMap
      this.visitedViews = this.visitedViews.filter(v => v.path === path || fixed[v.path] === 1)
    }
  }
})
