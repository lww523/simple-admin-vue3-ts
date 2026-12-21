/**
 * pinia 实例（单例）
 * 路由守卫等"组件外"调用 useXxxStore() 时，需要一个已激活的 pinia 实例，
 * 这里显式 setActivePinia（Vue3 下保留也无害）。单独放一个文件，保证 main.ts 和 router 用的是同一个实例。
 */
import { createPinia, setActivePinia } from 'pinia'

const pinia = createPinia()
setActivePinia(pinia)

export default pinia
