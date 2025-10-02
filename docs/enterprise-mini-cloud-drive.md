# 企业迷你云盘系统设计（Java）

## 1. 目标概述
本设计旨在基于 Java 技术栈构建一个具备企业级权限控制与协作能力的迷你云盘系统。系统需要支持普通用户、部门管理员、企业管理员三类主体，实现从登录注册、个人与共享空间管理到审批、回收站、权限继承等业务场景。

## 2. 技术选型
- **后端框架**：Spring Boot 3.x（整合 Spring MVC + Spring Security + Spring Data JPA）。
- **认证与授权**：Spring Security + JWT，支持多角色权限模型。
- **数据库**：PostgreSQL（或 MySQL）；采用 JPA/Hibernate 进行 ORM 映射。
- **对象存储**：本地文件系统 / MinIO（可根据部署环境扩展至 S3 兼容服务）。
- **缓存**：Redis，用于会话、验证码、热点目录缓存、审批待办提醒等。
- **消息队列**（可选）：RabbitMQ/Kafka，用于审批提醒、审计日志异步写入。
- **前端**：React/Vue + TypeScript，使用 Ant Design / Element Plus 构建企业风格 UI。
- **部署**：Docker 容器化，Nginx 反向代理，支持水平扩展。

## 3. 系统架构
```
┌───────────────────────────────────────────────────────┐
│                       前端 SPA                        │
│  登录/注册｜文件管理｜审批流｜权限配置｜搜索          │
└───────────────▲───────────────────▲────────────┘
                │REST API/WS          │文件直传
┌───────────────┴───────────────────┴────────────┐
│                   Spring Boot 应用               │
│  ┌─────────────┬────────────┬────────────────┐ │
│  │用户与权限域  │文件域      │协作/审批域      │ │
│  │账号、角色、   │文件元数据  │审批流、回收站、  │ │
│  │部门、空间权限 │对象存储    │共享、搜索、审计  │ │
│  └─────────────┴────────────┴────────────────┘ │
│          │JPA/Hibernate│           │消息/缓存     │
└──────────┴────────────┴───────────┴────────────┘
             │                     │
      ┌──────┴───────┐       ┌─────┴─────┐
      │ PostgresSQL   │       │ Redis     │
      └───────────────┘       └──────────┘
              │
      ┌───────┴───────┐
      │ 对象存储 MinIO │
      └───────────────┘
```

## 4. 核心领域模型
### 4.1 用户与组织
| 实体 | 关键字段 | 描述 |
| ---- | -------- | ---- |
| `User` | id, username, passwordHash, status, email, phone, gender, age, position | 支持普通/部门管理员/企业管理员角色，status 包括启用/冻结 |
| `SecurityQuestion` | userId, question, answerHash | 用于找回密码 |
| `Department` | id, name, parentId, managerId | 支持多层级结构 |
| `UserDepartment` | userId, departmentId, role | 记录成员关系与部门管理员角色 |

### 4.2 空间与文件
| 实体 | 关键字段 | 描述 |
| ---- | -------- | ---- |
| `Space` | id, ownerType (USER/DEPT/ORG), ownerId | 抽象空间概念，便于权限复用 |
| `Folder` | id, spaceId, parentId, name, shareStatus, openFlag | 支持分享与开放标记 |
| `FileEntry` | id, folderId, name, size, checksum, storageKey, uploaderId, version | 文件元数据与版本 |
| `Share` | id, folderId, targetType (USER/DEPT), targetId, permissions | 分享配置 |
| `PermissionTemplate` | id, spaceId, operations | 预设权限集合，下载/上传/修改/互看/开放等 |

### 4.3 协作与流程
| 实体 | 关键字段 | 描述 |
| ---- | -------- | ---- |
| `ApprovalRequest` | id, title, applicantId, applicantDeptId, content, status, currentApproverId, attachmentIds, createdAt | 审批主表 |
| `ApprovalStep` | id, requestId, approverId, decision, comment, decidedAt, nextApproverId | 记录审批流转 |
| `RecycleBinItem` | id, ownerId, fileEntryId, deletedAt, expireAt | 回收站记录 |
| `AuditLog` | id, userId, action, resourceId, resourceType, detail, createdAt | 操作审计 |

## 5. 功能分析与实现建议
### 5.1 用户认证
- **登录/注册**：用户名+密码+验证码（防暴力破解）。注册需企业管理员审核后激活。
- **密码找回**：校验预设安全问题，支持短信/邮箱二次验证。
- **多角色管理**：角色与空间权限映射，部门/企业管理员具备空间管理特权。

### 5.2 个人信息与安全
- 用户可更新个人信息字段；修改密码需验证旧密码；可更新安全问题。
- 所有敏感操作记录审计日志。

