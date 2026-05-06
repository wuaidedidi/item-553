# 📚 图书管理系统

> 一站式图书借阅管理平台，助力图书馆数字化转型

一个现代化的全栈图书管理系统，采用 Spring Boot 和 Vue.js 构建，提供完整的图书管理、用户管理和借阅流程功能。

---

## 🛠 技术栈

| 层级 | 技术 |
|------|------|
| **前端** | Vue 3 + Element Plus + Pinia + Vue Router |
| **后端** | Java 17 + Spring Boot 3 + MyBatis-Plus |
| **数据库** | MySQL 8.0 |
| **认证** | JWT (JSON Web Token) + BCrypt |
| **部署** | Nginx + Spring Boot 可执行 Jar |

---

## 🏗️ 系统架构

```mermaid
flowchart TB
    subgraph Client["客户端"]
        Browser[浏览器]
    end
    
    subgraph Frontend["前端 (Vue 3 + Element Plus)"]
        UI[UI组件]
        Router[路由]
        Store[状态管理]
        API[HTTP客户端]
    end
    
    subgraph Backend["后端 (Spring Boot 3)"]
        Controller[控制器]
        Security[JWT安全过滤器]
        Service[业务层]
        Mapper[MyBatis映射器]
    end
    
    subgraph Database["数据库层"]
        MySQL[(MySQL 8.0)]
    end
    
    Browser --> UI
    UI --> Router
    Router --> Store
    Store --> API
    API -->|HTTP :3000| Controller
    Controller --> Security
    Security --> Service
    Service --> Mapper
    Mapper --> MySQL
```

---

## 💾 数据库设计

```mermaid
erDiagram
    USER ||--o{ BORROW_RECORD : 借阅
    BOOK ||--o{ BORROW_RECORD : 被借阅
    CATEGORY ||--o{ BOOK : 包含
    
    USER {
        bigint id PK
        varchar username UK
        varchar password
        varchar email
        varchar phone
        int role
        int status
    }
    
    CATEGORY {
        bigint id PK
        varchar name
        varchar description
        int sort_order
    }
    
    BOOK {
        bigint id PK
        varchar isbn UK
        varchar title
        varchar author
        varchar publisher
        bigint category_id FK
        int total_stock
        int available_stock
    }
    
    BORROW_RECORD {
        bigint id PK
        bigint user_id FK
        bigint book_id FK
        datetime borrow_date
        datetime due_date
        datetime return_date
        int status
    }
```

---

## 🚀 快速启动

### 前置条件
- JDK 17
- Maven 3.8+
- Node.js 18+
- MySQL 8.0

### 数据库准备

先创建并初始化数据库：

```bash
mysql -uroot -p < db/init.sql
```

默认连接参数在 `backend/src/main/resources/application.yml` 中配置，也可以通过环境变量覆盖：

```bash
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=library_db
export DB_USER=root
export DB_PASSWORD=root
```

### 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端默认监听 `http://localhost:8080/api`。

### 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端默认监听 `http://localhost:3000`，开发服务器会把 `/api` 代理到后端。

### 单 Dockerfile 运行

交付环境使用项目外层的单个 `Dockerfile` 构建镜像，镜像会在一个容器内启动 MySQL、Spring Boot 后端和 Nginx 前端：

```bash
docker build -t library-management-553 .
docker run --rm -p 3000:80 -p 8000:8080 library-management-553
```

访问地址：
- 前端页面: http://localhost:3000
- 后端接口: http://localhost:8000/api

---

## 🔗 服务地址

| 服务 | 地址 | 说明 |
|------|------|------|
| 前端 | http://localhost:3000 | Vue.js 网页应用 |
| 后端 | http://localhost:8080/api | Spring Boot REST API |
| 数据库 | localhost:3306 | MySQL 8.0 |

---

## 🧪 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| **管理员** | admin | 123456 |
| **图书管理员** | librarian | 123456 |
| **读者** | reader1 | 123456 |
| **读者** | reader2 | 123456 |

---

## 📱 功能模块

### 👥 用户管理
- 用户注册和JWT登录认证
- 基于角色的访问控制（管理员、图书管理员、读者）
- 个人资料管理和密码修改

### 📖 图书管理
- 图书增删改查
- 高级搜索（书名、作者、ISBN）
- 分类筛选
- 库存管理

