# 课程笔记 App（Android 原生 + Java 后端 + Vue 管理后台）

本仓库实现《课程笔记 App》完整可演示版本：
- **Android 客户端（原生 Java）**：用户注册/登录、课程管理、笔记管理、检索、附件上传（图片/PDF/视频可扩展）
- **后端（Java Spring Boot）**：REST API、JWT 登录鉴权、MySQL 数据库、文件本地存储
- **管理员后台（Vue）**：管理员登录、用户/课程/笔记/附件管理

## 目录结构

- `android-app/`：Android Studio 工程（Java）
- `backend/`：Spring Boot 后端（Gradle）
- `admin-web/`：Vue 管理后台（Vite）
- `docs/`：数据库设计、接口文档、主要代码说明、答辩演示指南
- `课程笔记app需求分析.docx`：原始需求文档

## 环境要求

- JDK 17（后端）
- Node.js 18+（管理后台）
- Android Studio（Android 客户端）
- MySQL 8.x（推荐用 Docker 启动）

## 快速开始（推荐：Docker 启动 MySQL）

1) 启动 MySQL：
```bash
docker compose up -d mysql
```
可选：打开 Adminer 数据库管理页面（Web）：
- `http://localhost:18080`（System 选 `MySQL`，Server 填 `mysql` 或 `127.0.0.1`）

2) 启动后端：
```bash
cd backend
./gradlew bootRun
```

3) 启动管理后台：
```bash
cd admin-web
npm i
npm run dev
```

4) 运行 Android：
- 用 Android Studio 打开 `android-app/`
- 修改 `android-app/app/src/main/java/.../AppConfig.java` 中 `BASE_URL`
  - 模拟器访问本机后端：`http://10.0.2.2:8080/`
  - 真机访问本机后端：改成你电脑局域网 IP（如 `http://192.168.1.20:8080/`）

## 文档

- `docs/数据库设计.md`
- `docs/API文档.md`
- `docs/主要功能代码说明.md`
- `docs/答辩演示指南.md`
