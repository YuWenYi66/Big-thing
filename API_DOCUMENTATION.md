# Big-thing-A 接口文档

## 1. 说明
- **基础路径**: `/api` (根据实际部署配置可能有所不同)
- **认证方式**: JWT Token。除注册、登录外，所有接口均需在请求头中携带 `Authorization: <token>`。
- **统一响应格式**:
  ```json
  {
    "code": 0,        // 业务状态码：0成功，1或其他为失败
    "message": "操作成功", // 提示信息
    "data": {}        // 响应数据
  }
  ```

---

## 2. 用户模块 (/user)

### 2.1 用户注册
- **请求路径**: `/user/register`
- **请求方式**: `POST`
- **接口描述**: 新用户注册，包含限流保护（60秒内最多3次）。
- **请求参数**:
    - **格式**: `application/x-www-form-urlencoded` 或 `application/json`
    - **说明**:
        | 参数名 | 类型 | 必填 | 说明 |
        | :--- | :--- | :--- | :--- |
        | username | String | 是 | 用户名(2-15位非空白字符) |
        | password | String | 是 | 密码(6-15位非空白字符) |
    - **样例**:
      ```json
      {
        "username": "zhangsan",
        "password": "123456"
      }
      ```
- **响应数据**:
    - **类型**: `Result<Void>`
    - **说明**: 成功时 data 为 null。
    - **样例**:
      ```json
      {
        "code": 0,
        "message": "操作成功",
        "data": null
      }
      ```

### 2.2 用户登录
- **请求路径**: `/user/login`
- **请求方式**: `POST`
- **接口描述**: 用户登录并获取 JWT Token，包含限流保护（60秒内最多5次）。
- **请求参数**:
    - **格式**: `application/x-www-form-urlencoded` 或 `application/json`
    - **说明**:
        | 参数名 | 类型 | 必填 | 说明 |
        | :--- | :--- | :--- | :--- |
        | username | String | 是 | 用户名 |
        | password | String | 是 | 密码 |
    - **样例**:
      ```json
      {
        "username": "zhangsan",
        "password": "123456"
      }
      ```
- **响应数据**:
    - **类型**: `Result<String>`
    - **说明**: data 字段包含 JWT Token 字符串。
    - **样例**:
      ```json
      {
        "code": 0,
        "message": "操作成功",
        "data": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
      }
      ```

### 2.3 获取用户信息
- **请求路径**: `/user/userInfo`
- **请求方式**: `GET`
- **接口描述**: 根据当前登录 Token 获取用户详细信息。
- **请求参数**: 无
- **响应数据**:
    - **类型**: `Result<User>`
    - **说明**: 返回用户对象，不包含密码字段。
    - **样例**:
      ```json
      {
        "code": 0,
        "message": "操作成功",
        "data": {
          "id": 1,
          "username": "zhangsan",
          "nickname": "张三",
          "email": "zhangsan@example.com",
          "userPic": "http://oss.example.com/avatar.jpg",
          "createTime": "2026-05-11 10:00:00",
          "updateTime": "2026-05-11 10:00:00"
        }
      }
      ```

### 2.4 更新用户信息
- **请求路径**: `/user/update`
- **请求方式**: `PUT`
- **接口描述**: 更新当前用户的昵称和邮箱等信息。
- **请求参数**:
    - **格式**: `application/json`
    - **说明**: 传入需要更新的 User 对象字段。
    - **样例**:
      ```json
      {
        "id": 1,
        "nickname": "新昵称",
        "email": "new@example.com"
      }
      ```
- **响应数据**:
    - **类型**: `Result<Void>`
    - **样例**:
      ```json
      {
        "code": 0,
        "message": "操作成功",
        "data": null
      }
      ```

### 2.5 更新用户头像
- **请求路径**: `/user/updateAvatar`
- **请求方式**: `PATCH`
- **接口描述**: 更新用户头像 URL。
- **请求参数**:
    - **格式**: `application/x-www-form-urlencoded`
    - **说明**:
        | 参数名 | 类型 | 必填 | 说明 |
        | :--- | :--- | :--- | :--- |
        | avatarUrl | String | 是 | 合法的头像 URL 地址 |
    - **样例**: `avatarUrl=http://oss.example.com/new_avatar.jpg`
