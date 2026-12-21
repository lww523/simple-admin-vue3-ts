<template>
  <div class="page-wrap">
    <!-- 搜索区 -->
    <el-card class="search-card">
      <el-form inline>
        <el-form-item label="文件名">
          <!-- Vue3：.native 修饰符已移除，原生事件直接写 @keyup.enter；图标 icon="el-icon-search" 删除 -->
          <el-input v-model="query.fileName" placeholder="请输入文件名" clearable style="width: 200px" @keyup.enter="handleSearch"></el-input>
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
        <!-- 上传按钮：el-upload 选完文件 → http-request 自定义上传 -->
        <!-- $hasPermi：没有 file:upload 权限 → 按钮置灰但可见 -->
        <!-- el-upload :http-request / :show-file-list 原样；图标 icon="el-icon-upload2" 删除 -->

        <!-- 
           http-request是自定义上传
           :show-file-list="true"是显示上传是否成功
        -->
        <el-upload :http-request="handleUpload" :show-file-list="true">
          <el-button :disabled="!$hasPermi(['file:upload'])" type="primary">上传文件</el-button>
        </el-upload>
      </div>
      <el-table :data="list" v-loading="loading" border stripe>
        <!-- 序号列：type=index 自动从1数，跟数据库主键无关 -->
        <el-table-column type="index" label="序号" width="60"></el-table-column>
        <el-table-column prop="fileName" label="文件名" show-overflow-tooltip></el-table-column>
        <el-table-column label="大小" min-width="90">
          <!-- Vue3：slot-scope 改为 #default="{ row }" -->
           <!-- 计算文件大小的方法 fileSize是返回一个数字 没有单位 formatSize来给他加单位-->
          <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
        </el-table-column>
        <el-table-column prop="fileType" label="类型" min-width="80"></el-table-column>
        <el-table-column label="上传时间" min-width="130">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <!-- Vue3：element-plus 没有 type="text"，文字按钮改 link 属性 -->
            <el-button link size="small" @click="handlePreview(row)">预览</el-button>
            <el-button :disabled="!$hasPermi(['file:download'])" link size="small" @click="handleDownload(row)">下载</el-button>
            <el-button :disabled="!$hasPermi(['file:update'])" link size="small" @click="handleRename(row)">重命名</el-button>
            <el-button :disabled="!$hasPermi(['file:delete'])" link size="small" class="danger-text" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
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

    <!-- 重命名弹窗 -->
    <!-- Vue3：:visible.sync 改 v-model -->
    <el-dialog title="重命名" v-model="renameVisible" width="440px" @closed="resetRename">
      <el-form label-width="80px">
        <el-form-item label="新文件名">
          <el-input v-model="renameForm.fileName" placeholder="请输入新文件名"></el-input>
        </el-form-item>
      </el-form>
      <!-- Vue3：具名插槽 slot="footer" 改 #footer -->
      <template #footer>
        <el-button @click="renameVisible = false">取消</el-button>
        <el-button type="primary" :loading="renaming" @click="handleRenameSubmit">保存</el-button>
      </template>
    </el-dialog>
    <!-- 预览弹窗：只支持 doc/docx/pdf/excel（pdf 用浏览器原生阅读器，docx 用 docx-preview，excel 用 SheetJS） -->
    <el-dialog :title="previewForm.fileName || '文件预览'" v-model="previewVisible" width="880px" append-to-body @closed="closePreview">
      <div v-loading="previewLoading" class="preview-body">
        <!-- pdf：浏览器原生 PDF 阅读器内嵌 -->
        <iframe v-if="previewType === 'pdf'" :src="previewForm.url" class="preview-frame"></iframe>
        <!-- docx：docx-preview 渲染（需要文件流，加载完成后渲染进容器） -->
        <div v-else-if="previewType === 'docx'" ref="docxContainer" class="docx-container"></div>
        <!-- xlsx/xls/csv：SheetJS 解析成 HTML 表格 -->
        <div v-else-if="previewType === 'xlsx'" class="xlsx-container" v-html="xlsxHtml"></div>
        <!-- doc 等其他类型：纯前端渲染不了，提示下载 -->
        <el-empty v-else description="该文件类型暂不支持在线预览，请点击下方下载查看" />
      </div>
      <template #footer>
        <el-button @click="previewVisible = false">关闭</el-button>
        <el-button type="primary" @click="handlePreviewDownload">下载</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
