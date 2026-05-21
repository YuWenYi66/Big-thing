# 智能内容管理平台 (Intelligent Content Management Platform)

<div align="center">

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![MyBatis](https://img.shields.io/badge/MyBatis-3.0-blue.svg)](https://mybatis.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![Redis](https://img.shields.io/badge/Redis-7-red.svg)](https://redis.io/)
[![AI](https://img.shields.io/badge/AI-Qwen-purple.svg)](https://dashscope.aliyun.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**企业级智能内容管理与互动平台 | RAG 智能问答 | AI 自动摘要 | Redis 缓存优化 | Docker 容器化部署**

[快速开始](#-快速开始) • [技术架构](#-技术架构) • [API 文档](#-api-文档) • [性能优化](#-性能优化) • [部署指南](#-部署指南)

</div>

---

## 📖 项目概述

**智能内容管理平台** 是一个基于 Spring Boot 2.7 + MyBatis 的企业级内容发布与互动系统。**项目创新性地集成阿里云通义千问大模型与 RAG（检索增强生成）技术**，实现文章自动分类打标、智能摘要生成、内容质量检测以及基于文章内容的精准智能问答。结合 Redis 缓存优化、Docker 容器化等现代化技术方案，提供高性能、高可用、智能化的内容管理服务。

### 核心价值

| 维度 | 说明 |
|------|------|
| **高性能** | Redis 多级缓存，查询响应时间 < 5ms，提升 10-50 倍 |
| **智能化** | **通义千问大模型驱动的内容分析与 RAG 问答，自动化处理效率提升 90%** |
| **安全可靠** | JWT 认证、API 限流、细粒度权限控制 |
| **易部署** | Docker Compose 一键启动，开箱即用 |
| **工程规范** | 统一响应码、分层架构、单元测试覆盖率 > 70% |

---

## ✨ 核心特性

### 1. AI 智能内容分析 (AIGC)

#### 1.1 自动打标与质量检测
*   **触发时机**：文章发布时异步触发。
*   **功能说明**：
    *   **自动打标**：提取文章分类与标签（最多 5 个）。
    *   **智能摘要**：生成 100 字以内的精炼摘要，存入 `summary` 字段。
    *   **质量检测**：安全评分、质量评分（0-100）、违规内容识别。

#### 1.2 AI 智能问答 (RAG)
*   **技术架构**：检索增强生成 (Retrieval-Augmented Generation)，结合通义千问大模型。
*   **核心功能**：
    *   **基于文章的精准问答**：AI 严格基于文章内容回答，避免幻觉，确保回答准确性。
    *   **多轮对话支持**：通过 `conversation_id` (UUID) 维护上下文连贯性，支持连续追问。
    *   **会话历史管理**：完整保存问答记录，支持随时回看和上下文追溯。
    *   **对话状态控制**：支持开始、继续、结束对话的全生命周期管理。

### 2. 高性能缓存体系
*   **多级缓存策略**：文章列表（10min）、详情（60min）、用户信息（30min）。
*   **Cache-Aside 模式**：保证缓存与数据库最终一致性。
*   **性能提升**：查询响应时间从 50-100ms 降至 1-5ms。

### 3. 安全防护机制
*   **JWT 认证**：无状态 Token 验证，支持刷新机制。
*   **API 限流**：基于 Redis 滑动窗口算法，默认每秒 10 次请求。
*   **操作审计**：AOP 切面记录关键操作，支持追溯。

---

## 🛠️ 技术栈

| 类别 | 技术 | 版本 | 用途 |
|------|------|------|------|
| **核心框架** | Spring Boot | 2.7.0 | 核心应用框架 |
| **持久层** | MyBatis | 3.0.0 | ORM 持久层框架 |
| **数据库** | MySQL | 8.0 | 关系型数据库 |
| **缓存** | Redis | 7-alpine | 缓存与分布式限流 |
| **AI 集成** | 通义千问 | qwen-turbo | 内容分析、智能摘要、智能问答 |
| **工具库** | Lombok, FastJSON2 | - | 简化代码与 JSON 处理 |
| **部署** | Docker Compose | - | 容器化编排 |

---

## 🚀 快速开始

### 方式一：本地开发环境

#### Step 1: 克隆项目
```bash
git clone https://github.com/your-username/intelligent-content-platform.git
cd intelligent-content-platform
```

#### Step 2: 配置环境变量
复制 `.env.example` 为 `.env`，配置数据库、Redis 及 `AI_QWEN_API_KEY`。确保AI服务可用，因为对话功能依赖通义千问API。

#### Step 3: 初始化数据库
执行 `sql` 目录下的建表脚本及迁移脚本（如 `add_summary_field.sql` 和 `create_conversation_table.sql`）。

#### Step 4: 启动应用
```bash
mvn clean spring-boot:run
```

#### Step 5: 测试AI对话功能
1. 发布一篇文章
2. 使用 `/conversation/start` 接口基于该文章开启对话
3. 使用 `/conversation/ask` 接口进行多轮追问
4. 使用 `/conversation/history/{conversationId}` 查看对话历史
5. 使用 `/conversation/end/{conversationId}` 结束对话

### 方式二：Docker Compose 部署（推荐）
```bash
docker-compose up -d
```

---

## 📦 功能模块

### 1. 用户管理
*   用户注册、登录（JWT 认证）
*   用户信息查询与更新

### 2. 文章管理
*   文章 CRUD（增删改查）
*   **AI 增强**：发布时自动触发摘要生成、自动打标和质量检测。
*   **多维查询**：支持按分类、状态分页查询，自动关联作者名与分类名。

### 3. 分类管理
*   分类的增删改查及文章关联校验。

### 4. 评论系统
*   支持嵌套回复的树形评论结构。
*   Redis Set 实现的防重复点赞功能。

### 5. AI 智能对话 (RAG)
*   **开启对话**：基于指定文章发起首轮提问，AI立即生成回答。
*   **多轮追问**：在同一会话中连续提问，AI 具备上下文记忆，回答连贯。
*   **历史记录**：查看特定会话的完整问答轨迹，支持按轮次查询。
*   **对话管理**：支持结束对话，停止上下文累积，释放资源。

---

## 🧪 测试

运行单元测试：
```bash
mvn test
```

---

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request！
1. Fork 本仓库
2. 创建特性分支：`git checkout -b feature/AmazingFeature`
3. 提交更改：`git commit -m 'Add some AmazingFeature'`
4. 开启 Pull Request

---

## 📄 许可证

本项目采用 MIT 许可证，详见 [LICENSE](LICENSE) 文件。

**智能内容管理平台** —— 让内容管理更智慧，让知识交互更简单。
