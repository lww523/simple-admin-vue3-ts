<template>
  <div>
    <!-- 搜索区 -->
    <el-card class="search-card">
      <el-form inline>
        <el-form-item label="角色名">
          <!-- Vue3：.native 修饰符已移除，原生事件直接写 @keyup.enter；icon 图标属性本次不装图标库，直接删除 -->
          <el-input v-model="query.roleName" placeholder="请输入角色名" clearable style="width: 200px"
            @keyup.enter="handleSearch"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card>
      <div class="toolbar">
        <!-- $hasPermi 全局方法用法不变（main.js 已挂到 globalProperties） -->
        <el-button :disabled="!$hasPermi(['system:role:add'])" type="primary" @click="handleAdd">新增角色</el-button>
      </div>
      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="roleId" label="ID" width="70"></el-table-column>
        <el-table-column prop="roleName" label="角色名"></el-table-column>
        <el-table-column prop="deptName" label="所属部门" width="140">
          <!-- Vue3：slot-scope 改为 #default="{ row }" -->
          <template #default="{ row }">{{ row.deptName || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <!-- Vue3：element-plus 没有 type="text"，文字按钮改 link 属性 -->
            <el-button :disabled="!$hasPermi(['system:role:edit'])" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button :disabled="!$hasPermi(['system:role:delete'])" link size="small" class="danger-text" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <!-- Vue3：.sync 修饰符废除，改 v-model:current-page / v-model:page-size -->
      <el-pagination class="pagination" background layout="total, prev, pager, next, sizes" :total="total"
        v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :page-sizes="[10, 20, 50]"
        @current-change="fetchList" @size-change="handleSearch"></el-pagination>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <!-- Vue3：:visible.sync 改 v-model -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="680px" @closed="resetForm">
      <el-form ref="roleForm" :model="form" :rules="formRules" label-width="90px">
        <el-form-item label="角色名" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入角色名"></el-input>
        </el-form-item>

        <!-- 角色=部门（1:1）：每个角色必须选一个所属部门 -->
        <!-- 树状下拉：部门有层级（总部→门店→分店），普通 select 拍平看不出上下级关系 -->
        <el-form-item label="所属部门" prop="deptId">
          <el-tree-select
            v-model="form.deptId"
            :data="deptTreeData"
            :props="deptTreeProps"
            node-key="deptId"
            filterable
            clearable
            default-expand-all
            placeholder="请选择部门"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="菜单权限" prop="menuIds">
          <div class="tree-box">
            <!-- 搜索定位：输入菜单名/子菜单名/按钮名，树只保留匹配节点（自动带上父级），清空恢复全部 -->
            <el-input v-model="filterText" placeholder="输入菜单名/子菜单名/按钮名定位" clearable
              style="margin-bottom: 8px"></el-input>
            <!-- 
            :props="treeProps" 专门给树表提供 哪个字段是标题、哪个是子节点
            show-checkbox	显示复选框，让用户可以多选菜单节点
            node-key="menuId"	每个节点的唯一标识字段，树组件靠它区分节点、记录勾选状态
            default-expand-all	页面打开时默认展开所有节点
            :filter-node-method="filterNode" 告诉树"怎么判断一个节点要不要显示"（配合 el-tree 的 filter 方法）
            -->
            <el-tree ref="menuTree" :data="menuTreeData" :props="treeProps" show-checkbox node-key="menuId"
              check-strictly default-expand-all :filter-node-method="filterNode"></el-tree>
          </div>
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
import { getRolePage, getRoleById, addRole, updateRole, deleteRole } from '@/api/role'
import { getMenuTree } from '@/api/menu'
import { getDeptTree } from '@/api/dept'
import type { FormInstance, FormRules } from 'element-plus'
import type { RoleVO, RoleForm, DeptVO, MenuNode } from '@/types'

// 组件名必须保留（keep-alive exclude 靠名字匹配）
defineOptions({ name: 'RoleManage' })

