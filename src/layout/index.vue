<template>
  <el-container class="layout">
    <!-- 左侧：logo + 动态菜单 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="aside">
      <div class="logo">
        <!-- 折叠时隐藏文字，只留色块 -->
        <span v-show="!isCollapse">简易后台管理</span>
      </div>
      <!-- 侧边栏：显示当前选中父菜单的子树（递归组件，支持三级以上菜单） -->
      <!-- 目录(M) index 已改用 menuId，Element Plus 无法靠 path 前缀自动展开 → default-openeds 受控展开 -->
      <el-menu
        :default-active="activeMenu"
        router
        :default-openeds="openedMenus"
        @open="handleSubMenuOpen"
        @close="handleSubMenuClose"
        :collapse="isCollapse"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        class="menu"
      >
      <!-- 
        sidebarChildren是一个数组 是计算属性 当前选中父菜单下的所有子菜单数据
        递归组件SidebarMenu渲染任意层级：有子节点的展开，叶子点击跳转
        点击子菜单触发路由跳转 通过守卫就成功 watch就能监听到了 然后走找父亲节点的方法然后 响应数据父菜单就高亮了
      -->
        <sidebar-menu v-if="sidebarChildren.length" :nodes="sidebarChildren" />
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 顶部：当前页标题 + 用户下拉 
      <el-dropdown @command="handleCommand">  点击菜单项时触发，并把该菜单项的 command 值传过去
        userInfo.userName || '未登录'	有用户名就显示用户名，没有就显示“未登录” admin那里

        因为写了插槽 所以父组件可以往子组件里写东西 给 <el-dropdown> 的 dropdown 插槽 里塞菜单内容
        点击"退出登录"时，el-dropdown 会触发 @command 事件，把 command="logout" 里的 "logout" 传进来，所以 cmd 的值就是 "logout"。
      -->
      <el-header class="header">
        <div class="header-left">
          <el-button text size="small" class="collapse-btn" @click="toggleSidebar">
            <el-icon :size="16"><component :is="isCollapse ? Expand : Fold" /></el-icon>
          </el-button>
        </div>
        <!-- 顶部父菜单导航：点击切换侧边栏（显示该父的一级子菜单） -->
         <!--  
              遍历父菜单 把父菜单路径作为index
              点击时 @select会把index的值 传给 handleTopMenuSelect 所以参数path就是被点击的父菜单路径
              高亮和activeParentPath绑定
              由于这里的el-menu 没有开启router所以 el-menu-item不会触发跳转 
              这里的index负责给handleTopMenuSelect传值
          -->
              <!-- 
                这里 <el-icon><component :is="getMenuIcon(p.title)" /></el-icon> 通过title键值对拼图标
              -->
        <el-menu mode="horizontal" class="top-menu" :default-active="activeParentPath" @select="handleTopMenuSelect">
          <!-- 顶部父菜单 index 用 'm-'+menuId：目录(M)的 path 已清空，不能再依赖 path -->
          <el-menu-item v-for="p in parentMenus" :key="p.menuId" :index="'m-' + p.menuId">
            <el-icon><component :is="getMenuIcon(p.title, p.icon)" /></el-icon>
            <span>{{ p.title }}</span>
          </el-menu-item>
        </el-menu>
        <el-dropdown @command="handleCommand">
          <span class="user-name">{{ userInfo.userName || '未登录' }}</span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <!-- 多页签 -->
      <!-- Vue3：<script setup lang="ts"> 里 import 后模板直接可用，不需要 components 选项注册 -->
      <tags-view />

      <!-- 主内容区：keep-alive 按菜单勾选的"缓存页面"白名单缓存组件，勾了切页才不丢输入 -->
      <el-main class="main">
        <!--
        keep-alive include 匹配组件 name（组件加载后才有），所以：
        组件挂载完成时上报自己的 name → 只有当前路由 meta.keepAlive=true（菜单勾了缓存）才会上报
        → 该页面进白名单，切走不销毁；没勾缓存的页面不进白名单，切走即销毁
        ★Vue3 关键修复：vue-router 4 里 <keep-alive> 不能直接包 <router-view>（会警告且缓存失效、onActivated 不触发）
        ★必须用 v-slot 写法：router-view 把渲染的组件交出来，keep-alive 包 <component :is="Component">
        -->
        <router-view v-slot="{ Component }">
          <!-- keep-alive include 匹配组件 name；白名单来自路由 meta.compName（菜单勾了"缓存页面"的页面） -->
          <keep-alive :include="cachedViews">
            <component :is="Component" />
          </keep-alive>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
