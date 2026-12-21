<template>
  <div class="page-wrap">
    <!-- 搜索区 -->
    <el-card class="search-card">
      <el-form inline>
        <el-form-item label="任务描述">
          <!-- Vue3：.native 修饰符已移除，原生事件直接写 @keyup.enter；图标 icon="el-icon-search" 删除 -->
          <el-input v-model="query.jobDesc" placeholder="请输入任务描述" clearable style="width: 220px"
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
      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column type="index" label="序号" width="60"></el-table-column>
        <el-table-column prop="jobDesc" label="任务描述" show-overflow-tooltip></el-table-column>
        <el-table-column prop="jobGroup" label="执行器ID" min-width="80"></el-table-column>
        <el-table-column prop="executorHandler" label="JobHandler" min-width="120" show-overflow-tooltip></el-table-column>
        <el-table-column prop="scheduleType" label="调度类型" min-width="90"></el-table-column>
        <el-table-column prop="scheduleConf" label="调度配置" min-width="110" show-overflow-tooltip></el-table-column>
        <el-table-column label="状态" min-width="80">
          <!-- Vue3：slot-scope 改为 #default="{ row }" -->
          <template #default="{ row }">
            <el-tag :type="row.triggerStatus === 1 ? 'success' : 'info'" size="small">
              {{ row.triggerStatus === 1 ? '运行中' : '已停止' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="上次调度" min-width="120">
          <template #default="{ row }">{{ formatTime(row.triggerLastTime) }}</template>
        </el-table-column>
        <el-table-column label="下次调度" min-width="120">
          <template #default="{ row }">{{ formatTime(row.triggerNextTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <!-- 运行中 → 显示"停止"；停止中 → 显示"启动"（v-if 分开写，互不依赖） -->
            <!-- Vue3：element-plus 没有 type="text"，文字按钮改 link 属性 -->
             <!-- 如果这行数据里的triggerStatus是1 按钮才显示能点 -->
            <el-button link size="small" :disabled="!$hasPermi(['job:stop'])" v-if="row.triggerStatus === 1" @click="handleStop(row)">停止</el-button>
            <el-button link size="small" :disabled="!$hasPermi(['job:start'])" v-if="row.triggerStatus !== 1" @click="handleStart(row)">启动</el-button>
            <el-button link size="small" :disabled="!$hasPermi(['job:trigger'])" @click="handleTrigger(row)">执行一次</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <!-- Vue3：.sync 修饰符废除，改 v-model:current-page / v-model:page-size -->
      <el-pagination class="pagination" background layout="total, prev, pager, next, sizes" :total="total"
        v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :page-sizes="[10, 20, 50]"
        @current-change="fetchList" @size-change="handleSearch"></el-pagination>
    </el-card>
  </div>
</template>

<script setup lang="ts">
// Vue3 组合式写法：<script setup lang="ts"> 没有 this、没有 data/methods/computed 选项
// 数据 → ref()/reactive()，函数 → 顶层函数，生命周期 → onXxx
// ========== 待你绑定：把 mock 换成 API 调用 ==========

import { ref, reactive, onActivated, onMounted } from 'vue'
// <script setup lang="ts"> 里没有 this.$message / this.$confirm，直接 import element-plus 的方法用
import { ElMessage, ElMessageBox } from 'element-plus'
import { getJobPage, startJob, stopJob, triggerJob } from '@/api/job'
import type { JobVO } from '@/types'

// 组件名必须与源文件完全一致（layout 的 keep-alive :exclude="['JobManage']" 靠名字匹配，改名会导致任务页被缓存、数据不刷新）
defineOptions({ name: 'JobManage' })

// ===== 原 data → ref()/reactive() =====
const loading = ref(false)
const list = ref<JobVO[]>([])
const total = ref(0)
const query = reactive({
  pageNum: 1,
  pageSize: 10,
  jobDesc: ''
})

// 首次进入也拉数据：onMounted 兜底（job 页被 exclude 不缓存，onActivated 永不触发，必须靠 onMounted）
onMounted(() => {
  fetchList()
})
// 原 activated → onActivated：keep-alive 缓存页每次切回来都会执行（行为不变）
onActivated(() => {
  fetchList()
})

// ===== 原 methods → 顶层函数 =====
// 对照 config/index.vue 的 fetchList 写法：
//   const res = await getJobPage(query)
//   list.value = res.data.records
//   total.value = res.data.total
async function fetchList() {
  try {
    const res = await getJobPage(query)
    list.value = res.data.records
    total.value = res.data.total
  } catch (error) {

  }
}

// 启动任务
// row 是表格当前行 JobVO（xxl-job 任务）
async function handleStart(row: JobVO) {
  try {
    // $confirm 必须 await：确定才继续，取消直接跳 catch
    await ElMessageBox.confirm(`确定启动任务「${row.jobDesc}」吗？`, '提示', { type: 'warning' })
    // as number：列表行一定带 id（JobVO 里它是可选的，因为可能某些场景没有）
    const res = await startJob(row.id as number)
    ElMessage.success(res.msg || '启动成功')
    fetchList()
  } catch (error) {
    // 用户取消，或启动失败（失败提示已由拦截器弹出）
  }
}

async function handleStop(row: JobVO) {
  try {
    await ElMessageBox.confirm(`确定停止任务「${row.jobDesc}」吗？`, '提示', { type: 'warning' })
    const res = await stopJob(row.id as number)
    ElMessage.success(res.msg || '停止成功')
    fetchList()
  } catch (error) {
    // 用户取消，或停止失败（失败提示已由拦截器弹出）
  }
}

async function handleTrigger(row: JobVO) {
  try {
    const res = await triggerJob(row.id as number)
    ElMessage.success(res.msg || '执行成功')
    fetchList()
  } catch (error) {
    // 执行失败（失败提示已由拦截器弹出）
  }
}

function handleSearch() {
  query.pageNum = 1
  fetchList()
}

function handleReset() {
  query.jobDesc = ''
  handleSearch()
}

// 毫秒时间戳 → "2026-10-16 09:30:00"；0 或空显示 "-"
function formatTime(ts: number | null | undefined): string {
  if (!ts) return '-'
  const d = new Date(ts)
  const pad = (n: number) => (n < 10 ? '0' + n : n)
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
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

.pagination {
  margin-top: 14px;
  text-align: right;
}
</style>
