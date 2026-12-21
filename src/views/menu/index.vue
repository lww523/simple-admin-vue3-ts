<template>
  <div class="page-wrap">
    <el-card>
      <div class="toolbar">
        <!-- Vue3：图标库未装，删除 icon="el-icon-plus" 属性 -->
        <el-button :disabled="!$hasPermi(['system:menu:add'])" type="primary" @click="handleAdd">新增菜单</el-button>
        <!-- 搜索定位：输入关键词，表格只显示匹配的节点（自动带上父级），清空恢复全部 -->
        <el-input v-model="filterText" placeholder="输入菜单名/子菜单名/按钮名定位" clearable
          style="width: 260px; margin-left: 12px"></el-input>
      </div>
      <!-- 
        row-key是每一行的唯一标识
        tree-props是告诉组件当前行的子菜单在 当前行数据里的children属性
      -->
      <el-table :data="displayedTree" v-loading="loading" row-key="menuId" border :tree-props="{ children: 'children' }"
        default-expand-all>
        <el-table-column prop="title" label="菜单名称" min-width="180"></el-table-column>
        <el-table-column label="图标" width="90" align="center">
          <template #default="{ row }">
            <!-- 有 icon 就渲染图标预览；没有就显示 -（老数据走 title 兜底） -->
            <el-icon v-if="row.icon">
              <component :is="getMenuIcon(row.title, row.icon)" />
            </el-icon>
            <span v-else class="no-icon">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" min-width="140"></el-table-column>
        <el-table-column prop="component" label="组件" min-width="120"></el-table-column>
        <el-table-column label="类型" width="80">
          <!-- 
          Vue3：slot-scope 改为 #default="{ row }" 
          为了拿到当前行的menuType 所以用插槽 拿到后通过判断row.menuType来显示
           -->
          <template #default="{ row }">
            {{ row.menuType === 'F' ? '按钮' : row.menuType === 'M' ? '目录' : '菜单' }}
          </template>
        </el-table-column>
        <el-table-column label="固定页签" width="90" align="center">
          <template #default="{ row }">
            <!-- 只有菜单(C)才有固定页签：目录/按钮不显示开关 -->
            <el-switch v-if="row.menuType === 'C'" v-model="row.isFixed" :active-value="1" :inactive-value="0"
              @change="handleToggleFixed(row)"></el-switch>
          </template>
        </el-table-column>
        <el-table-column label="缓存页面" width="90" align="center">
          <template #default="{ row }">
            <!-- 只有菜单(C)才有页面可缓存：目录/按钮不显示开关 -->
            <el-switch v-if="row.menuType === 'C'" v-model="row.isCache" :active-value="1" :inactive-value="0"
              @change="handleToggleCache(row)"></el-switch>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <!-- Vue3：element-plus 没有 type="text"，文字按钮改 link 属性 -->
            <el-button :disabled="!$hasPermi(['system:menu:add'])" link size="small"
              @click="handleAdd(row)">新增下级</el-button>
            <el-button :disabled="!$hasPermi(['system:menu:edit'])" link size="small"
              @click="handleEdit(row)">编辑</el-button>
            <el-button :disabled="!$hasPermi(['system:menu:delete'])" link size="small" class="danger-text"
              @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <!-- Vue3：:visible.sync 改 v-model -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="520px" @closed="resetForm">
      <el-form ref="menuForm" :model="form" :rules="formRules" label-width="90px">
        <el-form-item label="上级菜单" prop="parentId">
          <div class="parent-tree-box">
            <!-- 输入菜单名模糊匹配：树只显示命中节点 -->
            <el-input v-model="parentFilterText" placeholder="输入菜单名搜索定位" clearable size="small"
              class="tree-filter"></el-input>
            <!--
             el-tree 用法 element-plus 与 element-ui 基本一致，属性和事件原样保留 
             props="treeProps告诉树 显示文字取哪个字段 子节点取哪个字段 跟data绑定的数组有关
             highlight-current 是允许当前选中的节点高亮
             :current-node-key="form.parentId"：把当前选中节点和表单里的 parentId 绑定，告诉树"当前应该高亮哪个节点"。
             @node-click="handleParentClick" 点击某个节点 就触发handleParentClick
             -->
            <el-tree ref="parentTree" :data="treeData" :props="treeProps" node-key="menuId" highlight-current
              :current-node-key="form.parentId ?? undefined" default-expand-all :filter-node-method="parentFilterNode"
              @node-click="handleParentClick"></el-tree>
          </div>
          <div class="parent-tip">
            <!-- Vue3：size="mini" → size="small" -->
            <el-button size="small" @click="handleSetTop">设为顶级菜单</el-button>
            <span>点击节点选择上级，不选则为顶级</span>
          </div>
        </el-form-item>
        <el-form-item label="菜单名称" prop="title">
          <el-input v-model="form.title" :placeholder="form.menuType === 'M' ? '如：系统管理' : '如：用户管理'"></el-input>
        </el-form-item>
        <!-- 只有菜单(C)需要路由/组件：目录(M)不注册路由、按钮(F)只填权限标识 -->
        <el-form-item label="路由路径" prop="path" v-if="form.menuType === 'C'">
          <el-input v-model="form.path" placeholder="如：/system/user"></el-input>
        </el-form-item>
        <el-form-item label="组件" v-if="form.menuType === 'C'">
          <el-input v-model="form.component" placeholder="如：user/index"></el-input>
        </el-form-item>
        <!-- 
          菜单图标：目录/菜单可选，按钮(F)没有图标。可搜索全部 Element Plus 图标 
          只有C M 可以拿图标
          -->
        <el-form-item label="菜单图标" v-if="form.menuType !== 'F'">
          <!-- el-select + filterable 可搜索下拉框 option的label是显示在框里的 value是存到v-model里的存到表单里的-->
          <el-select v-model="form.icon" placeholder="选择图标（可搜索）" filterable clearable style="width: 100%">
            <!-- 下拉框渲染图标名字 -->
            <el-option v-for="name in iconNames" :key="name" :label="name" :value="name">
              <!-- 写了插槽 可以图标+名字 -->
               <!-- SidebarMenu.vue利用这里的名字渲染 -->
              <template #default>
                <span class="icon-option">
                  <el-icon>
                    <component :is="ElementPlusIconsVue[name]" />
                  </el-icon>
                  <span>{{ name }}</span>
                </span>
              </template>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="菜单类型">
          <el-radio-group v-model="form.menuType" @change="handleTypeChange">
            <el-radio label="M">目录</el-radio>
            <el-radio label="C">菜单</el-radio>
            <el-radio label="F">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <!-- 只有按钮才需要权限标识 -->
        <el-form-item label="权限标识" v-if="form.menuType === 'F'">
          <el-input v-model="form.perms" placeholder="如：file:upload"></el-input>
        </el-form-item>
        <!-- 只有菜单(页面)才有固定页签：目录/按钮不进页签栏 -->
        <el-form-item label="固定页签" v-if="form.menuType === 'C'">
          <el-switch v-model="form.isFixed" :active-value="1" :inactive-value="0"></el-switch>
          <span class="fixed-tip">开启后该菜单的页签不能关闭</span>
        </el-form-item>
        <!-- 只有菜单(页面)才有缓存：开启后切走再回来，页面输入值不销毁 -->
        <el-form-item label="缓存页面" v-if="form.menuType === 'C'">
          <!-- 打开按钮为1 关闭按钮为0 不写默认:active-value=true :inactive-value=false-->
          <el-switch v-model="form.isCache" :active-value="1" :inactive-value="0"></el-switch>
          <span class="fixed-tip">开启后该页面切换页签不丢失输入</span>
        </el-form-item>
      </el-form>
      <!-- Vue3：具名插槽 slot="footer" 改 #footer -->
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
// Vue3 组合式写法：<script setup lang="ts"> 没有 this、没有 data/methods/computed 选项
// 数据 → ref()/reactive()，函数 → 顶层函数，生命周期 → onXxx
import { ref, reactive, computed, nextTick, watch, onActivated, onMounted } from 'vue'
// <script setup lang="ts"> 里没有 this.$message / this.$confirm，直接 import element-plus 的方法用
import { ElMessage, ElMessageBox, ElTree } from 'element-plus'
import { getMenuTree, addMenu, updateMenu, deleteMenu } from '@/api/menu'
// 切换"缓存页面"后同步已注册路由的 keepAlive 标记（不刷新就生效）
// 增删改后重建动态路由，新菜单不用刷新就能点
import { updateRouteKeepAlive, rebuildDynamicRoutes } from '@/router'
import { getUserMenus } from '@/api/user'
import type { FormInstance, FormRules } from 'element-plus'
import type { MenuNode, MenuForm } from '@/types'
import { useUserStore } from '@/stores/user'
// 图标库全量引入：菜单管理弹窗里选图标（存组件名，如 'User'）
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import { getMenuIcon } from '@/utils/menuIcon'