// Vue3 组合式写法：<script setup lang="ts"> 没有 this、没有 data/methods/computed 选项
// 数据 → ref()/reactive()，函数 → 顶层函数，生命周期 → onXxx
import { ref, reactive, onActivated, onMounted } from 'vue'
// <script setup lang="ts"> 里没有 this.$message / this.$confirm，直接 import element-plus 的方法用
import { ElMessage, ElMessageBox } from 'element-plus'
import { uploadFile, getFilePage, updateFile, deleteFile, downloadFile } from '@/api/file'
// docx 在线渲染：renderAsync(文件流, 容器, 样式, 选项)
import { renderAsync } from 'docx-preview'
// xlsx/xls/csv 解析：read() 读工作簿，sheet_to_json 取二维数组
import * as XLSX from 'xlsx'
import type { UploadRequestOptions } from 'element-plus'
import type { FileVO, FileForm } from '@/types'

// 组件名必须保留（keep-alive exclude 靠名字匹配；开发工具里也好认）
defineOptions({ name: 'FileManage' })

// ===== 原 data → ref()/reactive() =====
const loading = ref(false)
const list = ref<FileVO[]>([])
const total = ref(0)
const query = reactive({
  pageNum: 1,
  pageSize: 10,
  fileName: ''
})
const renameVisible = ref(false)
const renaming = ref(false)
// 重命名表单：FileForm 类型（fileId 在打开弹窗时填）
const renameForm = reactive<FileForm>({
  fileId: null,
  fileName: ''
})

// ===== 文件预览（只支持 doc/docx/pdf/excel） =====
const previewVisible = ref(false)
const previewLoading = ref(false)
// 当前预览的文件行：弹窗里"下载"按钮要用（fileId + 原名兜底）
const previewRow = ref<FileVO | null>(null)
const previewForm = reactive({ url: '', fileName: '' })
// 按扩展名判定出的预览类型
const previewType = ref<'pdf' | 'docx' | 'xlsx' | 'none'>('none')
// docx 渲染容器（renderAsync 往这个 div 里插 DOM）
const docxContainer = ref<HTMLDivElement | null>(null)
// xlsx 解析出的表格 HTML（v-html 渲染，单元格已转义）
const xlsxHtml = ref('')

// 扩展名分组（fileType 后端存的是扩展名，如 pdf/docx/xlsx）
// 图片：浏览器原生支持，点预览直接新窗口打开（不弹窗）
const IMAGE_EXTS = ['png', 'jpg', 'jpeg', 'gif', 'svg', 'webp', 'bmp', 'ico']
const DOCX_EXTS = ['docx']
// xlsx/xls/csv：SheetJS 社区版能读 .xlsx、部分老 .xls、纯文本 .csv
const XLSX_EXTS = ['xlsx', 'xls', 'csv']
//doc 二进制格式，纯前端渲染不了
const DOC_EXTS = ['doc']
// xlsx 预览最大行数（防止超大数据表卡死页面）
const XLSX_MAX_ROWS = 500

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
    const res = await getFilePage(query)
    list.value = res.data.records
    total.value = res.data.total
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  } finally {
    loading.value = false
  }
}

// 上传：el-upload 选完文件后走这里（option.file 就是选的文件）
// option 类型是 element-plus 的 UploadRequestOptions（http-request 回调参数）
async function handleUpload(option: UploadRequestOptions) {
  try {
    //选中文件 element的upload组件会传一个option对象进来
    //option.file是原始文件对象 是option对象里的一个属性
    await uploadFile(option.file)
    ElMessage.success('上传成功')
    fetchList()
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  }
}

// 预览：弹窗内按类型渲染
// /uploads 静态文件后端已放行、devServer 已代理，iframe 直接拿 url；docx/xlsx 用 fetch 拉流解析
async function handlePreview(row: FileVO) {
  // 扩展名归一化：去掉可能带的前导点，转小写
  const ext = (row.fileType || '').toLowerCase().replace(/^\./, '')
  // 图片：浏览器原生支持，直接新窗口打开（不弹窗、不解析）
  if (IMAGE_EXTS.includes(ext)) {
    window.open(row.url || '', '_blank')
    return
  }
  // 存当前行：弹窗里"下载"按钮要用它的 fileId/原名
  previewRow.value = row
  previewForm.url = row.url || ''
  previewForm.fileName = row.fileName || ''
  //控制弹窗显示隐藏
  previewVisible.value = true
  if (ext === 'pdf') {
    // 浏览器原生 PDF 阅读器内嵌
    previewType.value = 'pdf'
    //如果扩展名在 DOCX 支持列表里，比如 docx，就设置 previewType 为 docx，然后调用 loadDocx 去渲染 Word 文档。
  } else if (DOCX_EXTS.includes(ext)) {
    previewType.value = 'docx'
    // url 文件在服务器上的可访问地址
    await loadDocx(row.url || '')
  } else if (XLSX_EXTS.includes(ext)) {
    previewType.value = 'xlsx'
    // csv 是纯文本：用字符串方式解析；xlsx/xls 用二进制方式
    await loadXlsx(row.url || '', ext === 'csv')
  } else {
    // doc 等其他类型：纯前端渲染不了，提示下载
    previewType.value = 'none'
  }
}

