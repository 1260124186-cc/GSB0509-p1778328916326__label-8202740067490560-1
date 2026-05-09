# 学生管理系统 MVP 实施计划

## 项目概述

开发一个学生管理系统 MVP，管理员可以通过后台管理班级和学生。系统采用前后端分离架构，完全 Docker 化，支持一键启动。

**核心需求**：
- 管理员登录认证（默认账号 admin/123456）
- 班级管理（增删改查，有学生时禁止删除）
- 学生管理（增删改查，搜索，分配班级）
- 登录态持久化和路由守卫

---

## 技术栈

### 后端
- **框架**: Spring Boot 3.2.x
- **数据库**: MySQL 8.0
- **ORM**: Spring Data JPA (Hibernate)
- **安全**: BCrypt 密码加密
- **验证**: Hibernate Validator
- **日志**: Spring Boot Logging (Logback)

### 前端
- **框架**: Vue 3 + Vite
- **UI 组件**: Element Plus
- **路由**: Vue Router
- **状态管理**: Pinia
- **HTTP 客户端**: Axios
- **构建工具**: Vite

### 基础设施
- **容器化**: Docker + Docker Compose
- **数据持久化**: Docker Volume
- **Web 服务器**: Nginx (前端生产环境)

---

## 项目结构

```
555/
├── README.md                    # 项目说明文档
├── docker-compose.yml           # Docker 编排文件
├── .gitignore                   # Git 忽略配置
├── .dockerignore                # Docker 忽略配置
├── backend/                     # Spring Boot 后端
│   ├── Dockerfile
│   ├── .dockerignore
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/student/management/
│           │       ├── StudentManagementApplication.java
│           │       ├── config/          # 配置类
│           │       ├── entity/          # 数据模型
│           │       │   ├── Admin.java
│           │       │   ├── Class.java
│           │       │   └── Student.java
│           │       ├── repository/      # JPA Repository
│           │       ├── service/         # 业务逻辑层
│           │       ├── controller/      # REST API
│           │       ├── dto/             # 数据传输对象
│           │       └── exception/       # 异常处理
│           └── resources/
│               ├── application.yml      # 应用配置
│               └── data.sql             # 初始化数据
└── frontend/                    # Vue 3 前端
    ├── Dockerfile
    ├── .dockerignore
    ├── package.json
    ├── vite.config.js
    ├── nginx.conf               # Nginx 配置
    └── src/
        ├── main.js
        ├── App.vue
        ├── router/              # 路由配置
        ├── store/               # Pinia 状态管理
        ├── api/                 # API 请求封装
        ├── views/               # 页面组件
        │   ├── Login.vue
        │   ├── Students.vue
        │   └── Classes.vue
        ├── components/          # 通用组件
        │   └── Layout.vue
        └── utils/               # 工具函数
```

---

## 数据模型设计

### 1. Admin（管理员表）

| 字段 | 类型 | 说明 | 约束 |
|------|------|------|------|
| id | BIGINT | 主键 | AUTO_INCREMENT |
| username | VARCHAR(50) | 用户名 | UNIQUE, NOT NULL |
| password_hash | VARCHAR(255) | 密码哈希 | NOT NULL |

**初始数据**:
- username: `admin`
- password: `123456` (存储为 BCrypt 哈希)

### 2. Class（班级表）

| 字段 | 类型 | 说明 | 约束 |
|------|------|------|------|
| id | BIGINT | 主键 | AUTO_INCREMENT |
| name | VARCHAR(100) | 班级名称 | UNIQUE, NOT NULL |

**初始数据**: 预置 3-5 个班级（如"一年级1班"，"一年级2班"等）

### 3. Student（学生表）

| 字段 | 类型 | 说明 | 约束 |
|------|------|------|------|
| id | BIGINT | 主键 | AUTO_INCREMENT |
| student_no | VARCHAR(50) | 学号 | UNIQUE, NOT NULL |
| name | VARCHAR(100) | 姓名 | NOT NULL |
| class_id | BIGINT | 所属班级 | FOREIGN KEY, NOT NULL |

**初始数据**: 每个班级预置 5-10 名学生

---

## API 设计

### 认证 API

#### POST /api/auth/login
登录接口

**请求体**:
```json
{
  "username": "admin",
  "password": "123456"
}
```

**响应**:
```json
{
  "success": true,
  "message": "登录成功",
  "data": {
    "token": "jwt_token_here",
    "username": "admin"
  }
}
```

**错误响应**:
```json
{
  "success": false,
  "message": "用户名或密码错误"
}
```

### 班级管理 API

#### GET /api/classes
获取班级列表

