/**
 * axios 统一封装（JS → TS 版）
 * - 请求前自动带 token（放 header 的 "Token" 字段，跟后端 JwtInterceptor 对应）
 * - 响应统一处理：code 200 放行，401 清登录态跳登录，其他错误弹提示
 * - TS 核心改动：把 axios 实例包一层泛型方法，调用方就知道 Result<T> 里 data 装的是什么
 */
import axios, { type AxiosInstance, type AxiosRequestConfig, type AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, clearAuth } from '@/utils/auth'
import type { Result } from '@/types'

// 每次请求都拼上 /api 前缀（vue.config.js 代理到后端 8080）
// AxiosInstance，它是 axios.create() 返回的实例类型
const service: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 10000,
  // 所有请求都不读浏览器缓存
  // 原因：/user/menus 这类 GET 接口后端没返回 Cache-Control，浏览器可能缓存旧菜单数据
  // 旧数据（按钮挂满、path 空）可能导致路由守卫跳转异常 → 登录后被踢/死循环
  headers: { 'Cache-Control': 'no-cache' }
})

// 所有接口自动带请求拦截：带上 token    config 是这次请求的全部配置对象
// 为了给service注册拦截器 
service.interceptors.request.use(config => {
  const token = getToken()
  if (token != null) {
    // headers 的类型是 AxiosHeaders，先断言成普通对象再写属性
    //告诉 TS "把 headers 当成一个普通的字符串键值对对象"，这样就能用 ['Token'] 来赋值了
    //                  是 TypeScript 里的一个工具类型，表示"一个对象，它的 key 是字符串
    ;(config.headers as Record<string, string>)['Token'] = token
  }
  // 把加好属性的 config 返回
  return config
})

// 所有接口自动带响应拦截：统一解包 Result
service.interceptors.response.use(
  // 请求到达后端 拿到了响应
  res => {
    // blob 下载：文件流没有 code，不走 JSON 解包，直接放行原始响应（前端拿 blob + 文件名）
    if (res.config.responseType === 'blob') {
      return res
    }
    const data = res.data
    if (data.code === 200) {
      return data
    }
    if (data.code === 401) {
      // 登录失效：清掉本地登录态，跳回登录页
      clearAuth()
      // 后端传的 msg 用 element-plus 播报
      ElMessage.error(data.msg || '登录已失效，请重新登录')
      // 强制跳转登录页 整个页面重新加载 没有脏数据
      window.location.href = '/login'
      return Promise.reject(new Error(data.msg || '登录已失效'))
    }
    // 如果是错误代码  ElMessage.error(data.msg || '操作失败')是页面报错提示
    ElMessage.error(data.msg || '操作失败')
    // 这个是给调用方返回reject让他走catch  new Error(data.msg || '操作失败')是为了让控制
    return Promise.reject(new Error(data.msg || '操作失败'))
  },
  // 没拿到正常响应
  err => {
    ElMessage.error(err.message || '网络错误')
    return Promise.reject(err)
  }
)

/**
 * 泛型封装：JS → TS 的核心改动
 * axios 的 get/post 返回 Promise<AxiosResponse>（整个 HTTP 响应）
 * 但我们的拦截器已经把响应解包成 Result<T> 了（成功时直接 return data）
 * 所以这里声明返回值是 Promise<Result<T>>，调用方就知道 res.data 里装的是什么类型
 */
const request = {
  // 用法：request.get<UserVO[]>('/user/list') → res.data 的类型就是 UserVO[]
  // GET：没有 data，查询参数放在 config.params 里
  //config?: AxiosRequestConfig  AxiosRequestConfig 就是 Axios 的请求配置对象，里面可以放各种请求相关的设置
  //因为大部分时候你只需要传 url 其他配置用默认值就行 所以写成 config? 不传也不报错
  get<T>(url: string, config?: AxiosRequestConfig): Promise<Result<T>> {
    // as unknown as：跳过"两个类型长得不一样"的断言检查（拦截器解包后运行时确实就是 Result<T>）
     //service.get(url, config) 原本返回的类型是 Promise<AxiosResponse<any>>
    //as unknown → 先断言成 unknown（万能中间类型）as Promise<Result<T>> → 再断言成 Promise<Result<T>>
    //any是任意类型 只要是基础类西 和我们在types里写的就行
    return service.get(url, config) as unknown as Promise<Result<T>>
  },
  // POST：有 data，放在请求体里
  post<T>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<Result<T>> {
    //这个service是axios 原始实例
    //service.get(url, config) 原本返回的类型是 Promise<AxiosResponse<any>>
    //as unknown → 先断言成 unknown（万能中间类型）as Promise<Result<T>> → 再断言成 Promise<Result<T>>
    return service.post(url, data, config) as unknown as Promise<Result<T>>
  },
  put<T>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<Result<T>> {
    
    return service.put(url, data, config) as unknown as Promise<Result<T>>
  },
  delete<T>(url: string, config?: AxiosRequestConfig): Promise<Result<T>> {
    return service.delete(url, config) as unknown as Promise<Result<T>>
  }
}
// put post可以有body放参数 所以会多data data?:表示可以有也可以没有

/**
 * blob 下载专用：返回原始响应（拦截器对 blob 直接放行，没有解包成 Result）
 * 页面要拿 res.data（Blob）+ 响应头里的文件名
 */
export function download(url: string, config?: AxiosRequestConfig): Promise<AxiosResponse> {
  return service.get(url, { ...config, responseType: 'blob' })
}

export default request