- **响应数据**:
    - **类型**: `Result<Void>`
    - **样例**: `{ "code": 0, "message": "操作成功", "data": null }`

### 2.6 修改密码
- **请求路径**: `/user/updatePwd`
- **请求方式**: `PATCH`
- **接口描述**: 修改用户密码，成功后会使当前 Token 失效。
- **请求参数**:
    - **格式**: `application/json`
    - **样例**:
      ```json
      {
        "old_pwd": "123456",
        "new_pwd": "654321",
        "re_pwd": "654321"
      }
      ```
- **响应数据**:
    - **类型**: `Result<Void>`
    - **样例**: `{ "code": 0, "message": "操作成功", "data": null }`

---

## 3. 文章模块 (/article)

### 3.1 发布文章
- **请求路径**: `/article`
- **请求方式**: `POST`
- **接口描述**: 创建一篇新文章，会自动触发 AI 打标和质量检测。
- **请求参数**:
    - **格式**: `application/json`
    - **说明**:
        | 参数名 | 类型 | 必填 | 说明 |
        | :--- | :--- | :--- | :--- |
        | title | String | 是 | 文章标题(1-10位) |
        | content | String | 是 | 文章内容 |
        | coverImg | String | 是 | 封面图片 URL |
        | state | String | 是 | 状态：已发布/草稿 |
        | categoryId | Integer | 是 | 分类 ID |
    - **样例**:
      ```json
      {
        "title": "我的第一篇博客",
        "content": "这里是正文内容...",
        "coverImg": "http://oss.example.com/cover.jpg",
        "state": "已发布",
        "categoryId": 1
      }
      ```
- **响应数据**:
    - **类型**: `Result<Void>`
    - **样例**: `{ "code": 0, "message": "操作成功", "data": null }`

### 3.2 文章列表查询
- **请求路径**: `/article`
- **请求方式**: `GET`
- **接口描述**: 分页查询文章列表（支持按分类、状态筛选，自动关联查询分类名称、作者名以及 AI 分析结果）。
- **性能优化**: 已接入 Redis 缓存（10分钟过期），大幅提升查询效率。
- **请求参数**:
    - **格式**: Query Parameters
    - **说明**:
        | 参数名 | 类型 | 必填 | 说明 |
        | :--- | :--- | :--- | :--- |
        | pageNum | Integer | 否 | 页码，默认 1 |
        | pageSize | Integer | 否 | 每页条数，默认 10 |
        | categoryId | Integer | 否 | 按分类筛选 |
        | state | String | 否 | 按状态筛选 |
    - **样例**: `/article?pageNum=1&pageSize=10`
- **响应数据**:
    - **类型**: `Result<PageBean<Article>>`
    - **说明**: PageBean 包含 total (总数) 和 items (当前页数据列表)。Article 对象包含基础信息、关联信息以及 AI 自动打标/质量检测字段。
    - **样例**:
      ```json
      {
        "code": 0,
        "message": "操作成功",
        "data": {
          "total": 100,
          "items": [
            {
              "id": 1,
              "title": "我的第一篇博客",
              "content": "...",
              "coverImg": "...",
              "state": "已发布",
              "categoryId": 1,
              "categoryName": "技术分享",
              "createUser": 1,
              "createUserName": "张三",
              "aiCategory": "软件开发",
              "aiTags": "[\"Java\", \"后端\"]",
              "qualityScore": 92,
              "isSafe": true,
              "qualityReason": "内容结构清晰，逻辑严密",
              "createTime": "2026-05-11 10:00:00"
            }
          ]
        }
      }
      ```