// Vue3 组合式写法：<script setup lang="ts"> 没有 this、没有 data/methods/computed 选项
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useTagsStore } from '@/stores/tags'
import { getUserMenus } from '@/api/user'
import { logout } from '@/api/login'
import { resetDynamicState } from '@/router'
import TagsView from './components/TagsView.vue'
import SidebarMenu from './components/SidebarMenu.vue'
// 图标：折叠/展开按钮用的图标 + 菜单图标映射工具
import { Fold, Expand } from '@element-plus/icons-vue'
import { getMenuIcon } from '@/utils/menuIcon'
import type { MenuNode } from '@/types'

// 组件名必须保留（keep-alive exclude 靠名字匹配）
defineOptions({ name: 'Layout' })

// Vue3：this.$route → useRoute()；this.$router → useRouter()
const route = useRoute()
const router = useRouter()
// Vue3：原 computed 里的 store/tags 直接在顶层取一次 pinia 实例即可
const store = useUserStore()
const tags = useTagsStore()

// 侧边栏折叠状态：点 header 按钮切换（折叠后 64px 窄条，展开 220px）
const isCollapse = ref(false)
function toggleSidebar() {
  isCollapse.value = !isCollapse.value
}

// ===== 原 computed → computed(() => ...) =====
// 有 store 才有下面的 store；userInfo 兜底 { userName: '' }
// 类型 StoredUser | { userName: string }：没登录时拿不到 userName，模板里 `|| '未登录'` 兜底
const userInfo = computed(() => store.userInfo || { userName: '' })
//永远等于当前路由路径
//路由一变 activeMenu对应的路由地址也就变了
const activeMenu = computed(() => route.path)
// 顶部父菜单 = 顶级菜单（过滤按钮），侧边栏根据它的一级子菜单渲染
// 拿到所有父菜单
const parentMenus = computed(() => (store.menus || []).filter(m => m.menuType !== 'F'))
// 当前选中的父菜单（默认第一个；路由联动时更新）
// 记录用户点了哪一个 响应式变量 handleTopMenuSelect 会把它设成对应的菜单对象。
const activeParent = ref<MenuNode | null>(null)
// 用户点的那个父菜单的对象 但是有兜底 如果刚进页面没点那就是 第一个父菜单
const effectiveParent = computed(() => activeParent.value || parentMenus.value[0])
// 顶部高亮的父菜单 index（目录 path 已清空，改用 'm-'+menuId 定位）
const activeParentPath = computed(() => {
  const p = effectiveParent.value
  return p ? 'm-' + p.menuId : ''
})
// 侧边栏：当前选中父菜单对象里的children属性 过滤掉其中的按钮 就是当前父菜单的子菜单
const sidebarChildren = computed(() =>
  (effectiveParent.value?.children || []).filter(c => c.menuType !== 'F')
)

