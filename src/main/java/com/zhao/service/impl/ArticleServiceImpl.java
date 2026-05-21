package com.zhao.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.zhao.mapper.ArticleMapper;
import com.zhao.pojo.Article;
import com.zhao.pojo.PageBean;
import com.zhao.untils.AiUtil;
import com.zhao.untils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class ArticleServiceImpl implements ArticleService{

    @Autowired
    private ArticleMapper articleMapper;
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;  // Redis操作模板
    
    @Autowired
    private AiUtil aiUtil;  // 注入 AI 工具类

    @Autowired
    @Qualifier("taskExecutor")
    private java.util.concurrent.Executor taskExecutor; // 注入异步线程池
    
    // 配置ObjectMapper支持Java 8时间类型（LocalDateTime等）
    private static final ObjectMapper objectMapper = createObjectMapper();
    
    /**
     * 创建并配置ObjectMapper实例
     * - 注册JavaTimeModule支持LocalDateTime序列化
     * - 禁用WRITE_DATES_AS_TIMESTAMPS，使用ISO-8601格式字符串
     */
    private static ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
    /**
     * 新增文章（清除相关缓存保证数据一致性）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)  // 开启事务
    public void addArticle(Article article) {
        //补充属性值
        article.setCreateTime(LocalDateTime.now());
        article.setUpdateTime(LocalDateTime.now());
        Map<String,Object> map = ThreadLocalUtil.get(); // 获取业务数据
        Integer id = (Integer) map.get("id"); // 获取当前用户id
        article.setCreateUser(id); // 创建文章用户的id

        articleMapper.addArticle(article);
        
        // 清除该用户的所有文章列表缓存（保证下次查询能读到新数据）
        clearUserArticleCache(id);
        
        // 异步触发 AI 自动打标任务
        triggerAiAutoTagging(article.getId(), article.getContent());
        
        // 异步触发 AI 内容质量检测任务
        triggerAiQualityCheck(article.getId(), article.getContent());

        // 异步触发 AI 自动摘要任务
        triggerAiSummary(article.getId(), article.getContent());
    }

    /**
     * 异步触发 AI 自动打标
     * 使用线程池执行，避免频繁创建销毁线程带来的性能开销
     */
    private void triggerAiAutoTagging(Integer articleId, String content) {
        taskExecutor.execute(() -> {
            try {
                log.info("🤖 开始 AI 自动打标 | ArticleId: {}", articleId);
                // 调用 AI 工具类获取结果
                String aiResult = aiUtil.autoTagArticle(content);
                
                if (aiResult != null) {
                    // 解析 AI 返回的 JSON 字符串
                    com.alibaba.fastjson2.JSONObject json = com.alibaba.fastjson2.JSON.parseObject(aiResult);
                    String category = json.getString("category");
                    String tags = json.getString("tags");
                    
                    // 将分析结果更新到数据库
                    articleMapper.updateAiTags(articleId, category, tags);
                    log.info("✅ AI 打标已入库 | ArticleId: {} | Category: {} | Tags: {}", articleId, category, tags);
                    
                    // 【关键步骤】异步回调清除缓存：确保下次查询能读到最新的 AI 标签
                    clearArticleDetailCache(articleId);
                }
            } catch (Exception e) {
                log.error("AI 打标任务异常 | ArticleId: {}", articleId, e);
            }
        });
    }

    /**
     * 异步触发 AI 内容质量检测
     * 检测文章是否包含敏感词、广告、低质内容
     */
    private void triggerAiQualityCheck(Integer articleId, String content) {
        taskExecutor.execute(() -> {
            try {
                log.info("🔍 开始 AI 内容质量检测 | ArticleId: {}", articleId);
                // 调用 AI 工具类进行质量检测
                String qualityResult = aiUtil.checkContentQuality(content);

                if (qualityResult != null) {
                    // 解析 AI 返回的 JSON 字符串
                    com.alibaba.fastjson2.JSONObject json = com.alibaba.fastjson2.JSON.parseObject(qualityResult);
                    Integer score = json.getInteger("score");
                    Boolean isSafe = json.getBoolean("isSafe");
                    String reason = json.getString("reason");

                    // 将检测结果更新到数据库
                    articleMapper.updateQualityCheck(articleId, score, isSafe, reason);
                    log.info("✅ 质量检测已入库 | ArticleId: {} | Score: {} | IsSafe: {} | Reason: {}",
                            articleId, score, isSafe, reason);
                    
                    // 【关键步骤】异步回调清除缓存：确保下次查询能读到最新的质量评分
                    clearArticleDetailCache(articleId);
                }
            } catch (Exception e) {
                log.error("AI 质量检测任务异常 | ArticleId: {}", articleId, e);
            }
        });
    }

    /**
     * 异步触发 AI 自动摘要
     * 生成文章的智能摘要
     */
    private void triggerAiSummary(Integer articleId, String content) {
        taskExecutor.execute(() -> {
            try {
                log.info("📝 开始 AI 自动摘要 | ArticleId: {}", articleId);
                // 调用 AI 工具类生成摘要
                String summary = aiUtil.generateSummary(content);

                if (summary != null && !summary.trim().isEmpty()) {
                    // 将摘要更新到数据库
                    articleMapper.updateSummary(articleId, summary);
                    log.info("✅ 摘要已入库 | ArticleId: {} | Summary: {}", articleId, summary);
                    
                    // 【关键步骤】异步回调清除缓存：确保下次查询能读到最新的 AI 摘要
                    clearArticleDetailCache(articleId);
                }
            } catch (Exception e) {
                log.error("AI 摘要生成任务异常 | ArticleId: {}", articleId, e);
            }
        });
    }

    /**
     * 文章列表查询（带Redis缓存优化）
     * 采用 Cache-Aside 模式：先查缓存，未命中再查数据库并写入缓存
     */
    @Override
    public PageBean<Article> list(Integer pageNum, Integer pageSize, Integer categoryId, String state) {
        // 步骤1：构建缓存Key（根据查询条件生成唯一标识）
        // 格式：article:list:userId:pageNum:pageSize:categoryId:state
        // 修改为查询所有用户文章，userId 固定为 "all"
        Integer userId = null; // 传 null 表示查询所有用户的文章
        String cacheKey = String.format("article:list:%s:%d:%d:%s:%s", 
                "all", pageNum, pageSize, 
                categoryId == null ? "null" : categoryId, 
                state == null ? "null" : state);
        
        // 步骤2：尝试从Redis获取缓存数据
        try {
            String cachedData = stringRedisTemplate.opsForValue().get(cacheKey);
            if (cachedData != null) {
                // 缓存命中，直接反序列化返回（性能提升10-50倍）
                log.info("✅ 缓存命中 | Key: {}", cacheKey);
                return objectMapper.readValue(cachedData, PageBean.class);
            }
            log.info("❌ 缓存未命中，查询数据库 | Key: {}", cacheKey);
        } catch (JsonProcessingException e) {
            // 缓存数据解析失败，忽略并继续查数据库
            log.warn("缓存解析失败，查询数据库 | Key: {}, Error: {}", cacheKey, e.getMessage());
        }
        
        // 步骤3：缓存未命中，查询数据库
        // 创建PageBean对象
        PageBean<Article> pageBean = new PageBean<>();
        // 开启分页查询 PageHelper
        PageHelper.startPage(pageNum, pageSize);
        // 查询数据
        List<Article> items = articleMapper.list(userId, categoryId, state);
        // Page中提供了方法，可以获取PageHelper分页查询后得到的总记录条数和当前页数据
        Page<Article> page = (Page<Article>) items;

        // 把数据填充到PageBean对象中
        pageBean.setTotal(page.getTotal());
        
        // 优化：处理 AI 标签字段，将 JSON 字符串转为前端友好的格式
        List<Article> articles = page.getResult();
        for (Article article : articles) {
            // 如果 aiTags 不为空，可以尝试解析或直接返回字符串，视前端需求而定
            // 这里保持原样，前端拿到字符串后自行 parse 即可，减少后端开销
        }
        pageBean.setItems(articles);
        
        // 步骤4：将查询结果写入Redis缓存（设置10分钟过期时间）
        try {
            String jsonData = objectMapper.writeValueAsString(pageBean);
            stringRedisTemplate.opsForValue().set(cacheKey, jsonData, 10, TimeUnit.MINUTES);
            log.info("💾 缓存已写入 | Key: {}, 过期时间: 10分钟", cacheKey);
        } catch (JsonProcessingException e) {
            // 缓存写入失败不影响主流程，仅记录日志
            log.warn("缓存写入失败 | Key: {}, Error: {}", cacheKey, e.getMessage());
        }
        
        return pageBean;
    }

    @Override
    public Article detail(Integer id) {
        // 步骤1：构建缓存Key
        // 格式：article:detail:articleId
        String cacheKey = String.format("article:detail:%d", id);
        
        // 步骤2：尝试从Redis获取缓存数据
        try {
            String cachedData = stringRedisTemplate.opsForValue().get(cacheKey);
            if (cachedData != null) {
                // 缓存命中，直接反序列化返回
                log.info("✅ 文章详情缓存命中 | ArticleId: {}", id);
                return objectMapper.readValue(cachedData, Article.class);
            }
            log.info("❌ 文章详情缓存未命中，查询数据库 | ArticleId: {}", id);
        } catch (JsonProcessingException e) {
            // 缓存数据解析失败，忽略并继续查数据库
            log.warn("文章详情缓存解析失败，查询数据库 | ArticleId: {}, Error: {}", id, e.getMessage());
        }
        
        // 步骤3：缓存未命中，查询数据库
        Article article = articleMapper.detail(id);

        if (article == null){
            return null;
        }
        
        // 步骤4：将查询结果写入Redis缓存（设置30分钟过期时间）
        try {
            String jsonData = objectMapper.writeValueAsString(article);
            stringRedisTemplate.opsForValue().set(cacheKey, jsonData, 60, TimeUnit.MINUTES);
            log.info("💾 文章详情缓存已写入 | ArticleId: {}, 过期时间: 30分钟", id);
        } catch (JsonProcessingException e) {
            // 缓存写入失败不影响主流程，仅记录日志
            log.warn("文章详情缓存写入失败 | ArticleId: {}, Error: {}", id, e.getMessage());
        }
        
        return article;
    }

    /**
     * 更新文章（清除相关缓存保证数据一致性）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)  // 开启事务，保证数据一致性
    public void update(Article article) {
        // 步骤1：校验文章是否存在
        Article existArticle = articleMapper.detail(article.getId()); 
        if (existArticle == null) {
            throw new RuntimeException("文章不存在");  // 文章不存在，抛出异常
        }
        
        // 步骤2：校验当前用户是否有权限修改（必须是文章创建者）
        Map<String, Object> map = ThreadLocalUtil.get();  // 从 ThreadLocal 获取当前登录用户信息
        Integer currentUserId = (Integer) map.get("id");  // 提取当前用户ID
        if (!existArticle.getCreateUser().equals(currentUserId)) {
            throw new RuntimeException("无权修改此文章");  // 非创建者，禁止修改
        }
        
        // 步骤3：执行更新操作
        article.setUpdateTime(LocalDateTime.now());  // 设置更新时间
        articleMapper.update(article);  // 更新数据库
        
        // 步骤4：清除该用户的所有文章列表缓存（保证下次查询能读到最新数据）
        clearUserArticleCache(currentUserId);
        
        // 步骤5：清除文章详情缓存（保证下次查询能读到最新数据）
        clearArticleDetailCache(article.getId());
    }

    /**
     * 删除文章（清除相关缓存保证数据一致性）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)  // 开启事务，保证数据一致性
    public void delete(Integer id) {
        // 步骤1：校验文章是否存在
        Article article = articleMapper.detail(id);
        if (article == null) {
            throw new RuntimeException("文章不存在");  // 文章不存在，抛出异常
        }
        
        // 步骤2：校验当前用户是否有权限删除（必须是文章创建者）
        Map<String, Object> map = ThreadLocalUtil.get();  // 从 ThreadLocal 获取当前登录用户信息
        Integer currentUserId = (Integer) map.get("id");  // 提取当前用户ID
        if (!article.getCreateUser().equals(currentUserId)) {
            throw new RuntimeException("无权删除此文章");  // 非创建者，禁止删除
        }
        
        // 步骤3：执行删除操作
        articleMapper.delete(id);  // 从数据库删除文章
        
        // 步骤4：清除该用户的所有文章列表缓存（保证下次查询不会读到已删除的数据）
        clearUserArticleCache(currentUserId);
        
        // 步骤5：清除文章详情缓存（保证下次查询不会读到已删除的数据）
        clearArticleDetailCache(id);
    }
    
    /**
     * 清除指定用户的所有文章列表缓存
     * 使用通配符匹配：article:list:userId:*
     * 作用：当文章增删改时，清除该用户的缓存，保证下次查询从数据库读取最新数据
     */
    private void clearUserArticleCache(Integer userId) {
        try {
            // 构建通配符Key：匹配该用户所有分页、分类、状态的组合
            String pattern = String.format("article:list:%d:*", userId);
            // 查找所有匹配的Key并删除
            Set<String> keys = stringRedisTemplate.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                stringRedisTemplate.delete(keys);
                log.info("🗑️ 缓存已清除 | UserId: {}, 清除数量: {}", userId, keys.size());
            } else {
                log.info("ℹ️ 无缓存可清除 | UserId: {}", userId);
            }
            
            // 同时清除“所有用户文章”的缓存（因为新增/修改/删除文章会影响全局列表）
            String allPattern = "article:list:all:*";
            Set<String> allKeys = stringRedisTemplate.keys(allPattern);
            if (allKeys != null && !allKeys.isEmpty()) {
                stringRedisTemplate.delete(allKeys);
                log.info("🗑️ 全局文章缓存已清除 | 清除数量: {}", allKeys.size());
            }
        } catch (Exception e) {
            // 缓存清除失败不影响主流程，仅记录日志
            log.warn("缓存清除失败 | UserId: {}, Error: {}", userId, e.getMessage());
        }
    }
    
    /**
     * 清除指定文章的详情缓存
     * @param articleId 文章ID
     */
    private void clearArticleDetailCache(Integer articleId) {
        try {
            String cacheKey = String.format("article:detail:%d", articleId);
            Boolean deleted = stringRedisTemplate.delete(cacheKey);
            if (deleted != null && deleted) {
                log.info("🗑️ 文章详情缓存已清除 | ArticleId: {}", articleId);
            } else {
                log.info("ℹ️ 文章详情缓存不存在，无需清除 | ArticleId: {}", articleId);
            }
        } catch (Exception e) {
            // 缓存清除失败不影响主流程，仅记录日志
            log.warn("文章详情缓存清除失败 | ArticleId: {}, Error: {}", articleId, e.getMessage());
        }
    }
}
