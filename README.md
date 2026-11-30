# KZK 本地开发框架（修正版）

本次修正版重点修复上一版暴露的前后端认证链路问题，并补充逐文件中文注释。

## 项目组成
- `kzk-web`：Vue 3 + TypeScript + Element Plus + Pinia/Vue Router/Axios/Vue I18n。
- `kzk-server`：Spring Boot + Spring Security + MyBatis-Plus。
- `sql`：MySQL 建表和初始化数据。
- 本版本不包含真实公司 SSO；公司 SSO 登录页、Callback、Token 交换和公司用户服务接口等，等回公司核对官方文档后再接。

## 数据库
当前 SQL 使用 `utf8mb4_unicode_ci`，避免 MySQL 8 专用的 `utf8mb4_0900_ai_ci`，适用于 MySQL 5.7/8.0。若本机是 MySQL 5.6 或更早版本，需要先确认字段/索引/默认值兼容性。
1. 创建/选择数据库并执行 `sql/01_schema.sql`。
2. 执行 `sql/02_init_data.sql`。

## 后端启动
在 `kzk-server` 目录执行：
```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
```
也可使用：
```powershell
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```
确认控制台显示 active profile 为 `dev`，监听端口 `8080`。
数据库连接可通过环境变量 `DB_URL`、`DB_USER`、`DB_PASSWORD` 配置。

## 前端启动
在 `kzk-web` 目录执行：
```powershell
npm install
npm run dev
```
打开 Vite 输出地址（默认 `http://localhost:5173`）。

## 本地演示登录闭环
1. 打开前端 `/dev-login`。
2. 点击“本地开发进入（演示管理员）”。
3. 前端 `POST /api/dev/login`。
4. Vite 将 `/api` 代理到 `http://localhost:8080`。
5. 后端 `DevLoginController` 返回统一结构 `{code:0,message:"success",data:{token,externalUserId}}`。
6. Axios 响应拦截器返回完整 ApiResult，页面读取 `result.data.token`。
7. 前端在 dev 环境保存演示 Token。
8. 后续 API 请求由 Axios 加 `Authorization: Bearer kzk-local-dev-token`。
9. `DevTokenFilter` 验证演示 Token 并写入 Spring Security `SecurityContext`。
10. 未认证 API 返回 JSON 401；无权限返回 JSON 403，不重定向到 HTML 登录页。

## 安全边界
- 演示 Token 是固定字符串，只能本地开发使用，不能部署到生产。
- `DevLoginController`、`DevTokenFilter`、`SecurityConfig` 均受 `dev` Profile 限制。
- 真实公司 SSO 接入后，替换本地演示认证适配器；RBAC 数据模型和业务管理页面不应随 SSO 改写。
- 前端隐藏按钮不是安全措施，后端接口必须执行权限验证。
- 当前 `DevTokenFilter` 只完成“演示身份认证”，不能代替真实 RBAC 的接口权限实现。
- 目前交付是可继续开发的工程基础，不应视为已通过生产安全审计。

## 依赖说明
- `vue-router` 5.5.1 对 Vite peer dependency 有版本要求；本包将 Vite 固定到 7.3.0，避免上一版 Vite 7.2.2 的 ERESOLVE 冲突。
- 若当前 npm registry 没有对应版本或公司镜像未同步，请不要使用 `--force`，先核对 registry 和锁文件。
