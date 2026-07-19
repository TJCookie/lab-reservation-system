# Lab Space - 智能实验室预约管理系统

Lab Space 是一个基于 **Spring Boot** 和 **Vue 3** 构建的现代化实验室预约与资源管理系统。它提供了实验室、设备、课程的在线管理与预约功能，支持多角色（管理员、教师、学生）权限控制，并采用 Apple Human Interface Guidelines 风格的 UI 设计。

## 🛠 技术栈

### 后端 (Backend)
- **Java**: 17+
- **Framework**: Spring Boot 2.7.x
- **Database**: MySQL 8.0
- **ORM**: MyBatis-Plus
- **Security**: Spring Security

### 前端 (Frontend)
- **Framework**: Vue 3 (Composition API)
- **Build Tool**: Vite
- **Language**: TypeScript
- **UI Library**: Element Plus
- **State Management**: Pinia
- **HTTP Client**: Axios

---

## 🚀 快速开始

### 1. 环境准备 (Prerequisites)

在运行项目之前，请确保您的开发环境已安装以下软件：

*   **Java JDK 17** 或更高版本
*   **Node.js** (推荐 v16 或 v18 LTS)
*   **MySQL** 8.0 数据库
*   **Maven** (通常集成在 IDE 中，也可单独安装)

### 2. 数据库配置

1.  启动您的 MySQL 服务。
2.  创建一个名为 `lab_reservation` 的数据库（或者不用手动创建，后端启动时会自动尝试创建）。
3.  打开后端配置文件 `lab-reservation-system/src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/lab_reservation?createDatabaseIfNotExist=true&...
    username: root  # 您的数据库用户名
    password: your_password  # 您的数据库密码
```

### 3. 启动后端 (Backend)

进入后端项目目录并运行：

```bash
cd lab-reservation-system

# 使用 Maven 运行
mvn spring-boot:run
```

后端服务启动成功后，将在 `http://localhost:8080` 运行。
*系统会自动初始化数据库表结构并插入测试数据。*

### 4. 启动前端 (Frontend)

打开一个新的终端窗口，进入前端项目目录：

```bash
cd lab-reservation-frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端服务启动成功后，通常运行在 `http://localhost:5173` 或 `http://localhost:3000` (具体请看终端输出)。
点击终端中的链接即可在浏览器中访问系统。

---

## 🔑 默认账号 (Default Accounts)

系统初始化时会自动创建以下测试账号：

| 角色 | 用户名 | 密码 | 权限说明 |
| :--- | :--- | :--- | :--- |
| **管理员** | `admin` | `123456` | 最高权限，管理所有资源、审核预约、用户管理 |
| **教师** | `teacher` | `password` | 可预约资源、管理课程、审核学生预约 |
| **学生** | `student` | `password` | 仅可查看资源、申请预约、管理个人预约 |

---

## ✨ 核心功能

*   **资源管理**：实验室、设备、课程的增删改查（管理员/教师）。
*   **预约系统**：直观的预约申请、冲突检测、审批流程。
*   **角色权限**：基于角色的访问控制，不同身份拥有不同界面和操作权限。
*   **Apple 风格 UI**：全屏时钟主页、毛玻璃侧边栏、流畅的交互体验。

## 📂 项目结构

```
.
├── lab-reservation-system/     # 后端 Spring Boot 项目
│   ├── src/main/java/          # Java 源代码
│   └── src/main/resources/     # 配置文件与 SQL 脚本
│
└── lab-reservation-frontend/   # 前端 Vue 3 项目
    ├── src/views/              # 页面组件
    ├── src/components/         # 公共组件
    └── src/store/              # Pinia 状态管理
```
