# 博客系统项目技术栈介绍
## 项目概述
这是一个基于前后端分离架构的博客系统，包含用户管理、博客发布、评论互动等功能。

## 前端技术栈
- Vue.js 3.5.18 ：前端MVVM框架，用于构建用户界面
- Vue Router 4.5.1 ：Vue.js官方路由管理器，实现页面间的导航
- Element Plus 2.10.7 ：基于Vue 3的组件库，提供丰富的UI组件
- Axios 1.11.0 ：基于Promise的HTTP客户端，用于与后端API交互
- WangEditor 5.1.23 ：富文本编辑器，用于博客内容编辑
- Vite 7.0.6 ：现代前端构建工具，提供快速的开发体验
- @element-plus/icons-vue 2.3.2 ：Element Plus图标库
## 后端技术栈
- Spring Boot 3.0.2 ：基于Spring的后端开发框架
- MyBatis 3.0.0 ：持久层框架，简化数据库操作
- PageHelper 1.4.6 ：分页插件，简化分页查询
- Hutool 5.8.26 ：Java工具类库，提供丰富的工具方法
- MySQL ：关系型数据库，用于数据存储
- Java 17 ：编程语言

## 项目结构

```
e:\Project\blog\
├── .idea\          # IDE配置文件
├── files\          # 上传的文件存储
├── springboot\     # 后端Spring Boot项目
│   ├── pom.xml     # Maven依赖配置
│   ├── src\        # 源代码
│   └── target\     # 编译输出
└── vue\            # 前端Vue项目
    ├── public\     # 静态资源
    ├── src\        # 源代码
    ├── package.json # npm依赖配置
    └── vite.config.js # Vite配置
```

## 开发环境
- Node.js ：^20.19.0 或 >=22.12.0
- Java ：17
- Maven ：用于后端项目构建
- Vite ：用于前端项目构建和开发服务器
- IDEA:2025.2
## 功能模块
1. 
   用户管理 ：注册、登录、个人资料管理
2. 
   博客管理 ：发布、编辑、删除博客
3. 
   评论系统 ：发表、删除评论
4. 
   文件上传 ：支持图片等文件上传
5. 
   
   分页功能 ：博客列表、评论列表分页展示
   