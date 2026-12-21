/**
 * 类型总入口（JS → TS 新增的文件）
 * 只放全项目公用的类型；各业务模块的类型按页面拆到独立文件里
 * 业务类型文件：login / menu / user / role / post / dept / dict / config / file / job
 */

// 顶部统一 import（declare module 增强内部不允许写 import）
import type { ElMessage, ElMessageBox } from 'element-plus'

// ===== 公共：后端统一响应 Result =====
// 后端所有接口都返回 { code, msg, data }：code=200 成功；401 未登录；其他失败
// T 是泛型：data 字段的具体类型由调用方决定，如 Result<UserVO[]>
// 不指定就是默认any
export interface Result<T = any> {
  code: number
  msg: string
  data: T
}

// ===== 公共：分页 =====
// 分页查询参数 发请求时带的参数
export interface PageQuery {
  pageNum: number
  pageSize: number
}

// 分页响应：对应后端 MyBatis-Plus 的 Page 对象
// 后端返回的分页格式
export interface PageResult<T> {
  //records数组里的元素类型和PageResult<T>里的T一样
  records: T[]
  total: number
  size?: number
  current?: number
  pages?: number
}

// ===== Vue 全局属性类型扩展 =====
// main.ts 挂了 $hasPermi / $message / $confirm 到全局
// 不扩展类型的话，模板/代码里用 this.$hasPermi 会报"类型上不存在"
declare module 'vue' {
  interface ComponentCustomProperties {
    // 按钮权限判断：$hasPermi(['file:delete']) → true/false
    $hasPermi: (perms: string[]) => boolean
    // 消息提示（选项式写法 this.$message 可用）
    $message: typeof ElMessage
    // 确认框（this.$confirm(...)）
    $confirm: typeof ElMessageBox.confirm
  }
}

// ===== 按页面模块汇总导出 =====
// 页面里写 `import type { ConfigVO } from '@/types'` 依然有效
// 想精确一点也可以直接写 `from '@/types/config'`
export * from './login'
export * from './menu'
export * from './user'
export * from './role'
export * from './post'
export * from './dept'
export * from './dict'
export * from './config'
export * from './file'
export * from './job'
