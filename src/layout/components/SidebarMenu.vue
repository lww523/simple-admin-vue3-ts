<template>
  <template v-for="node in nodes" :key="node.menuId">
    <!-- 有子菜单（目录或挂了子节点的菜单）：渲染成可展开的子菜单，点标题只展开不跳转 -->
    <!-- 目录(M)不注册路由、path 已清空，index 改用 menuId 做唯一标识（前缀 m- 防与页面 path 撞串） -->
    <el-sub-menu v-if="node.children && filteredChildren(node).length" :index="'m-' + node.menuId">
      <template #title>
        <!-- 
          通过表里的icon属性 第一个title是去iconMap里兜底的
          然后第二个是菜单里弹窗选择的
         -->
          <!-- 
           Element Plus 的图标容器，用来统一控制图标大小、颜色、对齐方式
           Vue 内置组件，:is 绑定什么组件，就渲染什么组件
           是靠getMenuIcon()传key 去拿到value 然后<component :is="..."> 负责决定具体渲染哪个图标组件
          -->
        <el-icon>
          <!-- getMenuIcon(node.title, node.icon) 返回的是 Element Plus 图标组件本身 -->
          <component :is="getMenuIcon(node.title, node.icon)" />
        </el-icon>
        <span>{{ node.title }}</span>
      </template>
      <!-- 递归渲染自己的子菜单（支持任意层级） -->
      <!-- withSelfChildren：页面(C)挂了子菜单时，把自己页面作为第一项，原页面入口不丢 -->
      <sidebar-menu :nodes="withSelfChildren(node)" />
    </el-sub-menu>

    <!-- 叶子（菜单页）：点击跳转路由 -->
    <el-menu-item v-else :index="node.path || ''">
      <el-icon>
        <component :is="getMenuIcon(node.title, node.icon)" />
      </el-icon>
      <span>{{ node.title }}</span>
    </el-menu-item>
  </template>
</template>

<script setup lang="ts">
import { getMenuIcon } from '@/utils/menuIcon'
import type { MenuNode } from '@/types'

// 递归组件必须有 name（script setup 里默认用文件名自引用，这里显式声明更保险）
defineOptions({ name: 'SidebarMenu' })

defineProps<{ nodes: MenuNode[] }>()

// 过滤掉按钮（F），按钮不进侧边栏
function filteredChildren(node: MenuNode): MenuNode[] {
  return (node.children || []).filter(c => c.menuType !== 'F')
}

// 页面(C)挂了子菜单：它的原页面路由还在，但侧边栏会变成下拉框、点标题只展开不跳转
// 所以把自己的页面作为下拉里第一个子项（叶子，可点击跳转原路径），保证原页面入口不被"挤掉"
function withSelfChildren(node: MenuNode): MenuNode[] {
  const children = filteredChildren(node)
  if (node.menuType === 'C' && children.length) {
    return [{ ...node, children: [] }, ...children]
  }
  return children
}
</script>
