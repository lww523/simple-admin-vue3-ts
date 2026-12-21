<template>
  <div class="page-wrap">
    <!-- 搜索区 -->
    <el-card class="search-card">
      <el-form inline>
        <el-form-item label="参数名称">
          <!-- Vue3：.native 修饰符已移除，原生事件直接写 @keyup.enter -->
          <el-input v-model="query.configName" placeholder="请输入参数名称" clearable style="width: 200px"
            @keyup.enter="handleSearch"></el-input>
        </el-form-item>
        <el-form-item label="参数键">
          <el-input v-model="query.configKey" placeholder="请输入参数键" clearable style="width: 200px"
            @keyup.enter="handleSearch"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
     <!-- 
      当单元格里文字太长、超出列宽时，自动变成省略号；鼠标移上去时，再用 tooltip 浮层显示完整内容。
     -->
    <el-card>
      <div class="toolbar">
        <el-button :disabled="!$hasPermi(['config:add'])" type="primary" @click="handleAdd">新增参数</el-button>
        <!-- 写入Redis：把全部参数全量同步进 Redis（手动按钮，对应后端 syncRedis） -->
        <el-button :disabled="!$hasPermi(['config:sync'])" :loading="syncing" @click="handleSyncRedis">写入Redis</el-button>
      </div>
      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column type="index" label="序号" width="60"></el-table-column>
        <el-table-column prop="configName" label="参数名称" show-overflow-tooltip></el-table-column>
        <el-table-column prop="configKey" label="参数键" min-width="120" show-overflow-tooltip></el-table-column>
        <el-table-column prop="configValue" label="参数值" min-width="120" show-overflow-tooltip></el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip></el-table-column>
        <el-table-column label="创建时间" min-width="130">
          <!-- Vue3：slot-scope 改为 #default="{ row }" -->
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <!--
            :disabled=true 隐藏 为false才显示
            所以$hasPermi(['config:edit'])返回true 这个按钮才显示 所以有权限才显示
            -->
            <!-- Vue3：element-plus 没有 type="text"，文字按钮改 link 属性 -->
            <el-button :disabled="!$hasPermi(['config:edit'])" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button :disabled="!$hasPermi(['config:delete'])" link size="small" class="danger-text" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <!-- Vue3：.sync 修饰符废除，改 v-model:current-page / v-model:page-size -->
      <el-pagination class="pagination" background layout="total, prev, pager, next, sizes" :total="total"
        v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :page-sizes="[10, 20, 50]"
        @current-change="fetchList" @size-change="handleSearch"></el-pagination>
    </el-card>

    <!-- 新增/编辑弹窗（新增和编辑共用一个弹窗，用 isEdit 区分） -->
    <!-- Vue3：:visible.sync 改 v-model -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="480px" @closed="resetForm">
      <el-form :model="form" label-width="80px">
        <el-form-item label="参数名称">
          <el-input v-model="form.configName" placeholder="给人看的，如：上传大小上限"></el-input>
        </el-form-item>
        <el-form-item label="参数键">
          <el-input v-model="form.configKey" :disabled="isEdit" placeholder="给代码用的，如：upload_limit"></el-input>
        </el-form-item>
        <el-form-item label="参数值">
          <el-input v-model="form.configValue" placeholder="如：10"></el-input>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" placeholder="选填"></el-input>
        </el-form-item>
      </el-form>
      <!-- Vue3：具名插槽 slot="footer" 改 #footer -->
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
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
import { getConfigPage, addConfig, updateConfig, deleteConfig, syncConfigRedis } from '@/api/config'
import type { ConfigVO, ConfigForm } from '@/types'

// 组件名必须保留（keep-alive exclude 靠名字匹配；开发工具里也好认）
defineOptions({ name: 'ConfigManage' })

