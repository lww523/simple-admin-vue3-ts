<template>
  <div class="page-wrap">
    <!-- 搜索区 -->
    <el-card class="search-card">
      <el-form inline>
        <el-form-item label="岗位名">
          <!-- Vue3：.native 修饰符已移除，原生事件直接写 @keyup.enter -->
          <el-input v-model="query.postName" placeholder="请输入岗位名" clearable style="width: 180px" @keyup.enter="handleSearch"></el-input>
        </el-form-item>
        <el-form-item label="所属部门">
          <el-select v-model="query.deptId" placeholder="全部部门" clearable style="width: 180px" @change="handleSearch">
            <el-option v-for="d in deptOptions" :key="d.deptId" :label="d.deptName" :value="d.deptId"></el-option>
          </el-select>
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
        <el-button :disabled="!$hasPermi(['system:post:add'])" type="primary" @click="handleAdd">新增岗位</el-button>
      </div>
      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="postId" label="ID" width="70"></el-table-column>
        <el-table-column prop="postName" label="岗位名"></el-table-column>
        <el-table-column label="所属部门" min-width="140">
          <!-- 
            Vue3：slot-scope 改为 #default="{ row }" 
            为了拿到当前行的数据去去deptId 去Map字典拿对应的deptName 用插槽拿到当前行数据
           -->
          <template #default="{ row }">{{ deptNameMap[row.deptId] || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <!-- Vue3：element-plus 没有 type="text"，文字按钮改 link 属性 -->
            <el-button :disabled="!$hasPermi(['system:post:edit'])" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button :disabled="!$hasPermi(['system:post:delete'])" link size="small" class="danger-text" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <!-- Vue3：.sync 修饰符废除，改 v-model:current-page / v-model:page-size -->
      <el-pagination
        class="pagination"
        background
        layout="total, prev, pager, next, sizes"
        :total="total"
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :page-sizes="[10, 20, 50]"
        @current-change="fetchList"
        @size-change="handleSearch"
      ></el-pagination>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <!-- 
      Vue3：:visible.sync 改 v-model 
      @closed="resetForm 弹窗关闭自动执行resetForm方法
      清空表单 然后清空表单红字啥的
     -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="480px" @closed="resetForm">
      <el-form ref="postForm" :model="form" :rules="formRules" label-width="90px">
        <el-form-item label="岗位名" prop="postName">
          <el-input v-model="form.postName" placeholder="请输入岗位名"></el-input>
        </el-form-item>
        <!-- 所属部门：树形选择 + 输入框筛选（filterable 输入文字自动过滤树） -->
        <el-form-item label="所属部门" prop="deptId">
          <el-tree-select
            v-model="form.deptId"
            :data="deptTreeData"
            :props="{ label: 'deptName', children: 'children' }"
            node-key="deptId"
            check-strictly
            filterable
            clearable
            default-expand-all
            placeholder="请输入部门名搜索 / 选择部门"
            style="width: 100%"
          />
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
// <script setup lang="ts"> 里没有 this.$message，直接 import element-plus 的方法用
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPostPage, addPost, updatePost, deletePost } from '@/api/post'
import { getDeptList, getDeptTree } from '@/api/dept'
import type { FormInstance, FormRules } from 'element-plus'
import type { PostVO, PostForm, DeptVO } from '@/types'

// 组件名必须保留（keep-alive exclude 靠名字匹配；开发工具里也好认）
defineOptions({ name: 'PostManage' })

// ===== 原 data → ref()/reactive() =====
const loading = ref(false)
const list = ref<PostVO[]>([])
const total = ref(0)
const query = reactive({
  pageNum: 1,
  pageSize: 10,
  postName: '',
  deptId: null as number | null
})
// 部门下拉（平铺带缩进，搜索区用）
const deptOptions = ref<DeptVO[]>([])
// 部门树（弹窗选部门用，任意层级 + 输入筛选）
const deptTreeData = ref<DeptVO[]>([])
const deptNameMap = ref<Record<number, string>>({})
// 弹窗
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
// 弹窗表单：PostForm 类型（postId 新增时是 null，所以设为可选）
const form = reactive<PostForm>({
  postId: null,
  postName: '',
  deptId: null
})
const formRules: FormRules = {
  postName: [{ required: true, message: '请输入岗位名', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择所属部门', trigger: 'change' }]
}
// 模板 ref="postForm" 拿表单组件实例，用 .value 访问
// FormInstance | null：挂载前是 null，validate 调用处用 ! 断言
const postForm = ref<FormInstance | null>(null)

// ===== 原 computed → computed(() => ...) =====
const dialogTitle = computed(() => (isEdit.value ? '编辑岗位' : '新增岗位'))

// 首次进入也拉数据：onMounted 兜底（keep-alive 异常/不缓存时 onActivated 不触发，页面会空白）
onMounted(() => {
  loadDepts()
  fetchList()
})
// 原 activated → onActivated：keep-alive 缓存页每次切回来都会执行（行为不变）
onActivated(() => {
  loadDepts()
  fetchList()
})

// ===== 原 methods → 顶层函数 =====
// 查询岗位分页
async function fetchList() {
  loading.value = true
  try {
    const res = await getPostPage(query)
    list.value = res.data.records
    total.value = res.data.total
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  } finally {
    loading.value = false
  }
}

async function loadDepts() {
  try {
    // 平铺列表：搜索区下拉 + 表格部门列显示
    const res = await getDeptList()
    const data = res.data || []
    deptNameMap.value = {}
    deptOptions.value = data.map(n => {
      deptNameMap.value[n.deptId] = n.deptName
      return { deptId: n.deptId, deptName: n.deptName }
    })
    // 树形数据：弹窗里选部门用
    const treeRes = await getDeptTree()
    deptTreeData.value = treeRes.data || []
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  }
}

function handleSearch() {
  query.pageNum = 1
  fetchList()
}

function handleReset() {
  query.postName = ''
  query.deptId = null
  handleSearch()
}

function handleAdd() {
  isEdit.value = false
  dialogVisible.value = true
}

function handleEdit(row: PostVO) {
  isEdit.value = true
  dialogVisible.value = true
  form.postId = row.postId
  form.postName = row.postName
  form.deptId = row.deptId
}

async function handleSubmit() {
  // Vue3：validate() 返回 promise，校验不过会 reject → 用 try/catch 接住直接返回
  // ! 非空断言：模板 ref 挂载后一定有值
  try {
    await postForm.value!.validate()
  } catch (e) {
    return
  }
  saving.value = true
  try {
    // 提交体用 PostForm 类型
    const payload: PostForm = {
      postId: form.postId,
      postName: form.postName,
      deptId: form.deptId
    }
    if (isEdit.value) {
      await updatePost(payload)
    } else {
      await addPost(payload)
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

async function handleDelete(row: PostVO) {
  try {
    await ElMessageBox.confirm(`确定删除岗位「${row.postName}」吗？`, '提示', { type: 'warning' })
    await deletePost(row.postId)
    ElMessage.success('删除成功')
    fetchList()
  } catch (e) {
    // 用户取消，或删除失败（失败提示已由 axios 拦截器弹出）
  }
}

function resetForm() {
  // Vue3：reactive 对象不能整体替换，用 Object.assign 覆盖回初始值
  Object.assign(form, { postId: null, postName: '', deptId: null })
  if (postForm.value) postForm.value.clearValidate()
}
</script>

<style scoped>
.page-wrap {
  width: 100%;
  min-width: 0;
  overflow-x: hidden;
}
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
</style>