### 3.3 获取文章详情
- **请求路径**: `/article/{id}`
- **请求方式**: `GET`
- **接口描述**: 根据 ID 获取单篇文章的完整信息（包含关联的分类名称、作者名以及 AI 分析结果）。
- **性能优化**: 已接入 Redis 缓存（60分钟过期），高频访问场景下响应极快。
- **请求参数**: 路径参数 `id` (Integer)。
- **响应数据**:
    - **类型**: `Result<Article>`
    - **说明**: Article 对象中包含基础信息、关联信息以及 AI 自动打标/质量检测字段。
    - **样例**:
      ```json
      {
        "code": 0,
        "message": "操作成功",
        "data": {
          "id": 1,
          "title": "我的第一篇博客",
          "content": "这里是正文内容...",
          "coverImg": "http://oss.example.com/cover.jpg",
          "state": "已发布",
          "categoryId": 1,
          "categoryName": "技术分享",
          "createUser": 1,
          "createUserName": "张三",
          "aiCategory": "软件开发",
          "aiTags": "[\"Java\", \"后端\"]",
          "qualityScore": 92,
          "isSafe": true,
          "qualityReason": "内容结构清晰，逻辑严密",
          "createTime": "2026-05-11 10:00:00",
          "updateTime": "2026-05-11 10:00:00"
        }
      }
      ```

### 3.4 更新文章
- **请求路径**: `/article`
- **请求方式**: `PUT`
- **接口描述**: 修改已有文章，仅限作者本人操作。
- **请求参数**:
    - **格式**: `application/json`
    - **样例**: `{ "id": 1, "title": "修改后的标题", ... }`
- **响应数据**:
    - **类型**: `Result<Void>`
    - **样例**: `{ "code": 0, "message": "操作成功", "data": null }`

### 3.5 删除文章
- **请求路径**: `/article`
- **请求方式**: `DELETE`
- **接口描述**: 删除指定文章，仅限作者本人操作。
- **请求参数**:
    - **格式**: Query Parameters
    - **说明**: `id` (Integer) 文章 ID。
    - **样例**: `/article?id=1`
- **响应数据**:
    - **类型**: `Result<Void>`
    - **样例**: `{ "code": 0, "message": "操作成功", "data": null }`


---

## 4. 分类模块 (/category)

### 4.1 新增分类
- **请求路径**: `/category`
- **请求方式**: `POST`
- **接口描述**: 创建一个新的文章分类。
- **请求参数**:
    - **格式**: `application/json`
    - **说明**:
        | 参数名 | 类型 | 必填 | 说明 |
        | :--- | :--- | :--- | :--- |
        | categoryName | String | 是 | 分类名称 |
        | categoryAlias | String | 是 | 分类别名 |
    - **样例**:
      ```json
      {
        "categoryName": "技术分享",
        "categoryAlias": "tech"
      }
      ```
- **响应数据**:
    - **类型**: `Result<Void>`
    - **样例**: `{ "code": 0, "message": "操作成功", "data": null }`

### 4.2 分类列表
- **请求路径**: `/category`
- **请求方式**: `GET`
- **接口描述**: 获取当前用户创建的所有文章分类。
- **请求参数**: 无
- **响应数据**:
    - **类型**: `Result<List<Category>>`
    - **样例**:
      ```json
      {
        "code": 0,
        "message": "操作成功",
        "data": [
          {
            "id": 1,
            "categoryName": "技术分享",
            "categoryAlias": "tech",
            "createUser": 1
          }
        ]
      }
      ```

### 4.3 获取分类详情
- **请求路径**: `/category/detail`
- **请求方式**: `GET`
- **接口描述**: 根据 ID 获取分类详细信息。
- **请求参数**:
    - **格式**: Query Parameters
    - **说明**: `id` (Integer) 分类 ID。
    - **样例**: `/category/detail?id=1`
- **响应数据**:
    - **类型**: `Result<Category>`
    - **样例**: `{ "code": 0, "message": "操作成功", "data": { /* Category 对象 */ } }`

### 4.4 更新分类
- **请求路径**: `/category`
- **请求方式**: `PUT`
- **接口描述**: 修改分类名称或别名。
- **请求参数**:
    - **格式**: `application/json`
    - **样例**: `{ "id": 1, "categoryName": "新名称", "categoryAlias": "new" }`