// docx 预览：docx-preview 渲染进容器（需要文件流 ArrayBuffer）
// 从服务器下载 docx 文件，然后把它渲染成 HTML，显示在弹窗里的 docxContainer 容器中。
async function loadDocx(url: string) {
  previewLoading.value = true
  try {
    // 用浏览器原生的 fetch 去请求文件地址。这里的 url 就是 row.url，也就是后端返回的文件访问地址
    const res = await fetch(url)
    if (!res.ok) {
      ElMessage.error('文件加载失败（' + res.status + '）')
      return
    }
    // 把响应体转成 ArrayBuffer 二进制数据
    const data = await res.arrayBuffer()
    if (!docxContainer.value) return
    // renderAsync(文件流, 容器, 样式模板, 选项)；ignoreLastRenderedPageBreak 去掉尾部空页
    // data是前面的二进制数据  模板的对应ref组件
    // docx-preview 渲染到 div 容器 docxContainer
    await renderAsync(data, docxContainer.value, undefined, {
      inWrapper: true,
      ignoreLastRenderedPageBreak: true
    })
  } catch {
    ElMessage.error('docx 渲染失败，请下载查看')
  } finally {
    previewLoading.value = false
  }
}

// xlsx / csv 预览：SheetJS 解析第一个工作表 → 二维数组 → 生成 HTML 表格
// isCsv=true 时文件是纯文本（csv），用字符串方式解析；否则是二进制（xlsx/xls）
async function loadXlsx(url: string, isCsv: boolean) {
  previewLoading.value = true
  try {
    const res = await fetch(url)
    if (!res.ok) {
      ElMessage.error('文件加载失败（' + res.status + '）')
      return
    }
    // csv 是文本：text() 拿到字符串；xlsx/xls 是二进制：arrayBuffer()
    // 看传过来的是 true 还是false
    const data = isCsv ? await res.text() : await res.arrayBuffer()
    // csv 传 type: 'string'，二进制传 type: 'array'
    // XLSX.read=>把原始数据解析成 workbook 对象 data是text 对应string 反之对应array
    // wb是一个对象 有 SheetName属性 Sheets属性
//     {
//   SheetNames: ['Sheet1', 'Sheet2'],   // 所有 sheet 名称
//   Sheets: {
//     Sheet1: { ... },                  // 每个 sheet 的数据
//     Sheet2: { ... }
//   }
// }
    const wb = XLSX.read(data, { type: isCsv ? 'string' : 'array' })
    if (!wb.SheetNames.length) {
      xlsxHtml.value = '<p class="xlsx-empty">文件没有工作表</p>'
      return
    }
    // header: 1 → 每行返回一个数组（二维数组），defval: '' → 空单元格补空串
    // wb.Sheets['Sheet1'] ws就是每一个sheet的内容
    const ws = wb.Sheets[wb.SheetNames[0]]
    const rows = XLSX.utils.sheet_to_json<unknown[]>(ws, { header: 1, defval: '' })
    if (!rows.length) {
      xlsxHtml.value = '<p class="xlsx-empty">表格为空</p>'
      return
    }
    // 超长保护：只预览前 N 行
    const shown = rows.length > XLSX_MAX_ROWS ? rows.slice(0, XLSX_MAX_ROWS) : rows
    xlsxHtml.value =
      (rows.length > XLSX_MAX_ROWS ? '<p class="xlsx-empty">文件共 ' + rows.length + ' 行，仅预览前 ' + XLSX_MAX_ROWS + ' 行</p>' : '') +
      buildTableHtml(shown)
  } catch {
    ElMessage.error('表格解析失败（可能是加密/损坏/编码异常），请下载查看')
  } finally {
    previewLoading.value = false
  }
}

// 二维数组 → 表格 HTML（第一行当表头）
// 单元格内容必须转义：文件内容不可信，防止把 <script> 等当 HTML 执行（XSS）
function buildTableHtml(rows: unknown[][]): string {
  const escape = (v: unknown): string => {
    if (v == null) return ''
    return String(v)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
  }
  const [head, ...body] = rows
  const thead = '<thead><tr>' + head.map(c => '<th>' + escape(c) + '</th>').join('') + '</tr></thead>'
  const tbody =
    '<tbody>' +
    body.map(row => '<tr>' + row.map(c => '<td>' + escape(c) + '</td>').join('') + '</tr>').join('') +
    '</tbody>'
  return '<table class="xlsx-table">' + thead + tbody + '</table>'
}

// 预览弹窗里的下载按钮：复用表格行的下载逻辑
function handlePreviewDownload() {
  if (previewRow.value) {
    handleDownload(previewRow.value)
  }
}