// ===== 侧边栏目录展开（受控）=====
// 目录(M)的 index 已改成 'm-'+menuId，而 Element Plus 自动展开靠"menu-item 的 index 以 sub-menu 的 index 开头"判断
// 现在 menu-item 的 index 仍是 path、sub-menu 是 menuId，前缀关系断了 → 必须手动维护展开列表
// 规则：路由变化时自动展开所属目录链；用户手动展开的目录保留（合并，不收起）
const openedMenus = ref<string[]>([])
// 在侧边栏子树里找当前路由 path 所属的目录链（祖先目录的 'm-'+menuId，自顶向下收集）
function findOpenedChain(): string[] {
  const chain: string[] = []
  const target = route.path
  const walk = (nodes: MenuNode[]): boolean => {
    for (const n of nodes || []) {
      if (n.path === target) {
        // 当前节点命中：若它渲染成 sub-menu（菜单C挂了子节点，withSelfChildren 场景），它自己也要展开
        // 否则侧边栏把它渲染成 el-menu-item（叶子），不需要展开
        if (n.children && n.children.some(c => c.menuType !== 'F')) {
          chain.unshift('m-' + n.menuId)
        }
        return true
      }
      if (n.children && n.children.length && walk(n.children)) {
        chain.unshift('m-' + n.menuId)
        return true
      }
    }
    return false
  }
  walk(sidebarChildren.value)
  return chain
}
// 路由变化 → 把当前链合并进展开列表（保留用户手动展开的目录）
function syncOpenedMenus() {
  const chain = findOpenedChain()
  if (chain.length) {
    openedMenus.value = Array.from(new Set([...openedMenus.value, ...chain]))
  }
}
watch(() => route.path, syncOpenedMenus)
syncOpenedMenus()
// 用户手动展开/收起目录：同步受控列表（收起时从列表移除，否则 default-openeds 会把它重新顶开）
function handleSubMenuOpen(index: string) {
  if (!openedMenus.value.includes(index)) openedMenus.value.push(index)
}
function handleSubMenuClose(index: string) {
  openedMenus.value = openedMenus.value.filter(i => i !== index)
}

// 在节点树里找是否存在 path（递归）
function findInTree(nodes: MenuNode[], path: string): boolean {
  for (const n of nodes) {
    if (n.path === path) return true
    if (n.children && n.children.length && findInTree(n.children, path)) return true
  }
  return false
}
// 找到 path 所属的父菜单（顶部高亮 + 侧边联动用）
function findParentByPath(path: string): MenuNode | undefined {
  // 循环父菜单 
  for (const p of parentMenus.value) {
  // 如果当前路由路径正好等于某个父菜单自身的 path，那这个父菜单就是它所属的父级，直接返回
    if (p.path === path) return p
    // findInTree 会遍历所有子孙节点，看有没有哪个节点的 path 等于当前路由
    // 如果有子children属性 并且数组长度>0 如果children数组里有和跳转的路由一样的
    // 就返回这个父菜单
    if (p.children && p.children.length && findInTree(p.children, path)) return p
  }
  return undefined
}

// 点击顶部父菜单：切侧边栏 + 跳第一个可直接打开的页面（独立页面则直接打开）
// index 是点击时 el-menu-item 的 :index 值，即 'm-' + menuId（目录 path 已清空，不能用 path 定位）
function handleTopMenuSelect(index: string) {
  const parent = parentMenus.value.find(p => 'm-' + p.menuId === index)
  if (!parent) return
  // activeParent响应变量当前选中父菜单 在menu表的那一行数据
  activeParent.value = parent
  // 路由已平铺：只有菜单(C,有页面)才注册路由，目录(M)没有路由不能跳（会404）
  const pages = (parent.children || []).filter(c => c.menuType === 'C' && c.path)
  const firstPage = pages[0]
  if (firstPage) router.push(firstPage.path!)
  // 目录自身没有 path 了，不再 push parent.path（目录下没页面时点击仅切侧边栏）
}

// 路由变化 → 自动切到所属父菜单（顶部高亮 + 侧边栏联动）
// watch第一个参数要是ref或者reactive  
// route.path 是'system/user' 这种 是普通字符串 靠()=>包一层
// 多参数并且 {}花括号 所以要写成(path) =>
watch(() => route.path, (path) => {
  const parent = findParentByPath(path)
  if (parent) activeParent.value = parent
})

// 路由变化 → 自动加标签（immediate：进入页面先加当前页）
//handler就是watch的回调函数 页面路由一变化 他就把变化的路由 就是新路由值当作参数
//当跳转 满足路由守卫那vue的route就变化了 监听到路由变化触发watch
//调用tags仓库的方法给state里的数组加元素
// Vue3：watch 选项写法 → watch(route, n => {...}, { immediate: true })
//不加的话页面刚加载不会触发 只有路由变化才触发
//加了 immediate，组件一创建就执行一次 handler，这样首屏的标签也能加上。
//加上 immediate：
//一进 Layout 就先执行一次 → 把当前页立刻登记上 → 页签栏有第一个标签 ✓
//虽然第一次登录也是login->第一个子路由 但是此时layout才刚被创建 watch也才刚有 所以这次跳转路由watch无法捕获到
//所以加immediate