// 组件名必须保留（keep-alive exclude 靠名字匹配；开发工具里也好认）
defineOptions({ name: 'MenuManage' })

// 固定页签切换后同步本地菜单树（让页签固定立即生效，不用刷新）
const userStore = useUserStore()

// ===== 原 data → ref()/reactive() =====
const loading = ref(false)
// 树数据来自 /menu/tree 接口 → MenuNode[]（和接口返回类型一致）
const treeData = ref<MenuNode[]>([])
// 表格实际显示的数据：搜索时为过滤后的树，清空后等于完整树
const displayedTree = ref<MenuNode[]>([])
const treeProps = { label: 'title', children: 'children' }

// 全量图标组件名列表（弹窗里 el-select 搜索选择用）
// 这里把图标库的过滤掉非导出项然后取key的名字作为数组 iconNames里面全是图标的名字
const iconNames = Object.keys(ElementPlusIconsVue).filter(
  (k) => ['object', 'function'].includes(typeof (ElementPlusIconsVue as any)[k])
)

// ===== 搜索定位（树形表格版）=====
// 搜索框绑定的值
const filterText = ref('')
// 递归过滤：keyword 命中节点或它的子节点里有命中的，就保留（父链不断）
// 用 { ...node, children } 浅拷贝生成新节点，不改原始 treeData（避免污染）
function filterTree(nodes: MenuNode[], keyword: string): MenuNode[] {
  const result: MenuNode[] = []
  for (const node of nodes) {
    // 递归 如果有children属性就要去children属性里找 有输入框内容的节点 如果没有children就是[]
    const children = node.children ? filterTree(node.children, keyword) : []
    // 如果我的父节点有输入的字就除了children的属性加入数组 然后children有就加没有就加[]空数组
    if ((node.title || '').includes(keyword) || children.length > 0) {
      // push一个对象 ...node 展开 node 的所有属性 用新的 children 覆盖旧的 children
      result.push({ ...node, children: children })
    }
  }
  return result
}
// 输入变化 → 重新过滤给表格
watch(filterText, (val) => {
  const keyword = val || ''
  displayedTree.value = keyword ? filterTree(treeData.value, keyword) : treeData.value
})
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
// 弹窗表单：MenuForm 类型（menuId/parentId 新增时是 null，所以设为可选）
// menuType 类型是 MenuType（'M' | 'C' | 'F'），这里默认 'C'（菜单）
const form = reactive<MenuForm>({
  menuId: null,
  parentId: null,
  title: '',
  path: '',
  component: '',
  menuType: 'C',
  icon: '',
  perms: '',
  isFixed: 0,
  isCache: 0
})
const formRules: FormRules = {
  // 按钮(F)没有路由路径，所以 path 不做必填校验，只要求有名字
  title: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }]
}
// 模板 ref="menuForm" / ref="parentTree" 拿组件实例，用 .value 访问
// FormInstance | null：挂载前是 null，validate 调用处用 ! 断言
const menuForm = ref<FormInstance | null>(null)
// el-tree 组件实例类型：InstanceType<typeof ElTree> 是 Element Plus 树组件的实例类型
const parentTree = ref<InstanceType<typeof ElTree> | null>(null)