// 关闭预览弹窗：清空状态（iframe 随 v-if 销毁；docx 容器里是 renderAsync 插入的 DOM，手动清）
function closePreview() {
  previewVisible.value = false
  previewType.value = 'none'
  previewForm.url = ''
  previewRow.value = null
  xlsxHtml.value = ''
  if (docxContainer.value) docxContainer.value.innerHTML = ''
}

// 下载：调后端下载接口 → 拿文件流 → 用"上传原名"保存
// 下载文件流并触发浏览器保存
async function handleDownload(row: FileVO) {
  try {
    const res = await downloadFile(row.fileId)
    // 从下载接口的响应头里取 Content-Disposition
    const disposition = res.headers['content-disposition'] || ''
    //按正则规则匹配拿到其中的一段
    const match = disposition.match(/filename\*=UTF-8''([^;]+)/)
    // 如果匹配到了文件名（match 不为 null），就把编码后的文件名解码，作为最终文件名
    //如果没匹配到，就用表格里已有的 row.fileName 兜底。
    const fileName = match ? decodeURIComponent(match[1]) : row.fileName
    // 创建 a 标签触发浏览器"另存为"

    // 把后端返回的二进制流变成一个可下载的文件，并触发浏览器下载
    //把接口返回的二进制数据包装成 Blob 对象 
    //浏览器收到的就是这些字节，再配合前端 后端去文件上传的地方把文件拿下来转成二进制流的形式传回来
    const blob = new Blob([res.data])
    // 生成一个临时的 blob: 开头的 URL  URL 接口上的静态方法URL.createObjectURL（）
    const url = window.URL.createObjectURL(blob)
    //创建一个隐藏的 <a> 标签 在内存里创建一个 <a> 标签元素，但此时它还没有被插入到页面中，用户看不到。
    const a = document.createElement('a')
    // 把临时 URL 赋给链接地址
    a.href = url
    //指定下载保存时的文件名
    a.download = fileName
    // 模拟点击，触发浏览器下载
    a.click()
    // 释放临时 URL，避免内存泄漏
    window.URL.revokeObjectURL(url)
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  }
}

// 打开重命名弹窗
function handleRename(row: FileVO) {
  renameForm.fileId = row.fileId
  renameForm.fileName = row.fileName
  renameVisible.value = true
}

// 提交重命名
function handleRenameSubmit() {
  if (!renameForm.fileName || !renameForm.fileName.trim()) {
    ElMessage.warning('请输入新文件名')
    return
  }
  renaming.value = true
  updateFile(renameForm)
    .then(() => {
      ElMessage.success('重命名成功')
      renameVisible.value = false
      fetchList()
    })
    .catch(() => {
      // 失败提示已由 axios 拦截器弹出
    })
    .finally(() => {
      renaming.value = false
    })
}

// 删除
async function handleDelete(row: FileVO) {
  try {
    await ElMessageBox.confirm(`确定删除文件「${row.fileName}」吗？`, '提示', { type: 'warning' })
    await deleteFile(row.fileId)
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
  query.fileName = ''
  handleSearch()
}

function resetRename() {
  // Vue3：reactive 对象不能整体替换，用 Object.assign 覆盖回初始值
  Object.assign(renameForm, { fileId: null, fileName: '' })
}

// 字节 → 人类可读（B/KB/MB/GB）
function formatSize(size: number): string {
  if (size == null) return '-'
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(1) + ' KB'
  if (size < 1024 * 1024 * 1024) return (size / 1024 / 1024).toFixed(2) + ' MB'
  return (size / 1024 / 1024 / 1024).toFixed(2) + ' GB'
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

/* ===== 预览弹窗样式 ===== */
.preview-body {
  min-height: 200px;
  text-align: center;
}
.preview-frame {
  width: 100%;
  height: 60vh;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background: #fff;
}
/* docx 渲染容器：renderAsync 输出带样式的 DOM，容器给滚动和白色底 */
.docx-container {
  max-height: 60vh;
  overflow: auto;
  text-align: left;
  background: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 4px;
}
.docx-container :deep(.docx-wrapper) {
  padding: 8px !important;
}
/* xlsx 表格容器 */
.xlsx-container {
  max-height: 60vh;
  overflow: auto;
  text-align: left;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}
.xlsx-empty {
  margin: 0;
  padding: 12px;
  color: #909399;
  font-size: 13px;
  text-align: center;
}
.xlsx-table {
  border-collapse: collapse;
  width: 100%;
  font-size: 13px;
}
.xlsx-table th,
.xlsx-table td {
  border: 1px solid #dcdfe6;
  padding: 6px 10px;
  white-space: nowrap;
  max-width: 260px;
  overflow: hidden;
  text-overflow: ellipsis;
  text-align: left;
}
.xlsx-table th {
  background-color: #f5f7fa;
  font-weight: 600;
}
</style>
