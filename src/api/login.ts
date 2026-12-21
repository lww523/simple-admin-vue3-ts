import request from './request'
import type { Result, LoginForm, LoginVO, CaptchaVO } from '@/types'

// 获取验证码：GET /captcha/get，返回 uuid（验证码本身打印在后端运行窗口）
export function getCaptcha(): Promise<Result<CaptchaVO>> {
  return request.get<CaptchaVO>('/captcha/get')
}

// 登录：POST /login，参数 { userName, password, uuid, code }
export function login(data: LoginForm): Promise<Result<LoginVO>> {
  return request.post<LoginVO>('/login', data)
}

// 退出登录：POST /logout（token 由 axios 拦截器自动带上请求头）
export function logout(): Promise<Result<null>> {
  return request.post<null>('/logout')
}