//vue全局的route 是reactive对象
watch(route, n => tags.addView(n), { immediate: true })

// ===== keep-alive 缓存白名单 =====
// include 匹配的是组件 name（不是路由 name）；同步加载后组件 name 直接存在路由 meta.compName 里
// 收集规则：已注册路由里 meta.keepAlive=true（菜单勾了"缓存页面"）的页面组件名
const cachedViews = ref<string[]>([])
function refreshCachedViews() {
  // router.getRoutes() 获取当前所有注册路由 然后过滤留下 有meta 并且keepAlive是true的组件名也有的
  // 把这些留下的路由转成组件名数组
  cachedViews.value = router
    .getRoutes()
    .filter(r => r.meta && r.meta.keepAlive && r.meta.compName)
    .map(r => (r.meta as any).compName as string)
}
// 裸调用是最早的比onMounted还早 同步计算（读路由表），且要在 keep-alive 渲染前
refreshCachedViews()
// 因为<keep-alive :include="cachedViews"> 是按当前已注册路由(cachedViews)算的 路由切换时注册状态可能变，所以必须重新收集
// 路由变化 / 菜单"缓存页面"开关变化（store.menus 深变化）时刷新白名单 
// 因为我前端靠按钮改变只变化对应的一个属性 不是整体数组变化 加{deep：true}深度更深能捕捉到单一属性变化
// 菜单管理页拨开关 → updateMenuCache 改 store.menus → 这里重新收集 → 不用刷新页面就生效
watch(() => route.path, refreshCachedViews)
watch(() => store.menus, refreshCachedViews, { deep: true })

// Vue3：created → onMounted，逻辑原样（刷新页面后 menus 可能是空的，补拉一次）
onMounted(async () => {
  // 刷新页面后 menus 可能是空的，补拉一次（接口写在页面里）
  if (!store.menus || store.menus.length === 0) {
    try {
      const res = await getUserMenus()
      store.setMenus(res.data)
    } catch (e) {
      // 失败提示已由 axios 拦截器弹出
    }
  }
})

// ===== 原 methods → 顶层函数 =====
// cmd 是 el-dropdown 的 command 值（这里就是 'logout'）
async function handleCommand(cmd: string) {
  if (cmd === 'logout') {
    // 先通知后端删 Redis 里的 token，失败也继续本地清（不阻塞退出）
    try {
      await logout()
    } catch (e) {
      // 后端删失败也继续退出
    }
    store.logout()
    // 重置动态路由标志：否则 menuFetchTried 仍为 true → 重新登录会跳过拉菜单+权限设置 → 按钮权限丢失
    // 退出登录只清了 "数据"，没清 "开关" 要 让两个开关都恢复原来的值 好重新拉
    // 因为上面onMounted会再拉一次 所以重新登录有菜单 而且路由会存在vue里光清除仓库里的路由表信息 路由还是有的
    // 所以只有按钮会拉不到
    resetDynamicState()
    // 守卫重定向会让 push 的 promise reject，必须 catch 掉
    router.push('/login').catch(() => {})
  }
}
</script>

<style scoped>
.layout {
  height: 100%;
}
.aside {
  background-color: #304156;
  overflow-x: hidden;
  transition: width 0.28s;
}
.header-left {
  display: flex;
  align-items: center;
}
.collapse-btn {
  margin-right: 8px;
}
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  background-color: #2b3a4d;
}
.menu {
  border-right: none;
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
}
/* 顶部父菜单导航：占 header 中间，flex 撑满，去掉默认下边框 */
.top-menu {
  flex: 1;
  margin: 0 12px;
  border-bottom: none;
  background: transparent;
}
.user-name {
  cursor: pointer;
  color: #333;
  font-size: 13px;
}
.main {
  background-color: #f0f2f5;
  overflow: auto;
  /* 内容区：上 6px、左右 6px 紧凑，底部 0 贴底 */
  padding: 6px 6px 0;
}
</style>
