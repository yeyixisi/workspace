# 教育平台项目本地部署指南

## 📋 项目概述

这是一个基于 **Vue 3 + Spring Boot** 的现代化教育平台，提供完整的在线教育解决方案。

### 🎯 主要功能
- **用户管理**: 用户注册、登录、权限控制
- **课程管理**: 课程创建、编辑、学生选课
- **作业系统**: 作业发布、提交、批改
- **实时聊天**: WebSocket实时通信
- **文件管理**: MinIO对象存储
- **个人中心**: 用户资料管理

## 🚀 快速部署

### 一键部署
在项目根目录运行：
```powershell
.\deploy.ps1
```

## 📋 环境要求

### 必需环境
- **Java 17+** - Spring Boot运行环境
- **Node.js 18+** - Vue前端开发环境
- **MySQL 8.0+** - 数据库服务
- **Redis 6.0+** - 缓存服务
- **Maven 3.6+** - Java项目构建工具

### 推荐环境
- **操作系统**: Windows 10/11, macOS, Linux
- **内存**: 8GB+
- **磁盘空间**: 2GB+

## 📁 项目结构

```
workspace/
├── sp-sever/sp-sever/                    # 后端项目 (Spring Boot)
│   ├── src/main/java/com/example/spsever/
│   │   ├── controller/                   # 控制器层
│   │   ├── service/                      # 服务层
│   │   ├── domain/                       # 实体类
│   │   ├── mapper/                       # MyBatis映射器
│   │   ├── config/                       # 配置类
│   │   └── utils/                        # 工具类
│   ├── src/main/resources/
│   │   ├── application.yml               # 应用配置
│   │   └── mapper/                       # SQL映射文件
│   └── pom.xml                          # Maven配置
├── SoftwarePractice/softwarepractice/    # 前端项目 (Vue 3)
│   ├── src/
│   │   ├── components/                   # Vue组件
│   │   ├── views/                        # 页面视图
│   │   ├── stores/                       # Pinia状态管理
│   │   ├── router/                       # 路由配置
│   │   ├── axios/                        # HTTP请求配置
│   │   └── Utils/                        # 工具函数
│   ├── package.json                      # 依赖配置
│   └── vite.config.js                    # Vite配置
├── deploy.ps1                           # 部署脚本
└── README.md                            # 说明文档
```

## ⚙️ 配置说明

### 数据库配置
```yaml
# application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/platform_study
    username: root
    password: root
```

### Redis配置
```yaml
spring:
  data:
    redis:
      host: 127.0.0.1
      port: 6379
```

### 前端代理配置
```javascript
// vite.config.js
server: {
  proxy: {
    '/sands': {
      target: 'http://localhost:8081/',
      changeOrigin: true,
      rewrite: path => path.replace(/^\/sands/, '')
    }
  }
}
```

## 🌐 访问地址

部署成功后，可通过以下地址访问：

- **前端应用**: http://localhost:5173
- **后端API**: http://localhost:8081

## 🔧 手动部署步骤

### 1. 准备数据库
```sql
CREATE DATABASE IF NOT EXISTS platform_study 
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 启动Redis服务
```bash
redis-server
```

### 3. 启动后端服务
```bash
cd sp-sever/sp-sever
# 使用Maven wrapper
.\mvnw.cmd spring-boot:run
# 或使用系统Maven
mvn spring-boot:run
```

### 4. 启动前端服务
```bash
cd SoftwarePractice/softwarepractice
npm install
npm run dev
```

## ⚠️ 注意事项

### 端口占用
- **前端端口**: 5173 (Vite开发服务器)
- **后端端口**: 8081 (Spring Boot应用)
- **Redis端口**: 6379 (Redis服务)
- **MySQL端口**: 3306 (MySQL数据库)

### 数据库配置
- 确保MySQL服务已启动
- 确认用户名密码正确
- 数据库 `platform_study` 会自动创建

### 依赖管理
- 前端依赖会自动安装
- 后端依赖通过Maven管理
- 首次运行可能需要下载依赖

## 🔍 故障排除

### 常见问题

#### 1. 端口被占用
```bash
# 查看端口占用
netstat -ano | findstr :5173
netstat -ano | findstr :8081

# 结束占用进程
taskkill /PID <进程ID> /F
```

#### 2. 数据库连接失败
- 检查MySQL服务是否启动
- 确认用户名密码正确
- 检查数据库是否存在

#### 3. 前端依赖安装失败
```bash
# 清除缓存重新安装
npm cache clean --force
rm -rf node_modules package-lock.json
npm install
```

#### 4. 后端编译失败
```bash
# 清理并重新编译
mvn clean install
```

### 日志查看
- **前端日志**: 查看Vite启动窗口
- **后端日志**: 查看Spring Boot启动窗口
- **数据库日志**: 查看MySQL错误日志

## 📞 技术支持

### 检查清单
1. ✅ 环境配置是否正确
2. ✅ 服务是否正常启动
3. ✅ 网络连接是否正常
4. ✅ 日志文件中的错误信息

### 成功标志
当看到以下信息时，表示部署成功：
```
🎉 所有服务运行正常！部署成功！
前端: http://localhost:5173
后端: http://localhost:8081
```

## 🎉 开始使用

部署成功后，您可以：
1. 访问 http://localhost:5173 开始使用
2. 注册新用户账户
3. 创建课程和作业
4. 体验实时聊天功能

---

**祝您使用愉快！** 🚀
# workspace
# workspace