// ===== 原 data → ref()/reactive() =====
const loading = ref(false)
const syncing = ref(false)
const submitting = ref(false)
const list = ref<ConfigVO[]>([])
const total = ref(0)
const query = reactive({
  pageNum: 1,
  pageSize: 10,
  configName: '',
  configKey: ''
})
const dialogVisible = ref(false)
// 新增/编辑共用弹窗：isEdit=false 新增，true 编辑（和其他页面统一）
const isEdit = ref(false)
// 弹窗标题跟着 isEdit 变
const dialogTitle = computed(() => (isEdit.value ? '编辑参数' : '新增参数'))
// 弹窗表单：ConfigForm 类型（configId 新增时是 null，所以设为可选）
const form = reactive<ConfigForm>({
  configId: null,
  configName: '',
  configKey: '',
  configValue: '',
  remark: ''
})

// 首次进入也拉数据：onMounted 兜底（keep-alive 异常/不缓存时 onActivated 不触发，页面会空白）
onMounted(() => {
  fetchList()
})
// 原 activated → onActivated：keep-alive 缓存页每次切回来都会执行（行为不变）
onActivated(() => {
  fetchList()
})

// ===== 原 methods → 顶层函数 =====
// 分页列表
async function fetchList() {
  loading.value = true
  try {
    const res = await getConfigPage(query)
    list.value = res.data.records
    total.value = res.data.total
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  } finally {
    loading.value = false
  }
}

// 新增：先贴"新增"标签，清空表单打开弹窗
function handleAdd() {
  isEdit.value = false
  // Vue3：reactive 对象不能整体替换，用 Object.assign 覆盖回初始值
  Object.assign(form, { configId: null, configName: '', configKey: '', configValue: '', remark: '' })
  dialogVisible.value = true
}

// 编辑：先贴"编辑"标签，把当前行数据塞进表单
// row 是表格当前行（ConfigVO），Object.assign 整行覆盖到表单
function handleEdit(row: ConfigVO) {
  isEdit.value = true
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

// 提交新增/编辑
async function handleSubmit() {
  if (!form.configName || !form.configName.trim()) {
    ElMessage.warning('请输入参数名称')
    return
  }
  if (!form.configKey || !form.configKey.trim()) {
    ElMessage.warning('请输入参数键')
    return
  }
  if (!form.configValue || !form.configValue.trim()) {
    ElMessage.warning('请输入参数值')
    return
  }
  submitting.value = true
  // isEdit=false 走新增接口，true 走修改接口
  const request = isEdit.value ? updateConfig(form) : addConfig(form)
  try {
    await request
    ElMessage.success("新增成功")
    dialogVisible.value = false
    fetchList()
  } catch (e) {

  } finally {
    submitting.value = false                 // 收尾
  }
}

// 写入Redis（全量同步，后端会把所有参数刷进 Redis）
async function handleSyncRedis() {
  // Vue3：原 this.$confirm().then().catch() 改为 async/await + try/catch，行为不变
  try {
    await ElMessageBox.confirm('确定把全部参数同步写入 Redis 吗？', '提示', { type: 'warning' })
    syncing.value = true
    try {
      const res = await syncConfigRedis()
      ElMessage.success(res.msg || '同步成功')
    } catch (e) {
      // 失败提示已由 axios 拦截器弹出
    } finally {
      syncing.value = false
    }
  } catch (e) {
    // 用户取消
  }
}

// 删除
async function handleDelete(row: ConfigVO) {
  try {
    await ElMessageBox.confirm(`确定删除参数「${row.configName}」吗？`, '提示', { type: 'warning' })
    await deleteConfig(row.configId)
    ElMessage.success('删除成功')
    fetchList()
  } catch (e) {
    // 用户取消，或删除失败（失败提示已由 axios 拦截器弹出）
  }
}

function handleSearch() {
  query.pageNum = 1
  fetchList()
}

function handleReset() {
  query.configName = ''
  query.configKey = ''
  handleSearch()
}

function resetForm() {
  Object.assign(form, { configId: null, configName: '', configKey: '', configValue: '', remark: '' })
}

// "2026-10-15T09:28:34" → "2026-10-15 09:28:34"
function formatTime(time: string): string {
  return time ? time.replace('T', ' ') : '-'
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
