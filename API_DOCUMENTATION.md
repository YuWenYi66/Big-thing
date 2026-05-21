# 智能内容管理平台 - API 接口文档

## 1. 概述
本文档描述了“智能内容管理平台”的后端 RESTful API 接口。所有接口均返回统一的 JSON 格式。

**基础路径**: `/api` (根据实际配置可能省略)  
**认证方式**: Header 中携带 `Authorization: Bearer {token}`

---

## 2. 通用响应结构

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... }
}
```

---

## 3. AI 智能对话模块 (Conversation)

本模块基于 RAG（检索增强生成）技术，实现针对特定文章的智能问答。AI 严格基于文章内容回答，避免幻觉，支持多轮对话上下文维护。

### 3.1 开始新对话
开启一个基于特定文章的会话，AI 会立即生成首轮回答。
*   **URL**: `/conversation/start`
*   **Method**: `POST`
*   **Params**:
    *   `articleId` (Integer): 关联的文章 ID
    *   `question` (String): 用户提出的第一个问题
*   **Response**:
    ```json
    {
      "code": 200,
      "data": {
        "id": 1,
        "conversationId": "a1b2c3d4-xxxx-xxxx",
        "articleId": 123,
        "question": "这篇文章讲了什么？",
        "answer": "这篇文章主要讲述了...",
        "context": "文章核心内容摘要",
        "turnCount": 1,
        "isActive": 1,
        "lastQuestion": null,
        "createTime": "2026-05-21T10:30:00",
        "updateTime": "2026-05-21T10:30:00"
      }
    }
    ```

### 3.2 继续已有对话 (追问)
在同一个会话中进行多轮追问，AI 会结合上下文回答。
*   **URL**: `/conversation/ask`
*   **Method**: `POST`
*   **Params**:
    *   `conversationId` (String): 之前会话的 UUID
    *   `question` (String): 用户的新问题
*   **Response**: 返回新一轮的问答记录，`turnCount` 会自动递增。

### 3.3 获取对话历史
查看指定会话的所有聊天记录，按轮次升序排列。
*   **URL**: `/conversation/history/{conversationId}`
*   **Method**: `GET`
*   **Response**: 返回对话历史列表 `List<Conversation>`。

### 3.4 结束对话
标记会话为已结束状态，停止上下文累积。
*   **URL**: `/conversation/end/{conversationId}`
*   **Method**: `POST`

---

## 4. 文章管理模块 (Article)

### 4.1 发布文章 (含 AI 自动处理)
*   **URL**: `/article`
*   **Method**: `POST`
*   **说明**: 提交文章后，后端将**异步**触发以下 AI 任务：
    1.  **自动打标**: 分析文章分类与标签。
    2.  **智能摘要**: 生成文章摘要并存入 `summary` 字段。
    3.  **质量检测**: 计算质量分并检测内容安全性。

### 4.2 获取文章详情
*   **URL**: `/article/{id}`
*   **Method**: `GET`
*   **Response**: 包含文章完整信息，包括 AI 生成的 `summary`（摘要）、`qualityScore`（质量分）等。

### 4.3 文章列表查询
*   **URL**: `/article/list`
*   **Method**: `GET`
*   **Params**: `pageNum`, `pageSize`, `categoryId` (可选), `state` (可选)
*   **Response**: 分页数据，每条记录包含作者名、分类名及 AI 摘要。

---

## 5. 其他模块

### 5.1 用户模块 (User)
*   `POST /user/register`: 用户注册
*   `POST /user/login`: 用户登录，获取 JWT Token

### 5.2 分类模块 (Category)
*   `GET /category/list`: 获取分类列表

### 5.3 评论模块 (Comment)
*   `POST /comment`: 发表评论
*   `GET /comment/list/{articleId}`: 获取文章评论列表（树形结构）

---

## 💡 前端开发建议

1.  **Markdown 渲染**: AI 返回的 `answer` 和 `summary` 字段可能包含 Markdown 语法，建议使用 `marked.js` 或 `markdown-it` 进行渲染。
2.  **会话状态管理**: 前端需维护当前页面的 `currentConversationId`。若为空则调用 `/start`，否则调用 `/ask`。
3.  **加载反馈**: 由于 AI 生成通常需要 2-5 秒，建议在请求期间显示“AI 正在思考...”的 Loading 动画。
4.  **错误处理**: 当 AI 服务不可用时，接口可能会返回特定的错误码，请做好降级处理（如提示“AI 服务繁忙”）。
