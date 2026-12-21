<template>
  <div class="page-wrap">
    <el-row class="dict-row" :gutter="12">
      <!-- 左侧：字典类型（彩色卡片列表，点击选中） -->
      <el-col :span="14">
        <el-card class="panel" shadow="never">
          <div class="panel-head">
            <span class="panel-title">字典类型</span>
            <el-button :disabled="!$hasPermi(['dict:add'])" type="primary" size="small" @click="handleAdd">新增字典</el-button>
          </div>
          <div class="type-search">
            <el-input v-model="query.dictName" placeholder="按字典名称搜索" clearable style="width: 150px"
              @keyup.enter="handleSearch"></el-input>
            <el-button type="primary" size="small" @click="handleSearch">查询</el-button>
            <el-button size="small" @click="handleReset">重置</el-button>
          </div>

          <!-- 类型表格：名称彩色可点（一眼发现可点击），点击行选中右侧联动 -->
          <div class="type-table-wrap">
            <el-table
              :data="list"
              v-loading="loading"
              border
              stripe
              highlight-current-row
              :height="'100%'"
              @row-click="handleTypeClick"
            >
              <el-table-column type="index" label="序号" width="55"></el-table-column>
              <el-table-column label="字典名称" min-width="110">
                <template #default="{ row }">
                  <span class="type-link">{{ row.dictName }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="dictType" label="字典类型" min-width="95"></el-table-column>
              <el-table-column label="状态" width="75">
                <template #default="{ row }">
                  <el-tag :type="row.status === 0 ? 'success' : 'danger'" size="small">{{ row.status === 0 ? '正常' : '停用' }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100" fixed="right">
                <template #default="{ row }">
                  <el-button :disabled="!$hasPermi(['dict:edit'])" link size="small" @click.stop="handleEdit(row)">编辑</el-button>
                  <el-button :disabled="!$hasPermi(['dict:delete'])" link size="small" class="danger-text" @click.stop="handleDelete(row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <el-pagination
            class="pagination"
            background
            layout="total, sizes, prev, pager, next"
            :total="total"
            v-model:current-page="query.pageNum"
            v-model:page-size="query.pageSize"
            :page-sizes="[10, 20, 50]"
            @current-change="fetchList"
            @size-change="handleSearch"
          ></el-pagination>
        </el-card>
      </el-col>

      <!-- 右侧：当前选中类型的字典数据（头部颜色跟随选中类型） -->
      <el-col :span="10">
        <el-card class="panel" shadow="never">
          <div class="data-head" :style="{ borderLeftColor: currentColor.main }">
            <span class="head-title">
              {{ currentDictName ? '字典数据 · ' + currentDictName + '（' + currentDictType + '）' : '字典数据（全部）' }}
            </span>
            <el-button :disabled="!$hasPermi(['dict:data:add']) || !currentDictType" type="primary" size="small"
              @click="handleDataAdd">新增数据</el-button>
          </div>
          <div class="data-body">
            <div class="data-search">
              <el-input v-model="dataQuery.dictLabel" placeholder="按显示值搜索" clearable style="width: 160px"
                @keyup.enter="handleDataSearch"></el-input>
              <el-button type="primary" size="small" @click="handleDataSearch">查询</el-button>
            </div>
            <!-- 表格撑满剩余高度（height 100%），数据多时内部滚动 -->
            <div class="data-table-wrap">
              <el-table :data="dataList" v-loading="dataLoading" border stripe :height="'100%'">
                <el-table-column type="index" label="序号" width="50"></el-table-column>
                <el-table-column prop="dictLabel" label="显示值" min-width="80"></el-table-column>
                <el-table-column prop="dictValue" label="键值" min-width="70"></el-table-column>
                <el-table-column prop="sort" label="排序" width="70"></el-table-column>
                <el-table-column label="操作" width="100" fixed="right">
                  <template #default="{ row }">
                    <el-button :disabled="!$hasPermi(['dict:data:edit'])" link size="small" @click="handleDataEdit(row)">编辑</el-button>
                    <el-button :disabled="!$hasPermi(['dict:data:delete'])" link size="small" class="danger-text" @click="handleDataDelete(row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
            <el-pagination
              class="pagination"
              background
              layout="total, prev, pager, next, sizes"
              :total="dataTotal"
              v-model:current-page="dataQuery.pageNum"
              v-model:page-size="dataQuery.pageSize"
              :page-sizes="[10, 20, 50]"
              @current-change="fetchDataList"
              @size-change="handleDataSearch"
            ></el-pagination>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 左侧：字典类型 新增/编辑弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="440px" @closed="resetForm">
      <el-form ref="typeForm" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="字典名称" prop="dictName">
          <el-input v-model="form.dictName" placeholder="如：用户状态"></el-input>
        </el-form-item>
        <el-form-item label="字典类型" prop="dictType">
          <el-input v-model="form.dictType" placeholder="如：user_status" :disabled="isEdit"></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="正常" :value="0"></el-option>
            <el-option label="停用" :value="1"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 右侧：字典数据 新增/编辑弹窗 -->
    <el-dialog :title="dataDialogTitle" v-model="dataDialogVisible" width="440px" @closed="resetDataForm">
      <el-form ref="dataForm" :model="dataForm" :rules="dataFormRules" label-width="80px">
        <el-form-item label="显示值" prop="dictLabel">
          <el-input v-model="dataForm.dictLabel" placeholder="如：启用"></el-input>
        </el-form-item>
        <el-form-item label="键值" prop="dictValue">
          <el-input v-model="dataForm.dictValue" placeholder="如：0"></el-input>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="dataForm.sort" :min="1" style="width: 100%"></el-input-number>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dataDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="dataSaving" @click="handleDataSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onActivated, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getDictTypePage, addDictType, updateDictType, deleteDictType,
  getDictDataPage, addDictData, updateDictData, deleteDictData
} from '@/api/dict'
import { clearDictCache } from '@/utils/dict'
import type { FormInstance, FormRules } from 'element-plus'
import type { DictTypeVO, DictTypeForm, DictDataVO, DictDataForm } from '@/types'

defineOptions({ name: 'DictTypeManage' })

// ===== 彩色色板：每个字典类型按 dictId 轮转取色 =====
const typeColors = [
  { main: '#409EFF', bg: '#ecf5ff' },
  { main: '#67C23A', bg: '#f0f9eb' },
  { main: '#E6A23C', bg: '#fdf6ec' },
  { main: '#F56C6C', bg: '#fef0f0' },
  { main: '#9C27B0', bg: '#f3e5f5' },
  { main: '#00BCD4', bg: '#e0f7fa' },
  { main: '#FF9800', bg: '#fff3e0' },
  { main: '#FF6B81', bg: '#ffeef1' }
]
const defaultColor = typeColors[0]
function colorOf(item: DictTypeVO) {
  return typeColors[Math.abs((item.dictId ?? 0)) % typeColors.length]
}

// ===== 左侧：字典类型 =====
const loading = ref(false)
const list = ref<DictTypeVO[]>([])
const total = ref(0)
const query = reactive({
  pageNum: 1,
  pageSize: 10,
  dictName: '',
  dictType: '',
  status: null as number | null
})
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const selectedType = ref<DictTypeVO | null>(null)
const form = reactive<DictTypeForm>({
  dictId: null,
  dictName: '',
  dictType: '',
  status: 0
})
const formRules: FormRules = {
  dictName: [{ required: true, message: '请输入字典名称', trigger: 'blur' }],
  dictType: [{ required: true, message: '请输入字典类型', trigger: 'blur' }]
}
const typeForm = ref<FormInstance | null>(null)
const dialogTitle = computed(() => (isEdit.value ? '编辑字典' : '新增字典'))

// ===== 右侧：字典数据 =====
const dataLoading = ref(false)
const dataList = ref<DictDataVO[]>([])
const dataTotal = ref(0)
const dataQuery = reactive({
  dictType: '',
  pageNum: 1,
  pageSize: 10,
  dictLabel: ''
})
const dataDialogVisible = ref(false)
const dataIsEdit = ref(false)
const dataSaving = ref(false)
const dataForm = reactive<DictDataForm>({
  dictDataId: null,
  dictType: '',
  dictLabel: '',
  dictValue: '',
  sort: 1
})
const dataFormRules: FormRules = {
  dictLabel: [{ required: true, message: '请输入显示值', trigger: 'blur' }],
  dictValue: [{ required: true, message: '请输入键值', trigger: 'blur' }]
}
const dataFormRef = ref<FormInstance | null>(null)
const dataDialogTitle = computed(() => (dataIsEdit.value ? '编辑数据' : '新增数据'))
const currentDictType = computed(() => selectedType.value?.dictType || '')
const currentDictName = computed(() => selectedType.value?.dictName || '')
const currentColor = computed(() => selectedType.value ? colorOf(selectedType.value) : defaultColor)

onMounted(() => {
  fetchList()
  // 默认（未选类型）也加载右侧字典数据：dictType 为空 = 查全部
  fetchDataList()
})
onActivated(() => {
  fetchList()
  fetchDataList()
})

// ===== 左侧：字典类型 =====
async function fetchList() {
  loading.value = true
  try {
    const res = await getDictTypePage(query)
    list.value = res.data.records
    total.value = res.data.total
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  } finally {
    loading.value = false
  }
}

function handleTypeClick(item: DictTypeVO) {
  selectedType.value = item
  dataQuery.dictType = item.dictType
  dataQuery.pageNum = 1
  fetchDataList()
}

function handleSearch() {
  query.pageNum = 1
  fetchList()
}

function handleReset() {
  query.dictName = ''
  query.dictType = ''
  query.status = null
  handleSearch()
}

function handleAdd() {
  isEdit.value = false
  form.status = 0
  dialogVisible.value = true
}

function handleEdit(row: DictTypeVO) {
  isEdit.value = true
  form.dictId = row.dictId
  form.dictName = row.dictName
  form.dictType = row.dictType
  form.status = row.status
  dialogVisible.value = true
}

async function handleSubmit() {
  try {
    await typeForm.value!.validate()
  } catch (e) {
    return
  }
  saving.value = true
  try {
    if (isEdit.value) {
      await updateDictType(form)
    } else {
      await addDictType(form)
    }
    ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
    clearDictCache()
    dialogVisible.value = false
    fetchList()
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  } finally {
    saving.value = false
  }
}

async function handleDelete(row: DictTypeVO) {
  try {
    await ElMessageBox.confirm(`确定删除字典「${row.dictName}」吗？`, '提示', { type: 'warning' })
    await deleteDictType(row.dictId)
    ElMessage.success('删除成功')
    clearDictCache()
    if (selectedType.value && row.dictId === selectedType.value.dictId) {
      selectedType.value = null
      dataQuery.dictType = ''
      dataQuery.pageNum = 1
    }
    fetchList()
    // 删的是当前选中类型 → 右侧回到全部；删别的类型 → 刷新当前列表
    fetchDataList()
  } catch (e) {
    // 用户取消，或删除失败（失败提示已由 axios 拦截器弹出）
  }
}

function resetForm() {
  Object.assign(form, { dictId: null, dictName: '', dictType: '', status: 0 })
  if (typeForm.value) typeForm.value.clearValidate()
}

// ===== 右侧：字典数据 =====
// 右侧字典数据：dictType 为空 = 查全部（进入页面默认就这样）；选中类型后按类型查
async function fetchDataList() {
  dataLoading.value = true
  try {
    const res = await getDictDataPage(dataQuery)
    dataList.value = res.data.records
    dataTotal.value = res.data.total
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  } finally {
    dataLoading.value = false
  }
}

function handleDataSearch() {
  dataQuery.pageNum = 1
  fetchDataList()
}

function handleDataAdd() {
  dataIsEdit.value = false
  dataForm.dictType = currentDictType.value
  dataForm.sort = 1
  dataDialogVisible.value = true
}

function handleDataEdit(row: DictDataVO) {
  dataIsEdit.value = true
  dataForm.dictDataId = row.dictDataId
  dataForm.dictType = row.dictType
  dataForm.dictLabel = row.dictLabel
  dataForm.dictValue = row.dictValue
  dataForm.sort = row.sort
  dataDialogVisible.value = true
}

async function handleDataSubmit() {
  try {
    await dataFormRef.value!.validate()
  } catch (e) {
    return
  }
  dataSaving.value = true
  try {
    if (dataIsEdit.value) {
      await updateDictData(dataForm)
    } else {
      await addDictData(dataForm)
    }
    ElMessage.success(dataIsEdit.value ? '修改成功' : '新增成功')
    clearDictCache()
    dataDialogVisible.value = false
    fetchDataList()
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  } finally {
    dataSaving.value = false
  }
}

async function handleDataDelete(row: DictDataVO) {
  try {
    await ElMessageBox.confirm(`确定删除「${row.dictLabel}」吗？`, '提示', { type: 'warning' })
    await deleteDictData(row.dictDataId as number)
    ElMessage.success('删除成功')
    clearDictCache()
    fetchDataList()
  } catch (e) {
    // 用户取消，或删除失败（失败提示已由 axios 拦截器弹出）
  }
}

function resetDataForm() {
  Object.assign(dataForm, { dictDataId: null, dictType: currentDictType.value, dictLabel: '', dictValue: '', sort: 1 })
  if (dataFormRef.value) dataFormRef.value.clearValidate()
}
</script>

<style scoped>
.page-wrap {
  /* 高度撑满内容区，下面不留白；不设最小宽度，窗口多窄都不出左右拉的横向滚动条 */
  height: calc(100vh - 160px);
  overflow: hidden;
}
.dict-row {
  height: 100%;
}
.el-col {
  height: 100%;
}
.panel {
  height: 100%;
  display: flex;
  flex-direction: column;
}
/* 卡片内边距收紧，不空旷 */
:deep(.panel .el-card__body) {
  padding: 14px;
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
}
.panel-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}
.panel-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}
.type-search {
  display: flex;
  gap: 6px;
  margin-bottom: 10px;
}
/* 类型表格：占满剩余高度 */
.type-table-wrap {
  flex: 1;
  min-height: 0;
}
/* 可点的类型名称（黑色加粗，hover 下划线） */
.type-link {
  cursor: pointer;
  font-weight: 600;
  color: #303133;
}
.type-link:hover {
  text-decoration: underline;
}
/* 右侧：头部固定，搜索/表格/分页纵向排满 */
.data-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  border-left: 4px solid transparent;
  border-radius: 4px;
  margin-bottom: 10px;
}
.head-title {
  font-weight: 600;
  font-size: 14px;
}
.data-body {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
}
.data-search {
  margin-bottom: 10px;
  display: flex;
  gap: 6px;
}
.data-table-wrap {
  flex: 1;
  min-height: 0;
  position: relative;
}
.pagination {
  margin-top: 10px;
  text-align: right;
}
.danger-text {
  color: #f56c6c;
}
.empty-tip {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 14px;
}
</style>
