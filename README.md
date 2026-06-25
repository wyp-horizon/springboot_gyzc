# 基于SpringBoot+Vue+Uniapp的公益众筹与社会救助平台

## 📋 项目简介

这是一套商业化级别的公益众筹与社会救助双端平台，包含PC管理后台、PC用户端、Uniapp微信小程序/手机H5，采用前后端分离架构，支持高可用、易扩展、可视化配置、全功能覆盖。

### 核心亮点
- 🤖 **AI智能客服**：双端适配，智能响应咨询、自动转人工
- 📦 **旧物捐赠**：全流程覆盖，平台统一对接捐赠人与贫困山区
- 🔄 **灵活配置**：轮播图、广告位、平台信息可后台一键替换
- 📊 **数据可视化**：平台数据大盘、多维度统计报表
- 🔒 **合规安全**：实名认证、数据脱敏、敏感词过滤

---

## 🛠️ 技术栈

### 后端（SpringBoot）
- **框架**：SpringBoot 2.7.x、SpringMVC、SpringSecurity、MyBatis-Plus
- **数据库**：MySQL 8.0、Redis
- **中间件**：OSS/本地存储、JWT令牌、定时任务、邮件/短信通知
- **规范**：RESTful API、统一返回格式、全局异常处理、Swagger/Knife4j

### 前端（PC端：Vue）
- **框架**：Vue3 + Vite + Element Plus
- **功能**：响应式布局、路由守卫、状态管理、axios请求封装

### 移动端（Uniapp）
- **框架**：Uniapp (Vue3)、uView UI/Vant Weapp
- **适配**：微信小程序、H5

---

## 📁 项目结构

```
公益众筹与社会救助平台/
├── backend/                 # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/charity/backend/
│   │   │   │   ├── controller/      # 控制器
│   │   │   │   ├── service/         # 服务层
│   │   │   │   ├── mapper/        # 数据访问层
│   │   │   │   ├── entity/        # 实体类
│   │   │   │   ├── config/        # 配置类
│   │   │   │   ├── common/        # 公共类
│   │   │   │   ├── utils/         # 工具类
│   │   │   │   ├── dto/           # 数据传输对象
│   │   │   │   └── vo/            # 视图对象
│   │   │   └── resources/        # 资源文件
│   │   └── test/
│   └── pom.xml
├── pc-admin/              # PC管理后台
│   ├── src/
│   │   ├── views/         # 页面
│   │   ├── components/    # 组件
│   │   ├── router/        # 路由
│   │   ├── api/           # API
│   │   ├── store/         # 状态管理
│   │   ├── styles/        # 样式
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
├── pc-user/               # PC用户端
│   └── (结构同pc-admin
├── uniapp/                # Uniapp移动端
│   ├── src/
│   │   ├── pages/         # 页面
│   │   ├── components/    # 组件
│   │   └── api/           # API
│   ├── manifest.json
│   ├── pages.json
│   └── package.json
├── sql/                   # 数据库脚本
│   └── charity_db.sql
├── docs/                  # 文档
├── 项目详细提示词.md
└── README.md
```

---

## 🚀 快速开始

### 环境要求
- JDK 1.8+
- Node.js 14+
- MySQL 8.0+
- Redis 5.0+
- Maven 3.6+

### 1. 数据库初始化

```bash
# 创建数据库并导入SQL脚本
mysql -u root -p
source sql/charity_db.sql
```

### 2. 后端启动

```bash
cd backend

# 修改配置文件 application.yml 中的数据库和Redis连接信息

# 启动项目
mvn spring-boot:run
```

后端服务启动后，访问地址：http://localhost:8080

接口文档：http://localhost:8080/doc.html

### 3. PC管理后台启动

```bash
cd pc-admin

# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build
```

管理后台访问地址：http://localhost:3000

测试账号：admin / admin123

### 4. PC用户端启动

```bash
cd pc-user

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

### 5. Uniapp移动端启动

使用HBuilderX打开uniapp目录，或使用命令行：

```bash
cd uniapp

# 安装依赖
npm install

# H5运行
npm run dev:h5

# 微信小程序运行
npm run dev:mp-weixin
```

---

## 📊 核心功能模块

### 1. 系统管理模块
- ✅ 管理员权限管理（三级权限
- ✅ 系统配置中心
- ✅ 轮播图管理
- ✅ 广告管理
- ✅ 公告/资讯管理
- ✅ 系统日志

### 2. 用户管理模块
- ✅ 用户体系（手机号/微信登录）
- ✅ 实名认证
- ✅ 个人中心

### 3. 公益众筹模块
- ✅ 众筹项目发起
- ✅ 众筹审核
- ✅ 众筹展示
- ✅ 捐款支付
- ✅ 筹款管理

### 4. 社会救助模块
- ✅ 救助申请
- ✅ 救助审核与帮扶
- ✅ 救助公示

### 5. 旧物捐赠模块
- ✅ 旧物捐赠发布
- ✅ 捐赠需求发布
- ✅ 捐赠匹配
- ✅ 捐赠物流跟踪
- ✅ 捐赠公示与感谢

### 6. AI客服模块（核心亮点）
- ✅ 基础智能咨询
- ✅ 会话管理
- ✅ 智能转人工
- ✅ 知识库管理

---

## 🔑 测试账号

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 超级管理员 | admin | admin123 | 拥有所有权限 |

---

## 📝 更新日志

### v1.0.0 (2024-03-16)
- ✅ 项目初始化
- ✅ 后端基础架构搭建
- ✅ 数据库设计与实现
- ✅ PC管理后台基础框架
- ✅ PC用户端基础框架
- ✅ Uniapp移动端基础框架

---

## 📄 许可证

本项目仅供学习交流使用。

---

## 📞 联系方式

如有问题，请联系项目维护者。
