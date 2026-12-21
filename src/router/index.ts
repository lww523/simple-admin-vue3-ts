/**
 * 路由配置（JS → TS 版）
 * - 静态路由：/login（登录页）、/（Layout 壳）、/dict/data（字典数据页）
 * - 动态路由：登录后调 /user/menus 拿菜单树，转成 vue-router 路由 addRoute 注册
 * - TS 核心改动：菜单树用 MenuNode 类型，路由数组用 RouteRecordRaw 类型
 */
import { createRouter, createWebHashHistory, type RouteRecordRaw, type RouteComponent } from 'vue-router'
import Layout from '@/layout/index.vue'
import { getToken } from '@/utils/auth'
import { useUserStore } from '@/stores/user'
import { getUserMenus } from '@/api/user'
import type { MenuNode } from '@/types'

// vue-cli(webpack) 的同步 require：直接返回组件对象（带 name）
// keep-alive include 匹配的是组件 name，懒加载(async import)时 name 拿不到，必须同步加载
// 声明类型避免 TS 报错（项目未装 @types/node）
declare function require(path: string): any

// 静态路由：登录页 + Layout 壳
// 写在 children 里的才是二级路由

//vue-router里的 type RouteRecordRaw	类型	路由配置对象的类型，比如 path、component、meta、children
//type RouteComponent	类型	路由里 component 字段的类型，表示一个 Vue 组件
const routes: RouteRecordRaw[] = [
  //这里的都是routes里的对象 默认RouteRecordRaw类型 里面的的component默认RouteComponent类
  {
    path: '/login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    name: 'Root',
    component: Layout
  },
  // 首页：登录后默认访问（静态页，居中两个大字"首页"，不依赖菜单权限）
  {
    path: '/home',
    component: Layout,
    children: [
      { path: '', component: () => import('@/views/home/index.vue'), meta: { title: '首页' } }
    ]
  },
  // 个人页面：静态注册（所有登录账号都能访问，不依赖菜单权限；菜单里也挂着入口）
  {
    path: '/system/user/profile',
    component: Layout,
    children: [
      { path: '', component: () => import('@/views/profile/index.vue'), meta: { title: '个人页面' } }
    ]
  }
]

// hash 模式（URL 带 #）行为与原来的 mode: 'hash' 一致
const router = createRouter({
  history: createWebHashHistory(),
  routes
})

// 模块级标志（刷新页面会恢复 false）
// 菜单是否已尝试拉取过：防止拉取失败/为空时每次导航都重试 → next 无限重放 → 栈溢出
let dynamicAdded = false
let menuFetchTried = false
// 已注册动态路由的移除函数收集（换账号退出时逐个移除，防旧路由残留）
// vue-router 4 的 addRoute 返回 () => void：调用一次即移除该路由
const removers: (() => void)[] = []

// 已静态注册的路由 path（个人页面等）：动态 buildRoutes 时跳过，避免同 path 重复注册
const STATIC_PATHS = ['/system/user/profile']

// 只有是叶子节点才调用：把菜单的 component 字符串拼成懒加载函数
// (（）=> Promise<RouteComponent>) （）是一个异步函数
// 这个函数的返回值是一个函数function () { return import() } 
// null 是 resolveComponent 这一层返回的。function （）{}里有一个异步表达式 import('@/views/' + comp + '.vue') 只有function被vue-router使用才会走
// 被调用时function （）就返回 Promise<RouteComponent>
function resolveComponent(comp: string | null): RouteComponent | null {
  // components 是空 或 Layout 都不是叶子页面，返回 null（目录壳由父路由处理）
  if (!comp || comp === 'Layout') {
    return null
  }
  // 同步 require 组件：组件对象直接带 name（keep-alive include 靠组件 name 匹配，懒加载拿不到）
  // 代价：所有 views 页面打进主包（本项目页面少，可接受）
  return require('@/views/' + comp + '.vue').default as RouteComponent
}