// ===== 原 computed → computed(() => ...) =====
const dialogTitle = computed(() => (isEdit.value ? '编辑菜单' : '新增菜单'))

// 首次进入也拉数据：onMounted 兜底（keep-alive 异常/不缓存时 onActivated 不触发，页面会空白）
onMounted(() => {
  fetchTree()
})
// 原 activated → onActivated：keep-alive 缓存页每次切回来都会执行（行为不变）
onActivated(() => {
  fetchTree()
})

// ===== 原 methods → 顶层函数 =====
async function fetchTree() {
  loading.value = true
  try {
    const res = await getMenuTree()
    treeData.value = res.data
    displayedTree.value = res.data
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  } finally {
    loading.value = false
  }
}

// 点击上级菜单树节点 → 拿选中节点的 menuId（不能选自己当上级）
// node 是 el-tree 点击的节点数据（MenuNode）
function handleParentClick(node: MenuNode) {
  //form.parentId指在页面表格里选中的行点击编辑 页面里的表单里的上级菜单
  if (form.menuId && node.menuId === form.menuId) {
    ElMessage.warning('不能选择自己作为上级菜单')
    return
  }
  // 
  form.parentId = node.menuId
}

// 设为顶级：清空上级选择，并取消树高亮
// 上级菜单树搜索值：输入后模糊匹配，树只显示命中节点
const parentFilterText = ref('')
// 模糊匹配：菜单名称包含输入值才保留该节点
// data 用 any：el-tree 的 filter-node-method 给的是 TreeNodeData，不是 MenuNode，类型不匹配
function parentFilterNode(value: string, data: any) {
  if (!value) return true
  return (data.title || '').includes(value)
}
watch(parentFilterText, (val) => {
  parentTree.value?.filter(val)
})

