# 会议室预定系统 (SpringBoot + Vue)

一个基础的会议室预定系统，包含：
- 用户登录 / 注册（JWT 认证）
- 会议室列表展示
- 按时间段预定会议室（含冲突检测）

## 技术栈

**后端**：Spring Boot 3.2 + Spring Security + Spring Data JPA + JWT + H2/MySQL
**前端**：Vue 3 + Vite + Vue Router + Pinia + Axios + Element Plus

## 目录结构

```
meeting-room/
├── backend/      # Spring Boot 后端
└── frontend/     # Vue 3 前端
```

## 快速启动

### 后端
```bash
cd backend
mvn spring-boot:run
```
默认端口：`http://localhost:8080`
默认使用 H2 内存数据库，启动后会自动创建表并插入示例会议室和测试账号：
- 用户名：`admin`  密码：`123456`
- 用户名：`alice`  密码：`123456`

### 前端
```bash
cd frontend
npm install
npm run dev
```
默认端口：`http://localhost:5173`

## 主要 API

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/auth/register | 注册 |
| POST | /api/auth/login    | 登录，返回 JWT |
| GET  | /api/rooms         | 会议室列表 |
| GET  | /api/bookings?roomId=&date= | 某会议室某天的预定 |
| POST | /api/bookings      | 创建预定 |
| GET  | /api/bookings/mine | 我的预定 |
| DELETE | /api/bookings/{id} | 取消预定 |

## 切换为 MySQL

编辑 `backend/src/main/resources/application.yml`，注释 H2 配置，启用 MySQL 配置（文件中已给出示例）。