// 菜单树 → 路由数组（平铺注册，若依模式）
// 规则：所有叶子页面(C)全部直接注册成 Layout 的子路由（path 为绝对路径，不嵌套壳）
// 菜单树层级只用于侧边栏渲染，与路由层级解耦
// ★关键：keep-alive 只能直接包"被路由渲染的组件"。之前嵌套壳结构下 Layout 渲染的是壳(EmptyLayout)，
//   叶子在壳内部，永远进不了 keep-alive 白名单 → 缓存失效。平铺后 Layout 直接渲染叶子，include 白名单直接命中。
function buildRoutes(menus: MenuNode[]): RouteRecordRaw[] {
  const children: RouteRecordRaw[] = []
  const walk = (nodes: MenuNode[]) => {
    for (const m of nodes || []) {
      // 如果有2个最大的目录 那就循环两次
      // 已静态注册的路由（个人页面等）：跳过，避免和静态路由重复注册冲突
      if (STATIC_PATHS.includes(m.path || '')) {
        continue
      }
      // 叶子页面(C)：注册成 Layout 的子路由
      // 其中一个最大的循环 发现menuType不是c是m 跳过
      if (m.menuType === 'C') {
        const comp = resolveComponent(m.component || null)
        if (comp) {
          children.push({
            path: m.path || '',
            component: comp,
            // menuId：切换缓存开关时定位该路由；keepAlive：菜单勾选"缓存页面"才缓存
            // compName：组件 name（同步加载后直接可得），layout 的 keep-alive include 白名单用它匹配
            meta: {
              title: m.title,
              menuId: m.menuId,
              keepAlive: m.isCache === 1,
              // compName是组件对象名字
              compName: (comp as any).name || (comp as any).__name
            }
          })
        }
      }
      // 继续递归收集所有层级的叶子（按钮不参与路由）
      //发现自己有children数组 并且长度大于0
      if (m.children && m.children.length) {
        // 在递归前先把按钮过滤 进行孙子辈的
        walk(m.children.filter(c => c.menuType !== 'F'))
      }
    }
  }
  walk(menus)
  return children
}

// 收集按钮权限：把菜单树里所有按钮(F节点)的权限标识(perms)摘出来
function collectPerms(menus: MenuNode[]): string[] {
  const result: string[] = []
  for (const m of menus || []) {
    // 自己如果是按钮且有权限标识 → 收进结果
    if (m.menuType === 'F' && m.perms) {
      result.push(m.perms)
    }
    // 有子节点 → 把子节点里收集到的权限也合进来
    if (m.children && m.children.length) {
      result.push(...collectPerms(m.children))
    }
  }
  return result
}

// 路由守卫：没登录去登录页
router.beforeEach(async (to, from, next) => {
  const token = getToken()

  // 没登录：只能去登录页
  if (!token) {
    if (to.path === '/login') next()
    // 结束当前访问 去 /login
    else next('/login')
    return
  }

  // 已登录但想去登录页：回首页
  if (to.path === '/login') {
    next('/')
    return
  }

  const store = useUserStore()

  // 已登录且菜单还没加载（首次进入 / 刷新后）：拉菜单 + 动态注册路由
  if (!store.menus || store.menus.length === 0) {
    // 已经尝试拉过一次（失败或返回空）→ 不再重试，直接放行，避免死循环
    if (menuFetchTried) {
      next()
      return
    }
    menuFetchTried = true
    try {
      const res = await getUserMenus()
      // 拉到空数组 = 这个用户没有可用菜单（或接口异常），也算失败
      // 不能 setMenus([]) 后又走进本分支 → 永远重放
      if (!res.data || res.data.length === 0) {
        next()
        return
      }
      store.setMenus(res.data)

      // 超管（admin，userId=1）默认拥有所有按钮权限 → 存 ['*'] 通配
      // 其他人走 collectPerms 正常收集（按角色勾选的按钮）
      const perms = store.userInfo?.userId === 1 ? ['*'] : collectPerms(res.data)
      store.setPermissions(perms)
   
      // router.addRoute('Root', r) vue router 里的一个函数
      // 既加入了动态路由 又返回了一个删除函数 removers数组里有多个删除函数 每个函数只负责删自己对应的那条路由
      if (!dynamicAdded) {
        // 菜单转路由，逐个挂到 '/'(Root) 下（addRoute(父路由name, 子路由)，vue-router 4 已弃用 addRoutes）
        // addRoute 返回移除函数，收集进 removers：换账号退出时逐个 removeRoute 清掉旧路由
        buildRoutes(res.data).forEach(r => removers.push(router.addRoute('Root', r)))
        // 兜底 404（vue-router 4 通配符写法：:pathMatch(.*)*）
        const notFoundComp = resolveComponent('404')
        if (notFoundComp) {
          router.addRoute({ path: '/:pathMatch(.*)*', name: 'NotFound', component: notFoundComp })
        }
        dynamicAdded = true
      }

      // 动态路由刚注册完，当前导航要重放一次才能命中新路由
      next({ ...to, replace: true })
      return
    } catch (e) {
      // 拉菜单失败：直接放行（页面自身兜底），不再重试
      next()
      return
    }
  }

  // 访问 /：登录后统一跳首页（不再跳到第一个子菜单）
  if (to.path === '/') {
    next('/home')
    return
  }

  next()
})

