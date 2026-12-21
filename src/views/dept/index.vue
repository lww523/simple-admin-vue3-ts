<template>
  <div class="page-wrap">
    <el-card>
      <div class="toolbar">
        <!-- 新增顶级部门 -->
        <el-button :disabled="!$hasPermi(['system:dept:add'])" type="primary" @click="handleAdd()">新增部门</el-button>
      </div>
      <!-- 树形表格：row-key 是唯一标识，tree-props 告诉组件子部门在 children 属性里 -->
      <el-table
        :data="list"
        v-loading="loading"
        row-key="deptId"
        border
        :tree-props="{ children: 'children' }"
        default-expand-all
      >
        <el-table-column prop="deptName" label="部门名称" min-width="200"></el-table-column>
        <el-table-column prop="deptId" label="ID" width="80"></el-table-column>
        <el-table-column label="操作" min-width="180">
          <!-- Vue3：slot-scope 改为 #default="{ row }"；element-plus 没有 type="text"，文字按钮改 link 属性 -->
          <template #default="{ row }">
            <el-button :disabled="!$hasPermi(['system:dept:add'])" link size="small" @click="handleAdd(row)">新增下级</el-button>
            <el-button :disabled="!$hasPermi(['system:dept:edit'])" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button :disabled="!$hasPermi(['system:dept:delete'])" link size="small" class="danger-text" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <!-- Vue3：:visible.sync 改 v-model -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="480px" @closed="resetForm">
      <el-form ref="deptForm" :model="form" :rules="formRules" label-width="90px">
        <!-- 上级部门：树选择，任意层级；不选 = 顶级；filterable 输入文字过滤树 -->
        <el-form-item label="上级部门" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="treeData"
            :props="{ label: 'deptName', children: 'children' }"
            node-key="deptId"
            check-strictly
            filterable
            clearable
            default-expand-all
            placeholder="请输入部门名搜索 / 不选则为顶级部门"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="form.deptName" placeholder="请输入部门名称"></el-input>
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
import { ref, reactive, computed, onActivated, onMounted } from 'vue'
// <script setup lang="ts"> 里没有 this.$message / this.$confirm，直接 import element-plus 的方法用
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDeptTree, addDept, updateDept, deleteDept } from '@/api/dept'
import type { FormInstance, FormRules } from 'element-plus'
import type { DeptVO, DeptForm } from '@/types'

// 组件名必须保留（keep-alive exclude 靠名字匹配）
defineOptions({ name: 'DeptManage' })

// ===== 原 data → ref()/reactive() =====
const loading = ref(false)
// 树形数据（/dept/tree 返回，带 children）
const list = ref<DeptVO[]>([])
// 上级部门选择器的数据源（同一棵树）
const treeData = ref<DeptVO[]>([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
// 弹窗表单：DeptForm 类型（deptId/parentId 新增时是 null，所以设为可选）
const form = reactive<DeptForm>({
  deptId: null,
  deptName: '',
  parentId: null
})
const formRules: FormRules = {
  deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }]
}
// 模板 ref="deptForm" 拿表单组件实例，用 .value 访问
// FormInstance | null：挂载前是 null，validate 调用处用 ! 断言
const deptForm = ref<FormInstance | null>(null)

// ===== 原 computed → computed(() => ...) =====
const dialogTitle = computed(() => (isEdit.value ? '编辑部门' : '新增部门'))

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
    const res = await getDeptTree()
    list.value = res.data
    treeData.value = res.data
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  } finally {
    loading.value = false
  }
}

// 新增部门：不传 = 新增顶级；传了 row = 新增该部门的下级
function handleAdd(parentRow?: DeptVO) {
  isEdit.value = false
  dialogVisible.value = true
  if (parentRow) {
    form.parentId = parentRow.deptId
  }
}

// 编辑：回显当前行数据（row 是表格当前行 DeptVO）
function handleEdit(row: DeptVO) {
  isEdit.value = true
  dialogVisible.value = true
  form.deptId = row.deptId
  form.deptName = row.deptName
  form.parentId = row.parentId || null
}

async function handleSubmit() {
  // Vue3：validate() 返回 promise，校验不过会 reject → 用 try/catch 接住直接返回
  // ! 非空断言：模板 ref 挂载后一定有值
  try {
    await deptForm.value!.validate()
  } catch (e) {
    return
  }
  saving.value = true
  try {
    // 提交体用 DeptForm 类型：parentId 空/清空 → 0（顶级）
    const payload: DeptForm = {
      deptId: form.deptId,
      deptName: form.deptName,
      parentId: form.parentId ?? 0
    }
    if (isEdit.value) {
      await updateDept(payload)
    } else {
      await addDept(payload)
    }
    ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
    dialogVisible.value = false
    fetchTree()
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  } finally {
    saving.value = false
  }
}

// 删除（后端校验：有子部门会拦截并返回提示）
async function handleDelete(row: DeptVO) {
  try {
    await ElMessageBox.confirm(`确定删除部门「${row.deptName}」吗？`, '提示', { type: 'warning' })
    await deleteDept(row.deptId)
    ElMessage.success('删除成功')
    fetchTree()
  } catch (e) {
    // 用户取消，或删除失败（失败提示已由 axios 拦截器弹出）
  }
}

function resetForm() {
  // Vue3：reactive 对象不能整体替换，用 Object.assign 覆盖回初始值
  Object.assign(form, { deptId: null, deptName: '', parentId: null })
  if (deptForm.value) deptForm.value.clearValidate()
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
</style>
