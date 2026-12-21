import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import pinia from './stores/index'
import { useUserStore } from './stores/user'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import { ElMessage, ElMessageBox } from 'element-plus'
// 图标库全量引入：模板里可直接用组件名，如 <el-icon><User /></el-icon>
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
// element-plus 中文语言包（分页"共 X 条 / X条/页"、弹窗"确定/取消"等内置文案变中文）
import zhCn from 'element-plus/es/locale/lang/zh-cn'

const app = createApp(App)

app.use(pinia)
app.use(router)
// element-plus 全量引入，size: 'small' 全局默认小尺寸；locale 中文语言包
app.use(ElementPlus, { size: 'small', locale: zhCn })

// 全量注册所有图标组件：模板里直接用 <el-icon><User /></el-icon> 这种组件名
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 全局按钮权限方法：$hasPermi(['file:delete']) → true / false
// 类型声明在 src/types/index.ts（ComponentCustomProperties 扩展），这里挂实现
app.config.globalProperties.$hasPermi = function (perms: string[]) {
  // 我的权限：登录时收集好存进 pinia 的（如 ['file:upload','file:delete']）
  const myPerms = useUserStore().permissions || []
  // 这个按钮需要的权限：页面传进来的（如 ['file:delete']）
  const needPerms = perms || []

  // 1. 超管：我手里有 '*' 通配 → 任何按钮都能用
  if (myPerms.includes('*')) {
    return true
  }

  // 2. 非超管：按钮要求的权限里，我只要拥有其中任意一个 → 放行
  for (const p of needPerms) {
    if (myPerms.includes(p)) {
      return true
    }
  }

  // 3. 一个都没有 → 没权限
  return false
}

// 顺手挂 $message / $confirm：模板或选项式写法里 this.$message 仍然可用
// 注意：<script setup> 里没有 this，页面里直接 import { ElMessage, ElMessageBox } 使用
app.config.globalProperties.$message = ElMessage
app.config.globalProperties.$confirm = ElMessageBox.confirm

app.mount('#app')
