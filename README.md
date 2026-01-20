# MyCommunityHub

MyCommunityHub 是一个基于 Spring Cloud 微服务架构的社区交流平台，集成了发帖、评论、点赞、收藏、关注以及实时通知等功能。项目采用前后端分离设计，后端通过微服务模块化解耦业务，利用 RabbitMQ 实现异步削峰解耦，WebSocket 实现实时消息推送。

## 🏗 项目架构

项目采用标准的微服务分层架构：

- **网关层 (Gateway)**: 统一入口，负责路由转发、鉴权 (JWT) 和限流。
- **业务服务层**: 包含用户、帖子、评论、通知、文件等独立微服务。
- **公共模块**: 提供统一的响应结构、工具类和事件对象。
- **基础设施**: 使用 Nacos 做注册中心与配置中心，RabbitMQ 做消息中间件，MySQL 做持久化存储。

## 📦 模块说明

| 模块名称 | 描述 | 端口 (默认) |
| :--- | :--- | :--- |
| **Gateway** | API 网关，全局 JWT 认证过滤器 | 8080 |
| **Auth-service** | 认证服务，负责注册、登录，生产用户创建消息 | - |
| **User-Service** | 用户服务，管理用户信息，消费注册消息创建档案 | - |
| **Post-Service** | 帖子服务，处理发帖、删帖、标签、点赞/收藏 (异步) | - |
| **Comment-Service** | 评论服务，支持多级评论、点赞，触发通知 | - |
| **Notification-Service** | 通知服务，管理通知记录，提供 WebSocket 实时推送 | 8096 |
| **File-Service** | 文件服务，处理图片/文件上传与管理 | - |
| **common-library** | 公共依赖，包含 Result、JWT 工具、RabbitMQ 事件类 | - |

## 🛠 技术栈

- **核心框架**: Spring Boot 3.x, Spring Cloud
- **服务治理**: Nacos (注册中心/配置中心)
- **服务调用**: OpenFeign
- **消息队列**: RabbitMQ (处理点赞、评论、用户注册等异步业务)
- **持久层**: MyBatis / MyBatis-Plus, MySQL
- **实时通信**: Spring WebSocket
- **鉴权**: JWT (JSON Web Token)
- **开发语言**: Java 17

## ✨ 核心功能

1.  **用户体系**
    - 注册/登录 (JWT 鉴权)
    - 用户信息管理 (头像、昵称)
    - 异步注册流程 (Auth -> RabbitMQ -> User)

2.  **内容社区**
    - 帖子发布与富文本/图片支持
    - 帖子流浏览
    - 标签分类

3.  **互动社交**
    - **评论系统**: 支持盖楼式回复 (Parent/Root 结构)
    - **点赞/收藏**: 异步处理点赞事件，减轻数据库压力
    - **通知系统**:
        - 评论回复通知
        - 点赞通知
        - WebSocket 实时弹窗推送

4.  **文件服务**
    - 统一文件上传接口
    - 静态资源映射

## 🚀 快速开始

### 前置要求
- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- RabbitMQ
- Nacos Server

### 启动顺序
1.  启动 **Nacos,Seata** 服务。
2.  启动 **RabbitMQ** 服务。
3.  启动 **Gateway** (网关)。
4.  依次启动各业务微服务:
    - Auth-service
    - User-Service
    - Post-Service
    - Comment-Service
    - Notification-Service
    - File-Service

### 配置文件
请确保各模块 `application.yml` 或 Nacos 配置中心中正确配置了以下信息：
- MySQL 地址与账号密码
- RabbitMQ 地址与账号密码
- Nacos Server 地址



### sql脚本

见sql文件夹
