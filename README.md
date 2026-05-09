# 学生管理系统 (Student Management System)

本项目是一个功能完整的学生管理系统，采用现代化的前后端分离架构，支持一键 Docker 化部署。

## 📖 项目文档

详细的项目开发文档已导出至 `docs/` 目录：

- [实施计划 (Implementation Plan)](./docs/implementation_plan.md) - 技术架构与开发方案
- [任务清单 (Task List)](./docs/task.md) - 开发进度跟踪
- [完工演示 (Walkthrough)](./docs/walkthrough.md) - 功能展示与测试结果

## 🛠 技术栈

- **Frontend**: Vue 3 + Vite + Element Plus (支持全中文国际化)
- **Backend**: Spring Boot 3.2 + Spring Data JPA
- **Database**: MySQL 8.0

## 🚀 快速启动 (Docker)

### 前置要求
- Docker Desktop 已安装并运行

### 启动步骤
1. 确保 Docker Desktop 已运行
2. 在项目根目录执行：
   ```bash
   docker compose up --build
   ```
3. 等待所有容器启动完成（首次启动约需 3-5 分钟）

## 🔗 服务地址 (Services)

- **前端**: [http://localhost:3000](http://localhost:3000)
- **后端 API**: [http://localhost:8080/api](http://localhost:8080/api)
- **数据库**: localhost:3306

## 🧪 测试账号

- **用户名**: `admin`
- **密码**: `123456`

## 📸 功能介绍

### 核心功能

1. **用户认证**
   - 管理员登录（默认账号 admin/123456）
   - 密码 BCrypt 加密存储
   - 登录态持久化（刷新页面不退出）
   - 路由守卫保护

2. **学生管理**
   - 学生列表展示（分页显示，全中文界面）
   - 班级筛选功能
   - 按学号或姓名搜索（模糊匹配）
   - 新增学生（学号、姓名、班级必填）
   - 编辑学生（可修改姓名和班级，学号不可修改）
   - 删除学生（带二次确认）
   - 学号唯一性验证

3. **班级管理**
   - 班级列表展示（班级名称、学生人数）
   - 新增班级（班级名称必填且唯一）
   - 编辑班级（修改班级名称）
   - 删除班级（有学生时禁止删除，提示转移学生）
   - 班级名称唯一性验证

### 业务规则

- ✅ 只有登录管理员可访问系统功能
- ✅ 班级名称唯一
- ✅ 学号唯一
- ✅ 学生必须属于某个班级
- ✅ 班级下有学生时禁止删除
- ✅ 学号创建后不可修改
- ✅ 退出登录后清除登录态

## 🛠 技术亮点

### 后端
- ✅ **MVC 分层架构**: Entity、Repository、Service、Controller 清晰分层
- ✅ **BCrypt 密码加密**: 使用 Spring Security BCrypt 加密存储密码
- ✅ **数据验证**: Hibernate Validator 进行参数校验
- ✅ **全局异常处理**: 统一异常处理和错误消息返回
- ✅ **业务逻辑验证**: 唯一性、存在性、关联性校验
- ✅ **日志记录**: 使用 SLF4J + Logback 记录操作日志
- ✅ **数据初始化**: 自动创建默认管理员和演示数据（5个班级，40名学生）

### 前端
- ✅ **全中文支持**: Element Plus 国际化配置，分页器等组件完美汉化
- ✅ **现代 UI 框架**: Element Plus 组件库 + 渐变视觉设计
- ✅ **路由守卫**: Vue Router 实现登录态检查
- ✅ **状态管理**: Pinia 管理全局状态
- ✅ **请求拦截**: Axios 拦截器统一处理请求和错误
- ✅ **表单验证**: Element Plus 表单验证
- ✅ **响应式设计**: 完美适配 PC 端（表格展示）和移动端（卡片展示）
- ✅ **用户体验**: 弹窗居中、按钮 Hover 特效、Toast 及时反馈

### 基础设施
- ✅ **100% Docker 容器化**: 前端、后端、数据库全部容器化
- ✅ **一键启动**: `docker compose up` 即可运行
- ✅ **数据持久化**: MySQL 数据通过 Volume 持久化
- ✅ **健康检查**: 数据库健康检查确保启动顺序
- ✅ **服务依赖**: 容器间通过内部网络通信

## 📦 项目结构

```
student-mgnt/
├── docs/                       # 项目开发文档
├── docker-compose.yml          # Docker 编排文件
├── README.md                   # 项目说明文档
├── .gitignore                  # Git 忽略配置
├── .dockerignore               # Docker 忽略配置
├── backend/                    # Spring Boot 后端
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/student/management/
│           │       ├── StudentManagementApplication.java
│           │       ├── config/         # 配置类 (CORS, Security, DataInit)
│           │       ├── entity/         # 实体类 (Admin, Class, Student)
│           │       ├── repository/     # JPA Repository
│           │       ├── service/        # 业务逻辑层
│           │       ├── controller/     # REST API 控制器
│           │       ├── dto/            # 数据传输对象
│           │       └── exception/      # 异常处理
│           └── resources/
│               └── application.yml     # 应用配置
└── frontend/                   # Vue 3 前端
    ├── Dockerfile
    ├── nginx.conf              # Nginx 配置
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── main.js             # 应用入口
        ├── App.vue             # 根组件 (含国际化配置)
        ├── router/             # 路由配置
        ├── store/              # Pinia 状态管理
        ├── api/                # API 请求封装
        ├── utils/              # 工具函数 (Axios)
        ├── views/              # 页面组件 (Login, Students, Classes)
        └── components/         # 通用组件 (Layout)
```

## 🐛 常见问题

### Q: 容器启动失败？
A: 确保 Docker Desktop 正常运行，并检查端口 3000、8080、3306 是否被占用。执行 `docker compose logs` 查看详细错误。

### Q: 数据库连接失败？
A: 系统包含健康检查，后端会自动等待数据库就绪。首次启动由于需要初始化数据，可能需要等待约 30 秒。

### Q: 前端无法访问后端？
A: 
- 检查 docker-compose.yml 中的网络配置
- Nginx 已配置 `/api/` 代理到后端服务
- 容器间使用服务名 `backend` 通信

### Q: 如何查看初始数据？
A: 
- 系统启动时自动创建：
  - 1 个管理员账号（admin/123456）
  - 5 个班级（一年级1班、一年级2班、一年级3班、二年级1班、二年级2班）
  - 40 名学生（每个班级 8 名）

### Q: 如何停止服务？
A: 
```bash
docker compose down      # 停止容器
docker compose down -v   # 停止并清空数据卷（慎用）
```

## 📊 数据模型

### Admin（管理员表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| username | VARCHAR(50) | 用户名（唯一） |
| password_hash | VARCHAR(255) | 密码哈希 |

### Class（班级表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| name | VARCHAR(100) | 班级名称（唯一） |

### Student（学生表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| student_no | VARCHAR(50) | 学号（唯一） |
| name | VARCHAR(100) | 姓名 |
| class_id | BIGINT | 所属班级（外键） |

## 🔐 安全性

- ✅ 密码使用 BCrypt 加密存储（强度 10）
- ✅ 登录失败统一提示"用户名或密码错误"（不暴露具体原因）
- ✅ 后端参数严格验证（Hibernate Validator）
- ✅ 跨域配置（CORS）已启用
- ✅ 路由守卫防止未登录访问

## 🎯 验收标准

### 功能验收
- ✅ 未登录访问 `/students` 或 `/classes` 跳转到 `/login`
- ✅ 使用 `admin / 123456` 能成功登录
- ✅ 登录成功后进入学生管理页
- ✅ 学生 CRUD 和搜索功能正常
- ✅ 班级 CRUD 功能正常
- ✅ 班级有学生时无法删除，提示固定文案
- ✅ 退出登录后回到 `/login` 且不能访问后台页面
- ✅ 刷新页面不退出登录

### 工程质量验收
- ✅ `docker compose up --build` 一键启动成功
- ✅ 所有容器正常运行
- ✅ 数据库有初始数据
- ✅ 后端使用日志框架（SLF4J）
- ✅ 前端有错误提示（Element Plus Message）
- ✅ 代码分层清晰（MVC）
- ✅ 前端组件化拆分

### UI/UX 验收
- ✅ 使用 Element Plus UI 框架
- ✅ 按钮有 Hover 效果
- ✅ 表单对齐整齐
- ✅ 移动端布局正常
- ✅ 操作有明确的成功/失败反馈

---

*2026-01-22 - 学生管理系统项目完工*