### 5.3 文件空间管理
- 个人空间：默认根文件夹，用户全权限。
- 他人空间：聚合分享给当前用户的文件夹列表，权限由分享者定义。
- 部门/企业空间：基于 `Space` + `PermissionTemplate` 控制，管理员可配置开放/下载/上传/互看等权限。
- 分享目录：支持对用户/多用户/部门授权，并设定上传、下载、互看、修改权限；分享标签体现在元数据。
- 权限继承：默认继承上级文件夹权限，可手动覆盖。

### 5.4 文件操作
- 上传：大文件分片，秒传校验（MD5/ETag）；支持断点续传。
- 下载：鉴权后生成临时签名 URL。
- 预览：常用格式（Office/PDF/图片/视频）使用转换或在线预览服务。
- 修改：重命名、移动、复制、删除、新建文件夹需权限校验；删除进入个人回收站。

### 5.5 搜索与索引
- 建立 `FileEntry` 的全文索引（ElasticSearch 或数据库模糊查询）。
- 支持按照名称、类型、上传者、时间、标签过滤，范围包括个人/部门/企业空间。

### 5.6 审批流
- 审批列表包含标题、申请人、部门、联系方式、附件索引等信息。
- 审批通过：可继续流转至指定下一审批人或返回申请人存档。
- 审批拒绝：状态置为驳回，附件与原文件恢复至申请人空间。
- 提醒：通过消息队列/邮件/站内信提醒待审批人员。

### 5.7 回收站
- 回收站记录文件元数据与存储引用。支持按文件/文件夹还原；支持批量清空。
- 设置自动清理策略（如 30 天）。

### 5.8 部门层级访问
- 通过部门树判定是否为上级部门账号，只有开放的目录可见。
- 审计访问行为，防止越权。

### 5.9 部门管理
- 部门管理员可导入成员（批量导入 CSV/Excel）。
- 管理公共空间、设置权限模板、审批部门内共享申请。

## 6. 模块划分
1. **auth-service**：认证授权、用户注册激活、密码重置。
2. **user-service**：个人信息、部门关系、角色管理。
3. **storage-service**：文件上传、下载、元数据管理、回收站、版本控制。
4. **sharing-service**：共享目录、权限模板、他人空间聚合。
5. **workflow-service**：审批流、消息通知。
6. **search-service**：文件搜索、索引同步。
7. **admin-portal**：企业级配置、监控、审计。

可采用单体拆模块或微服务架构，依据团队规模与部署要求决定。

## 7. 数据库设计草图
重点表关系：
```
User (1)───(N) SecurityQuestion
User (N)───(N) Department 通过 UserDepartment
Department (1)───(N) Space (type=DEPT)
Space (1)───(N) Folder ───(N) FileEntry
Folder (1)───(N) Share ───(N) ShareTarget
FileEntry (1)───(N) FileVersion
User (1)───(N) ApprovalRequest ───(N) ApprovalStep
User (1)───(N) RecycleBinItem
```

## 8. API 设计示例
- `POST /api/auth/login`：用户登录。
- `POST /api/auth/register`：注册新用户，默认冻结。
- `PUT /api/users/{id}`：更新个人信息。
- `PUT /api/users/{id}/password`：修改密码。
- `GET /api/spaces/personal`：获取个人空间根目录。
- `POST /api/files/upload`：上传文件（支持分片）。
- `GET /api/files/{id}/download`：获取下载链接。
- `POST /api/shares`：创建目录分享。
- `GET /api/search`：搜索文件。
- `POST /api/approvals`：提交审批。
- `PUT /api/approvals/{id}`：审批处理。
- `GET /api/recycle-bin`：查看回收站。
- `POST /api/departments/import`：部门管理员导入成员。

## 9. 安全与审计
- 全链路 HTTPS，敏感数据加密存储。
- 定期密码策略、强制启用 MFA（可选）。
- 操作审计日志、溯源能力、异常访问告警。

## 10. 性能与扩展
- 大文件上传采用分片 + 断点续传；后台合并异步处理。
- 使用 CDN 加速静态文件下载。
- 垂直扩展：加大计算、存储资源；水平扩展：分布式存储/服务拆分。

## 11. 项目管理建议
- 使用 CI/CD（GitHub Actions + Docker Registry）。
- 单元测试覆盖核心业务逻辑，集成测试覆盖权限/审批流程。
- 编写运维手册与灾备方案（定期备份数据库、对象存储）。

## 12. 后续迭代方向
- 集成在线协作编辑（OnlyOffice、Collabora Online）。
- 支持文件标签、收藏、版本对比。
- 移动端 App（Flutter/React Native）。
- AI 智能助手：智能归档、内容审核、风险识别。

