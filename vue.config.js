const { defineConfig } = require('@vue/cli-service')

module.exports = defineConfig({
  transpileDependencies: true,
  lintOnSave: false,
  // 禁用 webpack 持久化缓存（避免热更新/编译读到旧产物）
  chainWebpack: config => {
    config.cache(false)
    // 入口文件从 main.js 切到 main.ts（vue-cli 默认找 src/main.js，要显式指过来）
    config.entry('app').clear()
    config.entry('app').add('./src/main.ts')
  },
  // 这个是前端的启动地址端口 不能和后端的端口撞了
  devServer: {
    port: 8081,
    // 全屏错误遮罩配置：只提示"编译错误"；关闭"运行时错误"遮罩
    // 原因：ResizeObserver 这类浏览器原生警告（折叠/表格/窗口变化触发）会全屏爆红，实为无害
    client: {
      overlay: {
        errors: true,
        warnings: false,
        runtimeErrors: false
      }
    },
    proxy: {
      // 前端所有请求带 /api 前缀，代理到后端 8080 并去掉前缀
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        pathRewrite: { '^/api': '' }
      },
      // 文件预览/下载：/uploads/xxx 代理到后端 8080（保留 /uploads 前缀）
      '/uploads': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})