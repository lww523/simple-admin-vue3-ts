// ===== 登录模块类型（login 页面 + utils/auth + stores/user 共用） =====

// 登录表单（提交给后端 /login）
// 登录表单
export interface LoginForm {
  userName: string
  password: string
  uuid: string
  code: string
}

// 获取验证码接口返回：uuid + code（6 位明文，登录页直接显示）
export interface CaptchaVO {
  uuid: string
  code: string
}

// 登录接口返回（后端 LoginVO）
export interface LoginVO {
  token: string
  userId: number
  userName: string
  roleIds: number[]
}

// localStorage 里存的用户信息（utils/auth 的 admin_user）
export interface StoredUser {
  userId: number
  userName: string
  roleIds?: number[]
}
