/**
 * 用户状态 store
 * 【约定】这里只放数据 + 更新数据的方法，绝不调用 api
 * 接口调用写在页面 / 路由守卫里，拿到结果后再调用这里的方法更新数据
 */
import { defineStore } from 'pinia'
import { getToken, setToken, getStoredUser, setStoredUser, clearAuth } from '@/utils/auth'
import type { StoredUser, MenuNode } from '@/types'
import { useTagsStore } from '@/stores/tags'

export const useUserStore = defineStore('user', {
  state: () => ({
    // token：刷新页面从 localStorage 恢复
    token: getToken() || '',
    // 登录用户信息：{ userId, userName, roleIds }
    userInfo: getStoredUser() as StoredUser | null,
    // 当前用户菜单树（侧边栏渲染用）
    menus: [] as MenuNode[],
    // 按钮权限标识数组（如 ['file:upload','file:delete']，$hasPermi 判断用）
    permissions: [] as string[]
  }),

  actions: {
    /** 登录成功后写入登录态 */
    setLoginInfo(token: string, userInfo: StoredUser) {
      this.token = token
      this.userInfo = userInfo
      setToken(token)
      setStoredUser(userInfo)
    },

    // 菜单树（页面/守卫拉到数据后调这里存） 
    setMenus(menus: MenuNode[]) {
      this.menus = menus || []
    },

    // 按钮权限（守卫拉菜单后收集 F 节点 perms 存这里） 
    setPermissions(perms: string[]) {
      this.permissions = perms || []
    },

    // 行内切换固定页签后，同步本地菜单树的 isFixed，让页签固定立即生效（不用刷新） 
    // 在开关的点击事件里 接收awit接口函数 返回200后会 走这个函数 修改状态
    // store.menus 是登录 / 刷新时拉的一份快照 存在 pinia 内存里
    // 但是数据库更新 除非你刷新页面重新拉取才有新的menus
    // 这个方法写了就不需要手动刷新了
    // 插槽里直接拿当前行的数据 当前行的按钮数据直接有 menuId也是
    updateMenuFixed(menuId: number | null, isFixed: number) {
      const walk = (list: MenuNode[]) => {
        for (const m of list) {
          if (m.menuId === menuId) {
            m.isFixed = isFixed
            return true
          }
          if (m.children && m.children.length && walk(m.children)) return true
        }
        return false
      }
      walk(this.menus || [])
    },

    // 行内切换"缓存页面"后，同步本地菜单树的 isCache（参照 updateMenuFixed）
    updateMenuCache(menuId: number | null, isCache: number) {
      const walk = (list: MenuNode[]) => {
        for (const m of list) {
          if (m.menuId === menuId) {
            m.isCache = isCache
            return true
          }
          if (m.children && m.children.length && walk(m.children)) return true
        }
        return false
      }
      walk(this.menus || [])
    },

    // 退出登录：清空所有状态 
    logout() {
      this.token = ''
      this.userInfo = null
      this.menus = []
      this.permissions = []
      clearAuth()
      // 退出登录：一并清掉页签（Pinia 是内存态，不刷新页面不会自动消失，换账号会残留上一个账号的页签）
      useTagsStore().$reset()
    }
  }
})
