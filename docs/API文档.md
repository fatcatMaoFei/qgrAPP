# API 文档（后端 REST）

Base URL：`http://localhost:8080`

## 认证

### 用户注册
- `POST /api/auth/register`
```json
{ "username": "alice", "password": "123456" }
```
响应：
```json
{ "token": "jwt...", "user": { "id": 1, "username": "alice", "role": "USER" } }
```

### 用户登录
- `POST /api/auth/login`

### 管理员登录
- `POST /api/admin/auth/login`
默认管理员（可在 `backend/src/main/resources/application.yml` 修改）：
- 用户名：`admin`
- 密码：`admin123456`

> 除登录/注册外，其它接口需要 `Authorization: Bearer <token>`

## 课程（用户）

- `GET /api/courses`
- `POST /api/courses`
- `PUT /api/courses/{courseId}`
- `DELETE /api/courses/{courseId}`

## 笔记（用户）

- `GET /api/courses/{courseId}/notes`
- `POST /api/courses/{courseId}/notes`
- `GET /api/notes/{noteId}`
- `PUT /api/notes/{noteId}`
- `DELETE /api/notes/{noteId}`

## 附件（用户）

- `POST /api/notes/{noteId}/media`（multipart 文件上传）
  - 表单字段：`file`
  - 返回：`MediaDto`
- `DELETE /api/media/{mediaId}`

## 检索（用户）

- `GET /api/search?q=关键词`
- `GET /api/courses/{courseId}/search?q=关键词`

## 管理后台（管理员）

- `GET /api/admin/users`
- `GET /api/admin/courses`
- `GET /api/admin/notes`
- `GET /api/admin/media`
- `DELETE /api/admin/users/{userId}`
- `DELETE /api/admin/courses/{courseId}`
- `DELETE /api/admin/notes/{noteId}`
- `DELETE /api/admin/media/{mediaId}`

## 静态附件访问

上传后的附件会以 `url` 字段返回（如 `/uploads/xxx.png`），可用以下方式访问：
- 例如：`http://localhost:8080/uploads/xxx.png`