- **响应数据**:
    - **类型**: `Result<Void>`
    - **样例**: `{ "code": 0, "message": "操作成功", "data": null }`

### 4.5 删除分类
- **请求路径**: `/category`
- **请求方式**: `DELETE`
- **接口描述**: 删除指定分类（若该分类下有文章则无法删除）。
- **请求参数**:
    - **格式**: Query Parameters
    - **说明**: `id` (Integer) 分类 ID。
    - **样例**: `/category?id=1`
- **响应数据**:
    - **类型**: `Result<Void>`
    - **样例**: `{ "code": 0, "message": "操作成功", "data": null }`

---

## 5. 评论模块 (/comment)

### 5.1 发表评论
- **请求路径**: `/comment/add`
- **请求方式**: `POST`
- **接口描述**: 对文章进行评论或回复，包含限流保护。
- **请求参数**:
    - **格式**: `application/json`
    - **说明**:
        | 参数名 | 类型 | 必填 | 说明 |
        | :--- | :--- | :--- | :--- |
        | articleId | Integer | 是 | 文章 ID |
        | content | String | 是 | 评论内容 |
        | parentId | Integer | 否 | 父评论 ID（回复时传） |
    - **样例**:
      ```json
      {
        "articleId": 1,
        "content": "写得太好了！",
        "parentId": 0
      }
      ```
- **响应数据**:
    - **类型**: `Result<Void>`
    - **样例**: `{ "code": 0, "message": "操作成功", "data": null }`

### 5.2 查询评论列表
- **请求路径**: `/comment/list`
- **请求方式**: `GET`
- **接口描述**: 获取某篇文章下的所有评论（树形结构）。
- **请求参数**:
    - **格式**: Query Parameters
    - **说明**: `articleId` (Integer) 文章 ID。
    - **样例**: `/comment/list?articleId=1`
- **响应数据**:
    - **类型**: `Result<List<Comment>>`
    - **说明**: 返回顶级评论列表，每条顶级评论内部包含 `replies` 子评论列表。
    - **样例**:
      ```json
      {
        "code": 0,
        "message": "操作成功",
        "data": [
          {
            "id": 1,
            "content": "沙发",
            "username": "user1",
            "replies": []
          }
        ]
      }
      ```

### 5.3 点赞/取消点赞
- **请求路径**: `/comment/like/{commentId}`
- **请求方式**: `POST`
- **接口描述**: 对评论进行点赞或取消点赞操作。
- **请求参数**: 路径参数 `commentId` (Integer)。
- **响应数据**:
    - **类型**: `Result<Void>`
    - **样例**: `{ "code": 0, "message": "操作成功", "data": null }`

### 5.4 删除评论
- **请求路径**: `/comment/delete/{commentId}`
- **请求方式**: `DELETE`
- **接口描述**: 删除评论，仅限评论作者本人。
- **请求参数**: 路径参数 `commentId` (Integer)。
- **响应数据**:
    - **类型**: `Result<Void>`
    - **样例**: `{ "code": 0, "message": "操作成功", "data": null }`

---

## 6. 文件上传 (/upload)

### 6.1 图片上传
- **请求路径**: `/upload`
- **请求方式**: `POST`
- **接口描述**: 上传图片至阿里云 OSS，支持自动压缩和缩略图生成。
- **请求参数**:
    - **格式**: `multipart/form-data`
    - **说明**:
        | 参数名 | 类型 | 必填 | 说明 |
        | :--- | :--- | :--- | :--- |
        | file | File | 是 | 图片文件，最大 5MB |
    - **样例**: (表单提交 file 字段)
- **响应数据**:
    - **类型**: `Result<String>`
    - **说明**: data 字段为上传后的原图 URL。
    - **样例**:
      ```json
      {
        "code": 0,
        "message": "操作成功",
        "data": "http://oss.example.com/uuid_image.jpg"
      }
      ```
