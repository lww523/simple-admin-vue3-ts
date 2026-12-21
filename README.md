# Simple Admin

基于 Vue 3、TypeScript 和 Spring Boot 的后台管理项目。前端提供管理页面、动态菜单和页签，后端提供用户、角色、菜单等接口，并集成 MyBatis-Plus、Redis 和 XXL-JOB 执行器。

## 功能

- 登录认证和个人资料管理，使用 JWT 传递登录凭证
- 用户、角色、菜单、部门和岗位管理
- 字典、系统配置、定时任务和文件管理
- 根据用户菜单动态注册前端路由，按权限标识显示操作按钮
- 后端校验接口权限，前端布局支持菜单和页签缓存
- 文件上传、下载与预览，任务通过 XXL-JOB 调度

## 技术栈

前端使用 Vue 3、TypeScript、Vue Router、Pinia、Element Plus、Axios 和 Vue CLI。

后端使用 Java 8、Spring Boot 2.7、MyBatis-Plus、动态数据源、MySQL 8、Redis、JWT 和 XXL-JOB 2.3.0。

## 目录

```text
src/                     前端源码
  api/                   接口封装
  layout/                布局、菜单和页签
  router/                路由与导航守卫
  stores/                Pinia 状态
  types/                 类型定义
  views/                 管理页面
public/                  前端静态资源
backend/
  pom.xml                Maven 配置
  src/main/java/         后端源码
  src/main/resources/    后端配置
sql/
  kuang_jia.sql          业务数据库初始化
  xxl_job.sql            XXL-JOB 初始化脚本
  third-party/           第三方许可证与声明
```

## 本地启动

准备 Node.js、npm、JDK 8、Maven、MySQL 8 和 Redis。定时任务需要单独启动 XXL-JOB 2.3.0 调度中心，可从 [XXL-JOB 官方仓库](https://github.com/xuxueli/xxl-job/tree/2.3.0) 获取。

### 1. 初始化数据库

在 MySQL 中创建 `kuang_jia`，选中该库后执行 `sql/kuang_jia.sql`。执行 `sql/xxl_job.sql` 初始化调度库。脚本包含建表语句，业务脚本会删除同名表，请使用空库。

业务脚本提供本地演示账号 `admin`，密码为 `Admin123!`。部署前请更改密码并限制数据库访问。

### 2. 启动后端

在 PowerShell 设置环境变量。将数据库账号和密码替换为本机配置。JWT 密钥使用随机生成的 Base64 值。

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "你的数据库密码"
$env:XXL_DB_USERNAME = "root"
$env:XXL_DB_PASSWORD = "你的数据库密码"
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:JWT_SECRET_BASE64 = [Convert]::ToBase64String($bytes)
cd backend
mvn spring-boot:run
```

默认后端端口为 8080。数据库连接、Redis、上传目录和调度中心地址可通过 `backend/src/main/resources/application.yml` 中的环境变量调整。调度中心默认地址为 `http://127.0.0.1:8088/xxl-job-admin`，请与实际部署地址保持一致。使用调度中心时需注册执行器并配置任务。

### 3. 启动前端

在项目根目录运行

```bash
npm ci
npm run serve
```

开发服务器默认使用 8081 端口。`vue.config.js` 将 `/api` 和 `/uploads` 代理到后端 8080 端口。生产部署时需配置对应的反向代理。

```bash
npm run build
```

前端构建产物位于 `dist/`。后端可在 `backend` 目录使用 `mvn package` 打包。

## 第三方组件

XXL-JOB 及其初始化脚本来自 [XXL-JOB 2.3.0](https://github.com/xuxueli/xxl-job/tree/2.3.0)，遵循 GPL-3.0。许可证和声明保存在 `sql/third-party/`。其他依赖遵循各自许可证。