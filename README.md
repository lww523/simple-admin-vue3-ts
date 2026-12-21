# Simple Admin Vue 3

基于 Vue 3 和 TypeScript 的后台管理前端，提供系统管理页面、动态菜单路由和按钮权限控制。使用 Element Plus 构建界面，通过 Pinia 管理登录状态、菜单和页签。

## 功能

- 登录、个人资料与登录状态管理
- 用户、角色、菜单、部门、岗位管理
- 字典、配置、定时任务和文件管理页面
- 根据后端菜单动态注册路由，支持侧边栏与页签缓存
- 根据权限标识控制按钮显示
- 文件预览与表格相关功能

## 技术栈

Vue 3、TypeScript、Vue Router 4、Pinia、Element Plus、Axios、Vue CLI。

## 启动

需要 Node.js 和 npm。在项目根目录执行

```bash
npm ci
npm run serve
```

开发服务器默认使用 8081 端口。按终端输出的地址访问。

项目依赖配套后端接口。开发环境通过 vue.config.js 将 /api 代理到 http://localhost:8080 并去掉 /api 前缀，/uploads 代理时保留路径。请根据后端地址调整代理配置。没有后端时登录和业务数据接口无法正常使用。

## 构建

```bash
npm run build
```

构建产物输出到 dist/。

## 目录

```text
src/
  api/          接口请求
  layout/       布局、菜单和页签
  router/       静态与动态路由
  stores/       Pinia 状态
  types/        TypeScript 类型
  utils/        工具函数
  views/        页面
public/         静态入口资源
```