// 切换菜单类型：清掉不适用于该类型的字段，避免残留值污染提交
function handleTypeChange(type: string) {
  if (type === 'F') {
    // 按钮：不要路由/组件/固定页签/缓存/图标
    form.path = ''
    form.component = ''
    form.isFixed = 0
    form.isCache = 0
    form.icon = ''
  } else if (type === 'M') {
    // 目录：只做导航不注册路由，路由/组件不需要填，清空避免残留
    form.path = ''
    form.component = ''
    form.perms = ''
    form.isFixed = 0
    form.isCache = 0
  } else {
    // 菜单：不要权限标识
    form.perms = ''
  }
}

function handleSetTop() {
  form.parentId = null
  if (parentTree.value) parentTree.value.setCurrentKey(null)
}

//两个新增按钮共用 参数可传可不传 如果不传就是新增菜单 传了就是新增下级
// parentRow 是可选参数：不传 = 顶级新增，传 = 新增下级（挂到该行下）
function handleAdd(parentRow?: MenuNode) {
  isEdit.value = false
  dialogVisible.value = true
  if (parentRow) {
    form.parentId = parentRow.menuId
  }
}

//点编辑 把当前行的数据传到表单里
function handleEdit(row: MenuNode) {
  isEdit.value = true
  dialogVisible.value = true
  form.menuId = row.menuId
  form.parentId = row.parentId || null
  // row.title 可能没值（可选字段）→ || '' 兜底成空字符串
  form.title = row.title || ''
  form.path = row.path
  // row.component 可能是 null（MenuNode 里 component?: string | null）→ || '' 兜底
  form.component = row.component || ''
  form.menuType = row.menuType || 'C'
  form.icon = row.icon || ''
  form.perms = row.perms || ''
  form.isFixed = row.isFixed || 0
  form.isCache = row.isCache || 0
  // 编辑回显：树渲染后手动高亮父节点
  // Vue3：this.$nextTick → nextTick
  nextTick(() => {
    if (parentTree.value && form.parentId != null) {
      parentTree.value.setCurrentKey(form.parentId)
    }
  })
}

async function handleSubmit() {
  // Vue3：validate() 返回 promise，校验不过会 reject → 用 try/catch 接住直接返回
  // ! 非空断言：模板 ref 挂载后一定有值
  try {
    await menuForm.value!.validate()
  } catch (e) {
    return
  }
  saving.value = true
  try {
    // 提交体用 MenuForm 类型
    const payload: MenuForm = {
      menuId: form.menuId,
      parentId: form.parentId,
      title: form.title,
      path: form.menuType === 'M' ? undefined : form.path,
      component: form.menuType === 'M' ? undefined : form.component,
      menuType: form.menuType,
      icon: form.icon,
      perms: form.perms,
      isFixed: form.isFixed,
      isCache: form.isCache
    }
    if (isEdit.value) {
      await updateMenu(payload)
    } else {
      await addMenu(payload)
    }
    ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
    dialogVisible.value = false
    fetchTree()
    // 同步侧边栏快照 + 重建路由：新菜单不用刷新就能看到、能点
    // 更新 编辑 提交完以后自动拉取最新的菜单树
    syncSidebarAndRoutes()
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  } finally {
    saving.value = false
  }
}

