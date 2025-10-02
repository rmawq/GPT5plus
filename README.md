# GPT5plus 企业迷你云盘设计
本仓库用于整理基于 Java 技术栈实现企业迷你云盘系统的需求分析与架构规划，并提供一个可运行的 Spring Boot 代码骨架以验证主要业务流程。详细设计文档请参见 [`docs/enterprise-mini-cloud-drive.md`](docs/enterprise-mini-cloud-drive.md)。

## 概述
- **核心目标**：支持普通用户、部门管理员、企业管理员在个人、部门、企业空间内进行文件存储、共享、审批与权限控制。
- **主要模块**：认证授权、用户与组织管理、文件存储与共享、搜索索引、审批流程、回收站与审计。
- **技术路线**：Spring Boot + Spring Validation，使用内存存储模拟用户、文件、审批与回收站逻辑，可根据设计文档替换为数据库、对象存储等生产级组件。

## 快速导航
| 内容 | 说明 |
| --- | --- |
| [系统设计文档](docs/enterprise-mini-cloud-drive.md) | 全量功能说明、领域模型、API 设计与安全策略 |
| [示例后端代码](src/main/java) | Spring Boot 代码骨架，覆盖用户、空间、分享、审批、回收站、搜索等接口 |

## 快速开始
```bash
mvn spring-boot:run
```

服务默认运行在 `http://localhost:8080`，所有业务接口使用 `X-Auth-Token` 头部传递登录 token。项目基于内存存储，适合用于原型验证或作为正式实现的起点。

### 主要接口速览
- **认证**：`POST /api/auth/register` 注册新用户（默认冻结）、`POST /api/auth/login` 获取访问令牌、`POST /api/auth/activate/{userId}` 激活账户。
- **用户中心**：`GET/PUT /api/users/me` 查询与更新个人资料，`POST /api/users/me/password` 修改密码，`PUT /api/users/me/security-questions` 配置找回密码问题。
- **空间管理**：`POST /api/spaces/folders` 新建目录、`POST /api/spaces/files` 上传文件（仅元数据）、`PUT /api/spaces/{fileId}/share` 配置分享权限，支持重命名、移动、复制与删除。
- **共享访问**：`GET /api/spaces/shared` 查看分享给当前用户或所属部门的目录；`GET /api/spaces/{spaceType}/{spaceId}` 浏览个人/部门/企业空间内容。
- **搜索与审批**：`GET /api/search?keyword=` 模糊搜索可访问的文件；`POST /api/approvals` 发起审批，`POST /api/approvals/{id}/decision` 审批通过/驳回或转交下级审批人。
- **回收站**：`GET /api/recycle` 查看删除记录，支持还原与清空操作。

> **后续扩展建议**：结合设计文档，将内存实现替换为数据库与对象存储，补充鉴权、审计日志、异步任务等生产特性。
