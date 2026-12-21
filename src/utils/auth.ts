/**
 * token / 用户信息 的本地存取
 * 放 localStorage，刷新页面不丢登录态
 */
import type { StoredUser } from '@/types'

const TOKEN_KEY = 'admin_token'
const USER_KEY = 'admin_user'

// 读取 token：没有就返回 null（路由守卫用 !token 判断是否登录）
export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token: string): void {
  localStorage.setItem(TOKEN_KEY, token)
}

// 读取本地用户信息：存的是 JSON 字符串，解析失败/不存在返回 null
export function getStoredUser(): StoredUser | null {
  const str = localStorage.getItem(USER_KEY)
  if (!str) return null
  try {
    return JSON.parse(str) as StoredUser
  } catch (e) {
    return null
  }
}

export function setStoredUser(user: StoredUser): void {
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

export function clearAuth(): void {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}