**响应**:
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "name": "一年级1班",
      "studentCount": 8
    }
  ]
}
```

#### POST /api/classes
新增班级

**请求体**:
```json
{
  "name": "一年级3班"
}
```

#### PUT /api/classes/{id}
编辑班级

**请求体**:
```json
{
  "name": "一年级3班(更新)"
}
```

#### DELETE /api/classes/{id}
删除班级

**成功响应**:
```json
{
  "success": true,
  "message": "删除成功"
}
```

**失败响应（有学生）**:
```json
{
  "success": false,
  "message": "该班级下仍有学生，无法删除。请先将学生转移到其他班级。"
}
```

### 学生管理 API

#### GET /api/students?keyword=xxx
获取学生列表（支持搜索）

**参数**:
- keyword: 可选，按学号或姓名模糊搜索

**响应**:
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "studentNo": "2024001",
      "name": "张三",
      "classId": 1,
      "className": "一年级1班"
    }
  ]
}
```

#### POST /api/students
新增学生

**请求体**:
```json
{
  "studentNo": "2024001",
  "name": "张三",
  "classId": 1
}
```

#### PUT /api/students/{id}
编辑学生

**请求体**:
```json
{
  "name": "张三(更新)",
  "classId": 2
}
```

> **注意**: 学号不可修改

#### DELETE /api/students/{id}
删除学生

---

## 前端页面设计

### 1. 登录页 (`/login`)

**设计要点**:
- 居中卡片式布局
- 现代渐变背景
- 用户名 + 密码输入框
- 登录按钮有 Hover 效果
- 登录中 Loading 状态
- 错误提示使用 Element Plus Message

**布局示意**:
```
┌────────────────────────────────────┐
│                                    │
│     ┌──────────────────────┐      │
│     │   学生管理系统 MVP   │      │
│     │                      │      │
│     │  Username: [____]    │      │
│     │  Password: [____]    │      │
│     │                      │      │
│     │      [登录按钮]       │      │
│     └──────────────────────┘      │
│                                    │
└────────────────────────────────────┘
```

### 2. 学生管理页 (`/students`)

**设计要点**:
- 顶部：标题 + 搜索框 + 新增按钮 + 退出登录
- 数据表格：学号、姓名、班级名称、操作列
- 操作：编辑、删除按钮
- 新增/编辑弹窗：统一样式
- 删除二次确认
- 响应式布局（移动端卡片式）

**布局示意**:
```
┌────────────────────────────────────────────────┐
│  学生管理       [搜索框]  [新增]      [退出]    │
├────────────────────────────────────────────────┤
│  学号      姓名      班级      操作            │
│  ───────────────────────────────────────────   │
│  2024001  张三   一年级1班   [编辑] [删除]     │
│  2024002  李四   一年级1班   [编辑] [删除]     │
└────────────────────────────────────────────────┘
```

### 3. 班级管理页 (`/classes`)

**设计要点**:
- 顶部：标题 + 新增按钮 + 退出登录
- 数据表格：班级名称、学生人数、操作列
- 删除时检查学生人数
- 响应式布局

---

## Docker 配置

### docker-compose.yml

```yaml
services:
  db:
    image: mysql:8.0
    container_name: student-db
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: student_management
    volumes:
      - mysql-data:/var/lib/mysql
    ports:
      - "3306:3306"
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      timeout: 5s
      retries: 5

  backend:
    build: ./backend
    container_name: student-backend
    depends_on:
      db:
        condition: service_healthy
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://db:3306/student_management
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: root123
    ports:
      - "8080:8080"

  frontend:
    build: ./frontend
    container_name: student-frontend
    depends_on:
      - backend
    ports:
      - "3000:3000"

volumes:
  mysql-data:
```

### Backend Dockerfile

```dockerfile
# 构建阶段
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn package -DskipTests

# 运行阶段
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Frontend Dockerfile

```dockerfile
# 构建阶段
FROM node:20-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm config set registry https://registry.npmmirror.com
RUN npm ci
COPY . .
RUN npm run build