// ===== 原 data → ref()/reactive() =====
const loading = ref(false)
const list = ref<RoleVO[]>([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10, roleName: '' })
// 弹窗里的菜单树数据（来自 /menu/tree 接口 → MenuNode[]）
const menuTreeData = ref<MenuNode[]>([])
const treeProps = { label: 'title', children: 'children' }
// 所属部门树状下拉：部门树数据（来自 /dept/tree，带层级）+ 树的字段映射
// el-tree-select 默认 label 取 'label'，部门树字段叫 deptName，必须用 props 指给它
const deptTreeData = ref<DeptVO[]>([])
const deptTreeProps = { label: 'deptName', children: 'children' }
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
// 弹窗表单：RoleForm 类型（roleId 新增时是 null，所以设为可选）
const form = reactive<RoleForm>({
  roleId: null,
  roleName: '',
  deptId: null,
  menuIds: []
})
const formRules: FormRules = {
  roleName: [{ required: true, message: '请输入角色名', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择所属部门', trigger: 'change' }]
}
// 模板 ref="roleForm" / ref="menuTree" 拿组件实例，用 .value 访问
// FormInstance | null：挂载前是 null，validate 调用处用 ! 断言
const roleForm = ref<FormInstance | null>(null)
// el-tree 组件实例类型：setCheckedKeys/getCheckedKeys/getHalfCheckedKeys 都在实例上
const menuTree = ref<InstanceType<typeof ElTree> | null>(null)

// ===== 菜单权限树的搜索定位 =====
// filterText：搜索框里输入的值
const filterText = ref('')
// filterNode 是 el-tree 的 filter-node-method 回调：
//   返回 true 的节点保留，返回 false 的节点隐藏（但父级会被自动保留，保证链不断）
//   value = 输入框的值，data = 当前这个节点的数据
// 这里的value 是 filter（）里的val
function filterNode(value: string, data: any) {
  if (!value) return true //如果搜索框是空 就返回true 所有节点都显示
  // title 里包含输入的关键词就算命中（.includes 是模糊匹配）
  return (data.title || '').includes(value)
}
// 监听输入框变化，每次输入都调 el-tree 的 filter 方法去过滤定位
watch(filterText, (val) => {
  if (menuTree.value) {
    // 这里的filter是el-tree组件自带的方法 上面获取了el-tree的实例 
    // 这个方法用来不匹配的节点都隐藏 el-tree绑定的数组不变
    // 节点里有管理两个字的就显示 没有的就隐藏 清空搜索框就传了"" 就都显示了
    // 调用filter（）就是告诉树去隐藏没有管理两个字的节点 然后树调用filterNode去遍历查
  menuTree.value.filter(val || '')
}
})

// ===== 原 computed → computed(() => ...) =====
const dialogTitle = computed(() => (isEdit.value ? '编辑角色' : '新增角色'))

// 进页面自动渲染（keep-alive 缓存后，activated 每次切回都会执行）
// 首次进入也拉数据：onMounted 兜底（keep-alive 异常/不缓存时 onActivated 不触发，页面会空白）
onMounted(() => {
  fetchList()
  loadTrees()
})
// 原 activated → onActivated：keep-alive 缓存页每次切回来都会执行（行为不变）
onActivated(() => {
  fetchList()
  loadTrees()
})

// ===== 原 methods → 顶层函数 =====
async function fetchList() {
  loading.value = true
  try {
    const res = await getRolePage(query)
    list.value = res.data.records
    total.value = res.data.total
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  } finally {
    loading.value = false
  }
}

async function loadTrees() {
  try {
    const menuRes = await getMenuTree()
    menuTreeData.value = menuRes.data
    // 部门树（带层级，直接喂给 el-tree-select）
    const deptRes = await getDeptTree()
    deptTreeData.value = deptRes.data || []
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  }
}

function handleSearch() {
  query.pageNum = 1
  fetchList()
}

function handleReset() {
  query.roleName = ''
  handleSearch()
}

function handleAdd() {
  //确定弹窗标题
  isEdit.value = false
  //dialogVisible变了 弹窗会开关 开弹窗 vue会安排dom更新这个时候nextTick就会捕捉到 等dom更新完了再走
  dialogVisible.value = true
  // 新增时确保树节点可勾选（弹窗打开时树已渲染）
  // Vue3：this.$nextTick → 从 vue 导入的 nextTick
  nextTick(() => {
    setTreeChecked(menuTree.value, [])
  })
}

// 编辑：拉详情回显（row 是表格当前行 RoleVO）
async function handleEdit(row: RoleVO) {
  //确定弹窗标题
  isEdit.value = true
  dialogVisible.value = true
  try {
    const res = await getRoleById(row.roleId)
    const d = res.data
    form.roleId = d.roleId
    form.roleName = d.roleName
    form.deptId = d.deptId
    nextTick(() => {
      //新增时 keys是空 编辑时才有可能有数据
      setTreeChecked(menuTree.value, d.menuIds || [])
    })
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  }
}

//ref=树组件 这个树有node-key 才能用setCheckedKeys  keys就是node-key绑定的属性的值
// 回显勾选：setCheckedKeys 把keys里的数据给treeRef让他去勾选
// treeRef 是 el-tree 的组件实例（可能为 null：弹窗没渲染时没有实例）
// InstanceType<typeof ElTree> typeof ElTree是element-plus里的树组件 InstanceType<typeof ElTree>	拿到 ElTree 的实例类型
// 页面里 <el-tree  ref = "menuTree" menuTree就是 没渲染好时就是null
function setTreeChecked(treeRef: InstanceType<typeof ElTree> | null, keys: number[]) {
  //组件实例拿到才走 弹窗没渲染时是没有树的组件实例的 要等弹窗里的树渲染好
  if (!treeRef) return
  //setCheckedKeys是树组件的实例方法
  treeRef.setCheckedKeys(keys)
}

async function handleSubmit() {
  // Vue3：validate() 返回 promise，校验不过会 reject → 用 try/catch 接住直接返回
  // ! 非空断言：模板 ref 挂载后一定有值
  try {
    await roleForm.value!.validate()
  } catch (e) {
    return
  }
  //控制按钮能不能多次点的
  saving.value = true
  try {
    const tree = menuTree.value
    let menuIds: number[]
    if (tree) {
      menuIds = tree.getCheckedKeys() as number[]
    } else {
      menuIds = []
    }
    // 提交体用 RoleForm 类型
    const payload: RoleForm = {
      roleId: form.roleId,
      roleName: form.roleName,
      deptId: form.deptId,
      menuIds: menuIds
    }
    // isEdit = false 新增 true 修改
    if (isEdit.value) {
      await updateRole(payload)
    } else {
      await addRole(payload)
    }
    ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
    dialogVisible.value = false
    fetchList()
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  } finally {
    saving.value = false
  }
}

async function handleDelete(row: RoleVO) {
  try {
    await ElMessageBox.confirm(`确定删除角色「${row.roleName}」吗？删除后用户将失去该角色。`, '提示', { type: 'warning' })
    await deleteRole(row.roleId)
    ElMessage.success('删除成功')
    fetchList()
  } catch (e) {
    // 用户取消，或删除失败（失败提示已由 axios 拦截器弹出）
  }
}

function resetForm() {
  // Vue3：reactive 对象不能整体替换，用 Object.assign 覆盖回初始值
  Object.assign(form, { roleId: null, roleName: '', deptId: null, menuIds: [] })
  if (roleForm.value) roleForm.value.clearValidate()
}
</script>

<style scoped>
.search-card {
  margin-bottom: 12px;
}

.toolbar {
  margin-bottom: 12px;
}

.pagination {
  margin-top: 14px;
  text-align: right;
}

.danger-text {
  color: #f56c6c;
}

.tree-box {
  width: 100%;
  max-height: 260px;
  overflow-y: auto;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 6px;
}
</style>
