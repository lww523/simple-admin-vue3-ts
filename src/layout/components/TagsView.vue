<template>
  <!--  
    @contextmenu 监听右键点击事件 prevent 阻止浏览器默认右键菜单弹出 绑定openMenu方法
    @wheel.prevent：鼠标在页签栏上滚轮上下滚 → 转成横向滚动（滚动条已隐藏）
    .prevent 阻止默认行为（页面随滚轮上下滚），只让页签左右移动
    -->
  <div class="tags-view" @wheel.prevent="handleWheel">
    <router-link
      v-for="tag in store.visitedViews"
      :key="tag.path"
      :to="{ path: tag.path, query: tag.query || {} }"
      class="tag"
      :class="{ active: tag.path === route.path }"
      @contextmenu.prevent="openMenu(tag, $event)"
    >
      <el-icon><component :is="getMenuIcon(tag.title)" /></el-icon>
      {{ tag.title }}
      <!-- 
        只有一个页签 还有仓库里的fixedMap键值对里是1的都不能有
      -->
      <span v-if="store.visitedViews.length > 1 && store.fixedMap[tag.path] !== 1" class="tag-close" @click.prevent="closeTag(tag)">×</span>
    </router-link>

    <!-- 
     (能不能点击关闭当前) 右键这里 首先判断当前右击的这个页签他 有没有设置不能关闭 并且不能是第一个页签&&不能只剩这一个页签 
     (关闭左侧) 当前页签下标不能是小于0或者等于0
     (关闭右侧) 当前页签下标要小于等于 页签数组的长度
    -->
    <div v-show="menu.visible" class="contextmenu" :style="{ left: menu.left + 'px', top: menu.top + 'px' }">
      <div class="contextmenu-item" :class="{ disabled: (menu.index === 0 && store.visitedViews.length === 1) || (menu.tag && store.fixedMap[menu.tag.path] === 1) }" @click="closeCurrent">关闭当前</div>
      <div class="contextmenu-item" :class="{ disabled: menu.index <= 0 }" @click="closeLeft">关闭左侧</div>
      <div class="contextmenu-item" :class="{ disabled: menu.index >= store.visitedViews.length - 1 }" @click="closeRight">关闭右侧</div>
      <div class="contextmenu-item" @click="closeOthers">关闭其他</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useTagsStore, type VisitedView } from '@/stores/tags'
import { getMenuIcon } from '@/utils/menuIcon'

defineOptions({ name: 'TagsView' })

const store = useTagsStore()
const route = useRoute()
const router = useRouter()

// 响应式对象menu
//
const menu = reactive({
  // 显不显示 右键的小窗
  visible: false,
  // 菜单的 left 定位
  left: 0,
  // 菜单的 top 定位
  top: 0,
  // 当前右键的是第几个页签
  index: -1,

  // 当前右键的页签对象
  // 这个null是null值不是属性 tag是VisitedView类 但是当前值是null
  tag: null as VisitedView | null
})

// 鼠标滚轮：上下滚 → 左右滚动页签栏（滚动条已隐藏，用滚轮代替"框"）
function handleWheel(e: WheelEvent) {
  const el = e.currentTarget as HTMLElement
  // deltaMode=0 是像素（普通鼠标滚轮）；deltaMode=1 是"行"单位（部分触控板/旧设备），*16 转成像素量
  const deltaY = e.deltaMode === 1 ? e.deltaY * 16 : e.deltaY
  // deltaX + deltaY：普通滚轮只有 deltaY；按住 Shift 滚轮浏览器会给 deltaX（横向），也兼容进来
  el.scrollLeft += e.deltaX + deltaY
}

// 右键标签 记下点击位置 页签下标和页签本身
// e可以拿到坐标 
function openMenu(tag: VisitedView, e: MouseEvent) {
  menu.visible = true
  menu.left = e.clientX
  menu.top = e.clientY
  menu.index = store.visitedViews.findIndex(v => v.path === tag.path)
  menu.tag = tag
}

function closeMenu() {
  menu.visible = false
}

// 点击页面其它地方就收起右键菜单
// 组件挂载时 给整个页面绑定一个点击事件 点击任意空白处就关闭右键菜单
onMounted(() => document.addEventListener('click', closeMenu))
// 组件销毁时 把刚才绑定的点击事件移除掉
onUnmounted(() => document.removeEventListener('click', closeMenu))

// 关闭单个页签：是当前页时，关完跳回最后一个标签
function closeTag(tag: VisitedView) {
  // 固定页签不能关闭
  if (store.fixedMap[tag.path] === 1) return
  store.delView(tag.path)
  if (tag.path === route.path) {
    const views = store.visitedViews
    const last = views[views.length - 1]
    if (last) {
      router.push({ path: last.path, query: last.query || {} }).catch(() => {})
    }
  }
}

function closeCurrent() {
  closeMenu()
  // 只剩一个时不能关，保证至少留一个
  if (menu.tag && store.visitedViews.length > 1) {
    closeTag(menu.tag)
  }
}

// 批量关闭后，如果当前激活页签被删了，就跳到右键的那个页签
// 如果在第3个标签显示页面 右键第五个标签删除左侧所有 会跳转到第五个标签兜底
// 如果第五个标签页面删除左侧所有 因为当前页还存在所以不动
function ensureNavigate(tag: VisitedView) {
  // 如果当前页 在数组里不存在了 就跳转到右键的标签页
  if (!store.visitedViews.some(v => v.path === route.path)) {
    router.push({ path: tag.path, query: tag.query || {} }).catch(() => {})
  }
}

// 在数组里从下标0 一直善道当前下标
function closeLeft() {
  closeMenu()
  if (menu.tag && menu.index > 0) {
    store.closeLeft(menu.tag.path)
    ensureNavigate(menu.tag)
  }
}

function closeRight() {
  closeMenu()
  if (menu.tag && menu.index < store.visitedViews.length - 1) {
    store.closeRight(menu.tag.path)
    ensureNavigate(menu.tag)
  }
}

function closeOthers() {
  closeMenu()
  if (menu.tag) {
    store.closeOthers(menu.tag.path)
    ensureNavigate(menu.tag)
  }
}
</script>

<style scoped>
.tags-view {
  display: flex;
  flex-shrink: 0;
  flex-wrap: nowrap;
  gap: 8px;
  padding: 8px 12px;
  overflow-x: auto;
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
  /* 隐藏横向滚动条（保留滚动能力，滚轮代替）：Firefox */
  scrollbar-width: none;
}
/* Chrome / Edge / Safari：连滚动条槽一起藏掉 */
.tags-view::-webkit-scrollbar {
  display: none;
}
.tag {
  display: inline-flex;
  flex-shrink: 0;
  align-items: center;
  gap: 4px;
  padding: 3px 8px;
  font-size: 12px;
  color: #495060;
  background-color: #f5f5f5;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  text-decoration: none;
  cursor: pointer;
}
.tag.active {
  color: #fff;
  background-color: #409eff;
  border-color: #409eff;
}
.tag-close {
  font-size: 12px;
  cursor: pointer;
}
.tag-close:hover {
  color: #f56c6c;
}
.contextmenu {
  position: fixed;
  z-index: 3000;
  min-width: 120px;
  padding: 4px 0;
  background-color: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.15);
}
.contextmenu-item {
  padding: 6px 16px;
  font-size: 13px;
  color: #303133;
  cursor: pointer;
}
.contextmenu-item:hover {
  background-color: #f5f7fa;
}
.contextmenu-item.disabled {
  color: #c0c4cc;
  cursor: not-allowed;
  background-color: #fff;
}
</style>