# 生产阶段
FROM nginx:alpine
COPY --from=builder /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 3000
CMD ["nginx", "-g", "daemon off;"]
```

---

## 核心业务逻辑

### 1. 密码加密
使用 Spring Security 的 BCrypt 加密密码：
```java
BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
String hashedPassword = encoder.encode("123456");
```

### 2. 唯一性验证
- 学号唯一性：通过数据库 UNIQUE 约束 + 业务层校验
- 班级名称唯一性：同上

错误消息：
- 学号重复：`"学号已存在"`
- 班级名称重复：`"班级名称已存在"`

### 3. 班级删除规则
```java
public void deleteClass(Long classId) {
    long studentCount = studentRepository.countByClassId(classId);
    if (studentCount > 0) {
        throw new BusinessException("该班级下仍有学生，无法删除。请先将学生转移到其他班级。");
    }
    classRepository.deleteById(classId);
}
```

### 4. 学号不可修改
在学生编辑 API 中，DTO 不包含 studentNo 字段，仅更新 name 和 classId。

### 5. 登录态持久化
- 使用 JWT Token
- 前端存储在 localStorage
- Axios 请求拦截器自动添加 Authorization Header
- 路由守卫检查 Token 有效性

---

## 前端路由守卫

```javascript
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token');
  
  if (to.path === '/login') {
    next();
  } else {
    if (token) {
      next();
    } else {
      next('/login');
    }
  }
});
```

---

## UI/UX 规范

### 视觉风格
- **色彩**: Element Plus 默认主题色（蓝色系）
- **布局**: 卡片式设计，合理留白
- **字体**: 系统默认无衬线字体
- **圆角**: 4-8px
- **阴影**: 轻微阴影增强层次感

### 交互反馈
- **成功操作**: Element Plus Message 提示
- **错误操作**: Element Plus Message 错误提示
- **加载状态**: Loading 图标
- **删除确认**: MessageBox 二次确认
- **按钮 Hover**: 颜色加深或动画效果

### 响应式设计
- **桌面端**: 表格布局
- **移动端**: Element Plus 自动响应式适配

---

## 验收标准检查清单

### 功能验收
- [ ] 未登录访问 `/students` 或 `/classes` 跳转到 `/login`
- [ ] 使用 `admin / 123456` 能成功登录
- [ ] 登录成功后进入学生管理页
- [ ] 可以新增学生（学号、姓名、班级必填）
- [ ] 可以编辑学生（姓名、班级可改，学号不可改）
- [ ] 可以删除学生（有二次确认）
- [ ] 可以按学号或姓名搜索学生
- [ ] 可以新增班级（班级名称必填且唯一）
- [ ] 可以编辑班级（修改班级名称）
- [ ] 班级有学生时不能删除，并提示固定文案
- [ ] 班级无学生时可以删除
- [ ] 退出登录后回到 `/login`，且不能访问后台页面
- [ ] 刷新页面不退出登录

### 工程质量验收
- [ ] `docker compose up --build` 一键启动成功
- [ ] 前端端口 3000，后端端口 8080，数据库端口 3306
- [ ] 所有容器正常运行
- [ ] 数据库有初始数据（管理员、班级、学生）
- [ ] 后端使用日志框架（非 System.out.println）
- [ ] 前端有错误提示（Toast）
- [ ] 代码分层清晰（Controller, Service, Repository）
- [ ] 前端组件化拆分

### UI/UX 验收
- [ ] 使用 Element Plus UI 框架
- [ ] 按钮有 Hover 效果
- [ ] 表单对齐整齐
- [ ] 移动端布局正常
- [ ] 操作有明确的成功/失败反馈

---

## 开发优先级

### Phase 1: 基础设施（优先级：高）
1. 创建目录结构
2. 配置 Docker 编排
3. 初始化 Spring Boot 项目
4. 初始化 Vue 3 项目

### Phase 2: 后端核心（优先级：高）
1. 数据模型和 Repository
2. Service 业务逻辑
3. Controller API
4. 数据初始化脚本

### Phase 3: 前端核心（优先级：高）
1. 路由配置和守卫
2. 登录页
3. 学生管理页
4. 班级管理页

### Phase 4: 集成与优化（优先级：中）
1. 前后端联调
2. UI 美化
3. 响应式适配
4. 错误处理优化

### Phase 5: 验证与文档（优先级：高）
1. 功能全量测试
2. 编写 README.md
3. 创建 walkthrough.md

---

## 风险与注意事项

> [!WARNING]
> **Docker 数据库连接问题**
> 
> 后端连接数据库时，必须使用服务名 `db` 而非 `localhost`。确保在 `application.yml` 中正确配置：
> ```yaml
> spring:
>   datasource:
>     url: jdbc:mysql://db:3306/student_management
> ```

> [!IMPORTANT]
> **初始数据必须存在**
> 
> 系统启动时必须自动创建：
> - 默认管理员账号（admin/123456）
> - 至少 3 个班级
> - 每个班级至少 5 名学生
> 
> 使用 Spring Boot 的 `data.sql` 或 `@PostConstruct` 实现。

> [!CAUTION]
> **密码安全**
> 
> 密码必须使用 BCrypt 加密存储，严禁明文。初始化脚本中的密码也必须预先哈希。

---

## 时间估算

- **基础设施搭建**: 15 分钟
- **后端开发**: 45 分钟
- **前端开发**: 60 分钟
- **集成测试**: 30 分钟
- **文档编写**: 20 分钟

**总计**: 约 2.5-3 小时

---

## 下一步行动

请审阅本实施计划，确认后我将开始执行开发工作。