### 📂 分类管理
- 图书分类组织
- 分类增删改查

### 📋 借阅管理
- 借阅申请流程
- 图书管理员审批/拒绝
- 图书归还处理
- 借阅历史记录

### 📊 仪表盘
- 实时统计数据
- 今日活动汇总
- 最近借阅记录
- 快捷操作入口

---

## 🔧 专业工程实践

### 1. 日志系统
- SLF4J + Logback 结构化日志
- 请求/响应日志便于调试
- 不同环境使用不同日志级别

### 2. 错误处理
- 使用 `@RestControllerAdvice` 全局异常处理
- 友好的错误信息返回给前端
- 验证错误正确格式化

### 3. 数据验证
- 后端: Jakarta Validation (JSR 380)
- 前端: Element Plus 表单验证
- DTO 模式处理请求/响应

### 4. API 设计
- RESTful API 设计规范
- 统一响应格式 (`Result<T>`)
- 分页支持
- 基于 JWT 的无状态认证

### 5. 生产就绪特性

| 特性 | 状态 | 实现方式 |
|------|------|----------|
| ✅ 响应式设计 | 已完成 | CSS Grid + Flexbox |
| ✅ 数据持久化 | 已完成 | MySQL + Docker Volume |
| ✅ 模块化架构 | 已完成 | 分层架构 |
| ✅ 错误处理 | 已完成 | 全局异常处理器 |
| ✅ 输入验证 | 已完成 | 前后端双重验证 |
| ✅ 身份认证 | 已完成 | JWT + BCrypt |
| ✅ 权限控制 | 已完成 | 基于角色的访问控制 |

---

## 📁 项目结构

```
图书管理系统/
├── docker-compose.yml          # Docker编排配置
├── README.md                   # 项目文档
├── backend/                    # Spring Boot后端
│   ├── Dockerfile
│   ├── pom.xml
│   ├── settings.xml            # Maven镜像配置
│   └── src/main/
│       ├── java/com/library/
│       │   ├── config/         # 配置类
│       │   ├── controller/     # REST控制器
│       │   ├── service/        # 业务逻辑
│       │   ├── mapper/         # MyBatis映射器
│       │   ├── entity/         # 实体类
│       │   ├── dto/            # 数据传输对象
│       │   ├── common/         # 公共工具
│       │   ├── util/           # 工具类
│       │   └── exception/      # 异常处理
│       └── resources/
│           ├── application.yml # 应用配置
│           └── mapper/         # MyBatis XML
├── frontend/                   # Vue 3前端
│   ├── Dockerfile
│   ├── nginx.conf             # Nginx配置
│   ├── package.json
│   └── src/
│       ├── api/               # API模块
│       ├── router/            # 路由
│       ├── stores/            # Pinia状态
│       ├── styles/            # 全局样式
│       └── views/             # 页面组件
│           ├── layout/        # 布局组件
│           ├── book/          # 图书管理
│           ├── category/      # 分类管理
│           ├── borrow/        # 借阅管理
│           └── user/          # 用户管理
└── db/
    └── init.sql               # 数据库初始化
```

---

## 🐳 Docker 配置

### 使用的镜像

| 服务 | 镜像 |
|------|------|
| 数据库 | mysql:8.0 |
| 后端构建 | maven:3.9-eclipse-temurin-17 |
| 后端运行 | eclipse-temurin:17-jre |
| 前端构建 | node:20-alpine |
| 前端运行 | nginx:alpine |

### 端口映射

| 服务 | 容器端口 | 主机端口 |
|------|----------|----------|
| 前端 | 80 | 3000 |
| 后端 | 8080 | 8000 |
| MySQL | 3306 | 3306 |

---

## ❓ 常见问题

### Docker 构建失败？
- 确保 Docker Desktop 正在运行
- 检查网络连接是否正常
- 尝试 `docker compose down -v` 然后重新构建

### 登录失败提示"密码错误"？
- 数据库可能未完全初始化
- 尝试 `docker compose down -v && docker compose up --build`

### 中文显示乱码？
- MySQL 已配置 utf8mb4 字符集
- 确保浏览器编码为 UTF-8

### 端口冲突？
- 检查 3000、8000、3306 端口是否被占用
- 如需要可修改 docker-compose.yml 中的端口映射

---

## 📝 许可证

MIT License - 可自由使用于任何用途。
