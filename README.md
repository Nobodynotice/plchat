# PLChat

一个基于 Spring Boot + Vue3 + Electron 的即时通讯应用。

## 项目简介

PLChat 是一个功能完整的即时通讯系统，支持实时消息、文件传输等功能。项目采用前后端分离架构，后端使用 Spring Boot + Netty 实现高性能消息推送，前端使用 Vue3 + Electron 打造跨平台桌面应用。

## 技术栈

### 后端
- **框架**: Spring Boot 2.6.1
- **数据库**: MySQL 8.0
- **缓存**: Redis + Redisson
- **持久层**: MyBatis
- **实时通信**: Netty 4.1.50
- **其他**: FastJSON, Apache Commons, Easy Captcha

### 前端
- **框架**: Vue 3.3.4
- **桌面端**: Electron 25.6.0
- **UI 组件**: Element Plus 2.4.3
- **构建工具**: Vite 4.4.9 + Electron Vite
- **状态管理**: Pinia 2.1.7
- **路由**: Vue Router 4.2.5
- **其他**: Axios, WebSocket, SQLite3

## 项目结构

```
EasyChat/
├── EasyChat-java/          # 后端项目
│   ├── src/
│   │   └── main/
│   │       ├── java/       # Java 源码
│   │       └── resources/  # 配置文件
│   └── pom.xml            # Maven 配置
│
└── vue/
    └── easychat-front/    # 前端项目
        ├── src/           # 源码
        ├── resources/     # 资源文件
        └── package.json   # npm 配置
```

## 功能特性

- ✅ 用户注册/登录
- ✅ 实时消息推送
- ✅ 文件传输
- ✅ 图片/视频预览
- ✅ 验证码验证
- ✅ 跨平台桌面应用（Windows/Mac/Linux）

## 快速开始

### 环境要求

- JDK 1.8+
- Maven 3.6+
- Node.js 16+
- MySQL 8.0+
- Redis 5.0+

### 后端启动

1. 配置数据库
   - 创建 MySQL 数据库
   - 修改 `EasyChat-java/src/main/resources/application.yml` 中的数据库配置

2. 配置 Redis
   - 确保 Redis 服务已启动
   - 修改配置文件中的 Redis 连接信息

3. 启动后端服务
```bash
cd EasyChat-java
mvn clean install
mvn spring-boot:run
```

### 前端启动

1. 安装依赖
```bash
cd vue/easychat-front
npm install
```

2. 开发模式运行
```bash
npm run dev
```

3. 打包应用
```bash
# Windows
npm run build:win

# macOS
npm run build:mac

# Linux
npm run build:linux
```

## 配置说明

### 后端配置
主要配置文件位于 `EasyChat-java/src/main/resources/`：
- `application.yml` - 主配置文件
- 数据库连接配置
- Redis 连接配置
- Netty 服务端口配置

### 前端配置
- `vue/easychat-front/package.json` - 项目依赖和构建配置
- Electron 打包配置

## 开发说明

### 后端开发
- 主入口: `com.easychat.EasyChatApplication`
- 使用 MyBatis 进行数据持久化
- 使用 Netty 实现 WebSocket 长连接
- 使用 Redis 进行会话管理和缓存

### 前端开发
- 基于 Vue3 Composition API
- 使用 Pinia 进行状态管理
- 使用 Element Plus 组件库
- Electron 主进程和渲染进程分离

## 许可证

MIT License

## 贡献

欢迎提交 Issue 和 Pull Request！

## 联系方式

如有问题，请提交 Issue 或联系项目维护者。