// 登录后跳转链会被守卫重定向，vue-router 抛 NavigationRedirected/Duplicated 属正常流程，忽略即可
router.onError((error) => {
  const msg = error && error.message ? error.message : ''
  if (/^Navigation(Redirected|Duplicated)/.test(msg)) {
    return
  }
  console.error('[router]', error)
})

// 退出登录时重置动态路由标志：下次登录会重新拉菜单、注册路由、设置权限
// 否则 menuFetchTried 仍为 true → 重新登录会跳过"拉菜单+setPermissions"分支 → 按钮权限丢失
export function resetDynamicState() {
  // 移除上次登录注册的所有动态路由（清旧账号残留：换账号后不能打开旧账号的页面）
  removers.forEach(remove => remove())
  removers.length = 0
  dynamicAdded = false
  menuFetchTried = false
}

// 菜单管理里切换"缓存页面"开关后，同步更新已注册路由的 keepAlive 标记
// 这样不用刷新页面，下次进入该菜单时 layout 就能按新标记决定是否缓存
export function updateRouteKeepAlive(menuId: number | null, keepAlive: boolean) {
  router.getRoutes().forEach(r => {
    if (r.meta && r.meta.menuId === menuId) {
      r.meta.keepAlive = keepAlive
    }
  })
}

// 菜单管理页 新增/编辑/删除 成功后调用：用新菜单树重建动态路由（先清旧再加新，防残留）
// 404 兜底路由一起重建（重复 addRoute 同名会报错，先 removeRoute）
// 先删除 上次的路由表所有路由 每一次动态路由加到路由表里都会有一个备份 
// 每次加一条 都会在removers里加一条 
// router.addRoute('Root', r) vue router 里的一个函数
// 既加入了动态路由 又返回了一个删除函数 removers数组里有多个删除函数 每个函数只负责删自己对应的那条路由
     
export function rebuildDynamicRoutes(menus: MenuNode[]) {
  // 循环删除函数数组 把所有动态加入的路由都删除
  removers.forEach(remove => remove())
  removers.length = 0
  // 老样子 挂载新的然后备份一个删除函数数组
  buildRoutes(menus).forEach(r => removers.push(router.addRoute('Root', r)))
  try {
    // 删除旧的 404 路由
    router.removeRoute('NotFound')
  } catch (e) {
    // 第一次调用这个函数时，NotFound 路由可能根本不存在，removeRoute 找不到会抛异常。捕获一下，避免报错中断
  }
  // 重新注册404路由
  const notFoundComp = resolveComponent('404')
  if (notFoundComp) {
    // 通配符路由，匹配所有未被前面路由匹配到的路径
    router.addRoute({ path: '/:pathMatch(.*)*', name: 'NotFound', component: notFoundComp })
  }
  // 表示"动态路由已经加载完成"
  dynamicAdded = true
}

export default router
