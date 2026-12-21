// 让 TypeScript 认识 .vue 文件
// 没有这段声明，import xxx from './xxx.vue' 会报"找不到模块"
// 声明成 DefineComponent 后，.vue 可以当普通组件导入使用
declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<{}, {}, any>
  export default component
}