// 行内切换固定页签：只把该菜单的 is_fixed 更新到后端（其他字段不动）
async function handleToggleFixed(row: MenuNode) {
  try {
    await updateMenu({ menuId: row.menuId, isFixed: row.isFixed })
    // 同步本地菜单树的 isFixed，让页签固定立即生效（不用刷新）
    userStore.updateMenuFixed(row.menuId, row.isFixed ?? 0)
    ElMessage.success(row.isFixed === 1 ? '已设为固定页签' : '已取消固定')
  } catch (e) {
    // 更新失败：把开关回滚到原状态
    row.isFixed = row.isFixed === 1 ? 0 : 1
  }
}

// 行内切换缓存页面：保存后端 + 同步本地菜单树 + 更新已注册路由的缓存标记，立即生效
async function handleToggleCache(row: MenuNode) {
  try {
    await updateMenu({ menuId: row.menuId, isCache: row.isCache })
    // 同步本地菜单树的 isCache
    userStore.updateMenuCache(row.menuId, row.isCache ?? 0)
    // 更新已注册路由的 keepAlive 标记：下次进入该页面就按新标记决定是否缓存
    // row.isCache ?? 0 如果 row.isCache 是 null 或 undefined，就当成 0
    //(row.isCache ?? 0) === 1 => 判断它是不是 1，结果是 true 或 false。
    updateRouteKeepAlive(row.menuId, (row.isCache ?? 0) === 1)
    ElMessage.success(row.isCache === 1 ? '已开启页面缓存' : '已关闭页面缓存')
  } catch (e) {
    // 更新失败：把开关回滚到原状态
    row.isCache = row.isCache === 1 ? 0 : 1
  }
}

// 新增/编辑/删除成功后：重新拉当前用户菜单树 → 更新侧边栏快照 + 重建动态路由
// 触发者永远是 admin（菜单管理只有管理员能进），拉自己的菜单 = 全量，正好同步所有新菜单
// 其他账号的菜单由角色勾选决定，登录/刷新时自然拉到，不走这里
async function syncSidebarAndRoutes() {
  try {
    // 自动拉取最新的菜单树
    const res = await getUserMenus()
    // 仓库里更新
    userStore.setMenus(res.data)
    //重建路由表
    rebuildDynamicRoutes(res.data)
  } catch (e) {
    // 拉取失败忽略：刷新页面后守卫会重新拉取恢复
  }
}

async function handleDelete(row: MenuNode) {
  try {
    await ElMessageBox.confirm(`确定删除菜单「${row.title}」吗？`, '提示', { type: 'warning' })
    await deleteMenu(row.menuId)
    ElMessage.success('删除成功')
    fetchTree()
    // 同步侧边栏快照 + 重建路由：被删菜单立即从侧边栏消失、路由移除
    syncSidebarAndRoutes()
  } catch (e) {
    // 用户取消，或删除失败（失败提示已由 axios 拦截器弹出）
  }
}

function resetForm() {
  // Vue3：reactive 对象不能整体替换，用 Object.assign 覆盖回初始值
  Object.assign(form, { menuId: null, parentId: null, title: '', path: '', component: '', menuType: 'C', icon: '', perms: '', isFixed: 0, isCache: 0 })
  if (menuForm.value) menuForm.value.clearValidate()
}
</script>

<style scoped>
.page-wrap {
  width: 100%;
  min-width: 0;
  overflow-x: hidden;
}

.toolbar {
  margin-bottom: 12px;
}

.danger-text {
  color: #f56c6c;
}

.parent-tree-box {
  width: 100%;
  max-height: 200px;
  overflow-y: auto;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 6px;
}

.parent-tip {
  font-size: 12px;
  color: #909399;
  line-height: 1.4;
  margin-top: 4px;
}

.tree-filter {
  margin-bottom: 8px;
}

.fixed-tip {
  font-size: 12px;
  color: #909399;
  margin-left: 8px;
}

.no-icon {
  color: #c0c4cc;
}

.icon-option {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}
</style>
