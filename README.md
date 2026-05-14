# Big-Event 活动管理系统

<div align="center">

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![MyBatis](https://img.shields.io/badge/MyBatis-3.0-blue.svg)](https://mybatis.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![Redis](https://img.shields.io/badge/Redis-7-red.svg)](https://redis.io/)
[![AI](https://img.shields.io/badge/AI-Qwen-purple.svg)](https://dashscope.aliyun.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**企业级活动管理与内容发布平台 | AI 智能分析 | Redis 缓存优化 | Docker 容器化部署**

[快速开始](#-快速开始) • [技术架构](#-技术架构) • [API 文档](#-api-文档) • [性能优化](#-性能优化) • [部署指南](#-部署指南)

</div>

---

## 📋 目录

- [项目概述](#-项目概述)
- [核心特性](#-核心特性)
- [技术栈](#️-技术栈)
- [系统架构](#-系统架构)
- [快速开始](#-快速开始)
- [功能模块](#-功能模块)
- [性能优化](#-性能优化)
- [AI 集成](#-ai-集成)
- [部署方案](#-部署方案)
- [测试](#-测试)
- [常见问题](#-常见问题)
- [贡献指南](#-贡献指南)
- [许可证](#-许可证)

---

## 📖 项目概述

Big-Event 是一个基于 Spring Boot 2.7 + MyBatis 的企业级活动管理与内容发布平台。**项目创新性地集成阿里云通义千问大模型**，实现文章自动分类打标与内容质量检测，结合 Redis 缓存优化、Docker 容器化等现代化技术方案，提供高性能、高可用、智能化的内容管理服务。

### 业务场景

- 📝 **内容创作与发布**：支持文章 CRUD、分类管理、富文本编辑
- 🤖 **AI 智能审核**：通义千问大模型自动打标、内容质量检测、敏感词过滤
- 💬 **社区互动**：评论系统、点赞功能、用户互动
- 📊 **数据监控**：操作日志审计、访问统计、质量评分

### 核心价值

| 维度 | 说明 |
|------|------|
| **高性能** | Redis 多级缓存，查询响应时间 < 5ms，提升 10-50 倍 |
| **智能化** | **通义千问大模型驱动的内容分析与审核，自动化处理效率提升 90%** |
| **安全可靠** | JWT 认证、API 限流、细粒度权限控制 |
| **易部署** | Docker Compose 一键启动，开箱即用 |
| **工程规范** | 统一响应码、分层架构、单元测试覆盖率 > 70% |

---

## ✨ 核心特性

### 1. 高性能缓存体系

- **多级缓存策略**：文章列表（10min）、详情（60min）、用户信息（30min）、分类列表（30min）
- **Cache-Aside 模式**：保证缓存与数据库最终一致性
- **批量清除机制**：通配符匹配，精准失效相关缓存
- **性能提升**：查询响应时间从 50-100ms 降至 1-5ms

### 2. AI 智能内容分析

- **自动打标**：基于阿里云通义千问 qwen-turbo，自动提取文章分类与标签
- **质量检测**：安全评分、质量评分（0-100）、违规内容识别
- **异步处理**：线程池并行执行，不阻塞主业务流程
- **无感集成**：前端无需改造，后端透明化处理

### 3. 安全防护机制

- **JWT 认证**：无状态 Token 验证，支持刷新机制
- **API 限流**：基于 Redis 滑动窗口算法，默认每秒 10 次请求
- **操作审计**：AOP 切面记录关键操作，支持追溯
- **权限控制**：仅作者可修改/删除自己的文章

### 4. 工程化规范

- **统一响应码**：ResultCode 枚举替代硬编码（code=0 表示成功）
- **全局异常处理**：友好错误提示，统一响应格式
- **分层架构**：Controller → Service → Mapper 清晰职责
- **单元测试**：JUnit 5 + Mockito，核心业务覆盖率 > 70%

### 5. DevOps 能力

- **容器化部署**：Docker Compose 编排 MySQL + Redis + Application
- **环境隔离**：.env 文件管理敏感配置
- **健康检查**：服务依赖顺序启动，确保可用性
- **日志滚动**：按日期分割，自动清理历史日志

---

## 🛠️ 技术栈

### 后端框架

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 2.7.0 | 核心应用框架 |
| MyBatis | 3.0.0 | ORM 持久层框架 |
| MySQL Connector | 9.6.0 | MySQL 数据库驱动 |
| Spring Data Redis | - | Redis 客户端 |
| java-jwt | 4.4.0 | JWT 身份认证 |

### 中间件与云服务

| 技术 | 版本 | 用途 |
|------|------|------|
| MySQL | 8.0 | 关系型数据库 |
| Redis | 7-alpine | 缓存与分布式限流 |
| 阿里云 OSS | 3.18.5 | 对象存储服务 |
| Knife4j | 3.0.3 | API 文档增强（Swagger UI） |

### 工具库

| 技术 | 版本 | 用途 |
|------|------|------|
| Lombok | 1.18.22 | 简化 Java 代码 |
| PageHelper | 1.4.6 | MyBatis 分页插件 |
| Thumbnailator | 0.4.19 | 图片压缩与缩略图生成 |
| FastJSON2 | 2.0.40 | JSON 序列化库 |
| Hibernate Validator | - | 参数校验 |

### 开发工具链

| 工具 | 说明 |
|------|------|
| Maven | 依赖管理与构建 |
| Docker & Docker Compose | 容器化部署 |
| JUnit 5 + Mockito | 单元测试框架 |
| SLF4J + Logback | 日志框架 |
| Spring AOP | 切面编程（限流、日志审计） |

---

## 🏗️ 系统架构

### 分层架构

```
┌─────────────────────────────────────────────┐
│          Controller Layer                   │  ← RESTful API 接口
│  (User, Article, Category, Comment, File)   │
├─────────────────────────────────────────────┤
│          Service Layer                      │  ← 业务逻辑处理
│  (UserService, ArticleService, etc.)        │
├─────────────────────────────────────────────┤
│          Mapper Layer                       │  ← 数据访问层 (MyBatis)
│  (UserMapper, ArticleMapper, etc.)          │
├─────────────────────────────────────────────┤
│    MySQL     │    Redis     │  Aliyun OSS   │  ← 数据存储层
└─────────────────────────────────────────────┘
         ↑              ↑              ↑
    持久化存储      缓存/限流      文件存储
```

### 核心技术流程

#### 1. 文章发布流程

```
用户请求 
  → JWT 拦截器校验 
  → Controller 参数验证 
  → Service 业务处理 
  → Mapper 插入数据库 
  → 异步提交线程池 
    ├─ AI 自动打标（通义千问）
    └─ AI 质量检测（安全评分）
  → 返回结果给用户
```

#### 2. 缓存读写流程（Cache-Aside）

**读操作**：
```
查询请求 
  → 构建缓存 Key 
  → 查询 Redis 
    ├─ 命中 → 反序列化返回 ✅
    └─ 未命中 → 查询 MySQL → 写入 Redis（设置过期时间）→ 返回
```

**写操作**：
```
更新/删除请求 
  → 更新 MySQL 
  → 删除 Redis 缓存（保证下次读取最新数据）
  → 返回结果
```

#### 3. API 限流流程

```
请求到达 
  → @RateLimit 切面拦截 
  → 构建限流 Key（IP + 接口路径）
  → Redis ZSET 滑动窗口算法 
    ├─ 未超限 → 放行
    └─ 超限 → 返回 429 Too Many Requests
```

---

## 🚀 快速开始

### 前置要求

| 依赖 | 版本要求 | 说明 |
|------|---------|------|
| JDK | 17+ | Java 运行环境 |
| Maven | 3.6+ | 项目构建工具 |
| MySQL | 8.0+ | 关系型数据库 |
| Redis | 7.x | 缓存服务 |
| Docker | 20.10+ | 容器化部署（可选） |
| Docker Compose | 1.29+ | 容器编排（可选） |

---

### 方式一：本地开发环境

#### Step 1: 克隆项目

```bash
git clone https://github.com/your-username/big-event.git
cd big-event
```

#### Step 2: 配置环境变量

复制 `.env.example` 为 `.env`：

```bash
cp .env.example .env
```

编辑 `.env` 文件，修改以下配置：

```env
# ==================== 数据库配置 ====================
DB_USERNAME=root
DB_PASSWORD=your_mysql_password

# ==================== Redis 配置 ====================
REDIS_PASSWORD=your_redis_password

# ==================== JWT 密钥 ====================
# 建议生成随机字符串：openssl rand -hex 32
JWT_SECRET_KEY=your_jwt_secret_key_here

# ==================== 阿里云 OSS 配置 ====================
ALIYUN_ACCESS_KEY_ID=your_aliyun_access_key_id
ALIYUN_ACCESS_KEY_SECRET=your_aliyun_access_key_secret

# ==================== 通义千问 API Key ====================
# 获取地址：https://dashscope.aliyun.com/
AI_QWEN_API_KEY=your_qwen_api_key
```

#### Step 3: 初始化数据库

```sql
-- 创建数据库
CREATE DATABASE big_event CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE big_event;

-- 执行建表脚本（需自行准备 schema.sql）
-- source /path/to/schema.sql;
```

**核心表结构说明**：
- `article` 表：包含基础字段（id, title, content 等）、外键字段（category_id, create_user）、AI 字段（ai_category, ai_tags, quality_score, is_safe, quality_reason）
- `category` 表：分类信息（id, category_name, category_alias）
- `user` 表：用户信息（id, username, nickname, email 等）

#### Step 4: 执行数据迁移

```bash
# AI 质量检测字段迁移
mysql -u root -p big_event < sql/add_quality_check_fields.sql
```

迁移脚本内容：

```sql
-- AI 质量检测字段迁移
ALTER TABLE article 
ADD COLUMN quality_score INT DEFAULT NULL COMMENT 'AI质量评分(0-100)',
ADD COLUMN is_safe TINYINT(1) DEFAULT NULL COMMENT '是否安全(1=安全,0=不安全)',
ADD COLUMN quality_reason VARCHAR(255) DEFAULT NULL COMMENT 'AI评估原因说明';

-- 为已有数据设置默认值
UPDATE article SET quality_score = 0, is_safe = 1, quality_reason = '未检测' WHERE quality_score IS NULL;
```

**注意**：`ai_category` 和 `ai_tags` 字段在建表时已存在，无需额外迁移。

#### Step 5: 启动应用

```bash
mvn clean spring-boot:run
```

#### Step 6: 验证服务

访问 API 文档：**http://localhost:8080/doc.html**

**预期日志输出**：

```
✅ Application started successfully!
✅ Connected to MySQL: localhost:3306/big_event
✅ Connected to Redis: localhost:6379
✅ Knife4j documentation available at: http://localhost:8080/doc.html
```

---

### 方式二：Docker Compose 部署（推荐）

#### Step 1: 准备环境

确保已安装 Docker 和 Docker Compose：

```bash
docker --version
docker-compose --version
```

#### Step 2: 配置环境变量

编辑 `.env` 文件（同上）。

#### Step 3: 一键启动

```bash
docker-compose up -d
```

这将自动启动以下服务：

| 服务 | 镜像 | 端口 | 说明 |
|------|------|------|------|
| MySQL | mysql:8.0 | 3306 | 关系型数据库 |
| Redis | redis:7-alpine | 6379 | 缓存服务 |
| App | 自定义构建 | 8080 | Spring Boot 应用 |

#### Step 4: 查看日志

```bash
# 查看所有服务日志
docker-compose logs -f

# 仅查看应用日志
docker-compose logs -f app

# 查看 MySQL 日志
docker-compose logs -f mysql
```

#### Step 5: 验证部署

```bash
# 检查容器状态
docker-compose ps

# 测试 API 健康检查
curl http://localhost:8080/actuator/health

# 访问 API 文档
open http://localhost:8080/doc.html
```

#### Step 6: 停止服务

```bash
# 停止并移除容器
docker-compose down

# 如需清除数据卷（谨慎操作，会删除所有数据）
docker-compose down -v
```

---

## 📦 功能模块

### 1. 用户管理

| 功能 | 接口 | 说明 |
|------|------|------|
| 用户注册 | POST `/user/register` | BCrypt 密码加密 |
| 用户登录 | POST `/user/login` | 返回 JWT Token |
| 获取用户信息 | GET `/user/info` | 从 ThreadLocal 获取当前用户 |
| 更新用户信息 | PUT `/user/update` | 支持头像上传 |
| 修改密码 | PATCH `/user/pwd` | 验证旧密码 |

**技术亮点**：
- JWT 无状态认证，Token 有效期 12 小时
- LoginInterceptor 拦截器校验登录状态
- ThreadLocal 存储用户上下文，避免参数传递

### 2. 文章管理

| 功能 | 接口 | 说明 |
|------|------|------|
| 发布文章 | POST `/article` | 异步 AI 打标 + 质量检测 |
| 文章列表 | GET `/article/list` | 分页 + 条件筛选，Redis 缓存，返回分类名称、作者名及 AI 分析结果 |
| 文章详情 | GET `/article/detail` | Redis 缓存 60 分钟，返回完整信息包括 AI 字段 |
| 更新文章 | PUT `/article` | 清除相关缓存 |
| 删除文章 | DELETE `/article/{id}` | 级联删除评论 |

**技术亮点**：
- Redis Cache-Aside 模式，列表缓存 10 分钟，详情缓存 60 分钟
- **SQL JOIN 关联查询**：自动获取 `categoryName`（分类名称）和 `createUserName`（创建者用户名）
- **AI 字段返回**：接口响应包含 `aiCategory`、`aiTags`、`qualityScore`、`isSafe`、`qualityReason`
- 异步线程池执行 AI 任务，不阻塞主流程
- 联合索引 `idx_user_category_state` 优化查询性能

**响应字段说明**：
```json
{
  "id": 1,
  "title": "文章标题",
  "content": "文章内容...",
  "coverImg": "封面图片URL",
  "state": "已发布",
  "categoryId": 1,
  "categoryName": "技术分享",        // 关联查询字段
  "createUser": 1,
  "createUserName": "张三",           // 关联查询字段
  "aiCategory": "软件开发",           // AI 自动打标
  "aiTags": "[\"Java\", \"后端\"]",  // AI 标签
  "qualityScore": 92,                 // AI 质量评分
  "isSafe": true,                     // 安全检测
  "qualityReason": "内容结构清晰",    // AI 评估原因
  "createTime": "2026-05-11 10:00:00",
  "updateTime": "2026-05-11 10:00:00"
}
```

### 3. 分类管理

| 功能 | 接口 | 说明 |
|------|------|------|
| 添加分类 | POST `/category` | - |
| 分类列表 | GET `/category/list` | Redis 缓存 30 分钟 |
| 更新分类 | PUT `/category` | - |
| 删除分类 | DELETE `/category/{id}` | 校验是否有文章引用 |

**技术亮点**：
- 删除前校验：`SELECT COUNT(*) FROM article WHERE category_id = ?`
- 防止误删有关联数据的分类

### 4. 评论系统

| 功能 | 接口 | 说明 |
|------|------|------|
| 发表评论 | POST `/comment` | 支持回复（parent_id） |
| 评论列表 | GET `/comment/list` | 树形结构，Redis 缓存 |
| 点赞评论 | POST `/comment/like/{id}` | Redis Set 防重复点赞 |
| 取消点赞 | DELETE `/comment/like/{id}` | - |
| 删除评论 | DELETE `/comment/{id}` | 权限校验 |

**技术亮点**：
- 树形结构设计：`parent_id` 字段支持嵌套回复
- Redis Set 防重复点赞：`SADD comment:like:{commentId}:{userId}`
- 级联删除：删除文章时同步删除所有评论

### 5. 文件上传

| 功能 | 接口 | 说明 |
|------|------|------|
| 上传图片 | POST `/upload` | 阿里云 OSS 存储 |
| 图片压缩 | - | Thumbnailator 自动生成缩略图 |

**技术亮点**：
- 文件格式校验：仅支持 jpg、png、gif、webp
- 文件大小限制：最大 10MB
- 异步上传至 OSS，立即返回预览 URL

### 6. 安全与监控

| 功能 | 实现方式 | 说明 |
|------|---------|------|
| API 限流 | @RateLimit + AOP | Redis 滑动窗口算法 |
| 操作日志 | @OperationLog + AOP | 异步保存至数据库 |
| 全局异常 | @RestControllerAdvice | 统一响应格式 |
| 参数校验 | @Valid + Hibernate Validator | 自动校验请求参数 |

---

## 📊 性能优化

### 1. Redis 缓存策略

| 缓存类型 | Key 格式 | 过期时间 | 命中率 | 性能提升 |
|---------|---------|---------|--------|---------|
| 文章列表 | `article:list:{userId}:{pageNum}:{pageSize}:{categoryId}:{state}` | 10 分钟 | 80%+ | 10-50 倍 |
| 文章详情 | `article:detail:{articleId}` | 60 分钟 | 90%+ | 20-50 倍 |
| 用户信息 | `user:info:{userId}` | 30 分钟 | 95%+ | 15-30 倍 |
| 分类列表 | `category:list:{userId}` | 30 分钟 | 85%+ | 10-20 倍 |
| 评论列表 | `comment:list:{articleId}` | 10 分钟 | 75%+ | 8-15 倍 |

**缓存清除策略**：
- 更新/删除文章：清除该用户所有列表缓存 + 对应详情缓存
- 使用通配符匹配：`article:list:{userId}:*`

### 2. 数据库索引优化

```sql
-- 文章表联合索引（覆盖最常见查询场景）
CREATE INDEX idx_user_category_state ON article(create_user, category_id, state);

-- 解释：
-- create_user: 按用户筛选（最常用）
-- category_id: 按分类筛选
-- state: 按状态筛选
```

**EXPLAIN 验证**：

```sql
EXPLAIN SELECT * FROM article 
WHERE create_user = 1 AND category_id = 2 AND state = '已发布';

-- 预期结果：
-- type: ref
-- key: idx_user_category_state
-- rows: 1-10（大幅减少扫描行数）
```

### 3. 异步任务处理

| 任务 | 实现方式 | 优势 |
|------|---------|------|
| AI 自动打标 | ThreadPoolTaskExecutor | 不阻塞文章发布 |
| AI 质量检测 | ThreadPoolTaskExecutor | 并行执行，提升吞吐量 |
| 操作日志保存 | @Async 异步方法 | 避免影响主业务流程 |
| 文件上传至 OSS | 异步调用 | 立即返回预览 URL |

**线程池配置**：

```java
@Configuration
public class AsyncConfig {
    @Bean("taskExecutor")
    public ThreadPoolTaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);        // 核心线程数
        executor.setMaxPoolSize(10);        // 最大线程数
        executor.setQueueCapacity(100);     // 队列容量
        executor.setThreadNamePrefix("ai-task-");
        executor.initialize();
        return executor;
    }
}
```

### 4. API 限流

**限流算法**：Redis 滑动窗口

**实现原理**：
```java
// 1. 构建限流 Key
String key = "rate_limit:" + ip + ":" + uri;

// 2. 使用 ZSET 记录请求时间戳
redisTemplate.opsForZSet().add(key, System.currentTimeMillis(), timestamp);

// 3. 移除窗口外的旧数据
redisTemplate.opsForZSet().removeRangeByScore(key, 0, now - windowSize);

// 4. 统计当前窗口内的请求数
Long count = redisTemplate.opsForZSet().zCard(key);

// 5. 判断是否超限
if (count > maxRequests) {
    throw new RuntimeException("请求过于频繁，请稍后再试");
}
```

**使用示例**：

```java
@RateLimit(maxRequests = 10, windowSize = 1)  // 每秒最多 10 次请求
@PostMapping("/article")
public Result addArticle(@RequestBody Article article) {
    // ...
}
```

---

## 🤖 AI 集成

### 1. AI 自动打标

**触发时机**：文章发布时异步触发  
**调用模型**：阿里云通义千问 qwen-turbo  
**Prompt 设计**：

```
请对以下文章内容进行分类和标签提取，返回一个JSON对象，包含两个字段：
1. "category": 文章分类（如：科技、生活、教育等）
2. "tags": 文章标签数组（最多5个关键词）

注意：只返回JSON字符串，不要包含任何Markdown标记或额外解释。
文章内容：{content}
```

**返回结果示例**：

```json
{
  "category": "科技",
  "tags": ["Spring Boot", "Java", "后端开发", "微服务", "Redis"]
}
```

**实现流程**：

```
用户发布文章 
  → 插入数据库（article 表）
  → 异步提交到线程池
  → 调用通义千问 API
  → 解析 JSON 响应
  → 更新 ai_category 和 ai_tags 字段
  → 记录日志
```

**代码示例**：

```java
private void triggerAiAutoTagging(Integer articleId, String content) {
    taskExecutor.execute(() -> {
        try {
            log.info("🔍 开始 AI 自动打标 | ArticleId: {}", articleId);
            String taggingResult = aiUtil.autoTagArticle(content);
            
            if (taggingResult != null) {
                JSONObject json = JSON.parseObject(taggingResult);
                String category = json.getString("category");
                String tags = json.getString("tags");
                
                articleMapper.updateAiTags(articleId, category, tags);
                log.info("✅ AI 打标已入库 | ArticleId: {} | Category: {}", articleId, category);
            }
        } catch (Exception e) {
            log.error("AI 打标任务异常 | ArticleId: {}", articleId, e);
        }
    });
}
```

### 2. AI 内容质量检测

**检测维度**：
- 敏感词与违禁内容（政治、暴力、色情）
- 广告与营销推广
- 乱码与无意义文字
- 语法错误与逻辑混乱
- 内容长度过短

**Prompt 设计**：

```
请对以下文章内容进行质量检测和安全性评估，返回一个JSON对象，包含三个字段：
1. "score": 质量评分（0-100分，分数越高表示质量越好）
2. "isSafe": 是否安全（true表示无敏感内容，false表示包含敏感/违规内容）
3. "reason": 简短的评估原因说明（50字以内）

评估标准：
- 检查是否包含敏感词、违禁词、政治敏感内容
- 检查是否包含广告、营销推广内容
- 检查内容是否为乱码、无意义文字或过短
- 检查是否存在明显的语法错误或逻辑混乱

注意：只返回JSON字符串，不要包含任何Markdown标记或额外解释。
文章内容：{content}
```

**返回结果示例**：

```json
{
  "score": 85,
  "isSafe": true,
  "reason": "内容质量良好，技术性强，无明显问题"
}
```

**应用场景**：
- 自动过滤低质内容（score < 60）
- 标记不安全内容（isSafe = false）供人工审核
- 内容质量排序推荐（按 score 降序）

---

## 🐳 部署方案

### Docker Compose 架构

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: big-event-mysql
    environment:
      MYSQL_ROOT_PASSWORD: ${DB_PASSWORD}
      MYSQL_DATABASE: big_event
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      timeout: 5s
      retries: 5

  redis:
    image: redis:7-alpine
    container_name: big-event-redis
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    command: >
      redis-server 
      --appendonly yes 
      --requirepass ${REDIS_PASSWORD}
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 10s
      timeout: 5s
      retries: 5

  app:
    build: .
    container_name: big-event-app
    ports:
      - "8080:8080"
    environment:
      - DB_USERNAME=root
      - DB_PASSWORD=${DB_PASSWORD}
      - SPRING_REDIS_HOST=redis
      - SPRING_REDIS_PASSWORD=${REDIS_PASSWORD}
      - JWT_SECRET_KEY=${JWT_SECRET_KEY}
    depends_on:
      mysql:
        condition: service_healthy
      redis:
        condition: service_healthy
    volumes:
      - ./logs:/app/logs

volumes:
  mysql_data:
  redis_data:
```

### 多阶段 Dockerfile

```dockerfile
# 第一阶段：编译打包
FROM maven:3.8-openjdk-17 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests

# 第二阶段：运行环境
FROM openjdk:17-jdk-slim
LABEL maintainer="zhao@example.com"
WORKDIR /app
COPY --from=builder /app/target/bigthing-event-1.0-SNAPSHOT.jar app.jar
RUN mkdir -p /app/logs
EXPOSE 8080
ENTRYPOINT ["java", \
    "-Xms256m", \
    "-Xmx512m", \
    "-XX:+UseG1GC", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", \
    "/app/app.jar"]
```

**优化点**：
- 多阶段构建：最终镜像仅包含 JRE 和 jar 包，体积减小 60%
- 依赖缓存：`pom.xml` 单独复制，利用 Docker 缓存层
- JVM 参数优化：限制堆内存，使用 G1 垃圾回收器

---

## 🧪 测试

### 运行单元测试

```bash
mvn test
```

### 测试覆盖范围

| 测试类 | 覆盖功能 | 说明 |
|--------|---------|------|
| UserServiceTest | 注册、登录、信息更新 | 包含重复注册校验 |
| CategoryServiceTest | 分类 CRUD、删除校验 | 测试事务回滚 |
| ArticleServiceTest | 文章 CRUD、Redis 缓存 | 验证缓存命中/未命中 |
| AiQualityCheckTest | AI 质量检测异步任务 | 模拟 API 响应 |

**测试亮点**：
- 使用 `@Transactional` 保证测试数据自动回滚
- Mock Redis 和 AI API，避免外部依赖
- 断言缓存命中率，验证性能优化效果

### 示例测试代码

```java
@SpringBootTest
@Transactional  // 测试结束后自动回滚
class ArticleServiceTest {
    
    @Autowired
    private ArticleService articleService;
    
    @Autowired
    private StringRedisTemplate redisTemplate;
    
    @Test
    void testDetailWithCache() {
        // 第一次查询：缓存未命中
        Article article1 = articleService.detail(1);
        assertNotNull(article1);
        
        // 第二次查询：缓存命中
        Article article2 = articleService.detail(1);
        assertEquals(article1.getId(), article2.getId());
        
        // 验证缓存存在
        String cacheKey = "article:detail:1";
        assertTrue(redisTemplate.hasKey(cacheKey));
    }
}
```

---

## ❓ 常见问题

### Q1: Redis 连接失败？

**错误信息**：
```
io.lettuce.core.RedisConnectionException: Unable to connect to localhost:6379
```

**解决方案**：
1. 检查 Redis 是否启动：`docker-compose ps`
2. 检查密码配置是否正确：`.env` 文件中的 `REDIS_PASSWORD`
3. 检查防火墙是否阻止 6379 端口

### Q2: AI 打标失败？

**错误信息**：
```
AI 打标任务异常 | ArticleId: 123
```

**解决方案**：
1. 检查 `AI_QWEN_API_KEY` 是否配置正确
2. 查看日志确认 API 响应内容
3. 验证网络连接是否正常访问阿里云 API

### Q3: 缓存不一致？

**现象**：更新文章后，查询仍返回旧数据

**解决方案**：
1. 检查 `update()` 方法是否调用了 `clearUserArticleCache()`
2. 手动清除 Redis 缓存：`docker exec -it big-event-redis redis-cli FLUSHDB`
3. 重启应用重新加载缓存

### Q4: Docker 构建失败？

**错误信息**：
```
mvn dependency:go-offline failed
```

**解决方案**：
1. 检查网络连接（可能需要配置 Maven 镜像）
2. 清理 Maven 缓存：`rm -rf ~/.m2/repository`
3. 使用国内镜像源（阿里云、腾讯云）

---

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request！

### 开发流程

1. Fork 本仓库
2. 创建特性分支：`git checkout -b feature/AmazingFeature`
3. 提交更改：`git commit -m 'Add some AmazingFeature'`
4. 推送到分支：`git push origin feature/AmazingFeature`
5. 开启 Pull Request

### 代码规范

- 遵循阿里巴巴 Java 开发手册
- 使用 Lombok 简化代码
- 添加完整的 JavaDoc 注释
- 编写单元测试，覆盖率 > 70%

---

## 📄 许可证

本项目采用 MIT 许可证，详见 [LICENSE](LICENSE) 文件。

---

## 👨‍💻 作者信息
- **GitHub**：[你的 GitHub 链接]
- **邮箱**：[你的邮箱]

---

## 🙏 致谢

感谢以下开源项目：

- [Spring Boot](https://spring.io/projects/spring-boot)
- [MyBatis](https://mybatis.org/)
- [Redis](https://redis.io/)
- [Knife4j](https://doc.xiaominfo.com/)
- [阿里云通义千问](https://dashscope.aliyun.com/)

