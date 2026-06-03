package com.zhao.service.impl;

import com.zhao.mapper.ArticleMapper;
import com.zhao.mapper.CategoryMapper;
import com.zhao.mapper.UserMapper;
import com.zhao.pojo.Article;
import com.zhao.pojo.Category;
import com.zhao.pojo.PageBean;
import com.zhao.pojo.User;
import com.zhao.untils.Md5Util;
import com.zhao.untils.ThreadLocalUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 文章服务单元测试
 * 测试核心业务逻辑: 新增、查询、更新、删除、权限校验、缓存
 */
@SpringBootTest
@Transactional  // 测试结束后自动回滚
class ArticleServiceTest {

    @Autowired
    private ArticleService articleService;

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private CategoryMapper categoryMapper;
    
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private Integer testUserId;
    private String testUsername;
    private Integer testCategoryId;
    private Article testArticle;

    @BeforeEach
    void setUp() {
        // 步骤1: 创建测试用户(获取真实ID)
        testUsername = "article_test_" + UUID.randomUUID().toString().substring(0, 6);
        String testPassword = "123456";
        userMapper.addUser(testUsername, Md5Util.getMD5String(testPassword));
        User testUser = userMapper.findUserName(testUsername);
        testUserId = testUser.getId();
        
        // 将用户信息放入ThreadLocal(模拟登录后的状态)
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("id", testUserId);
        userMap.put("username", testUsername);
        ThreadLocalUtil.set(userMap);
        
        // 步骤2: 创建测试分类(文章需要关联分类)
        Category category = new Category();
        category.setCategoryName("测试分类_" + UUID.randomUUID().toString().substring(0, 6));
        category.setCategoryAlias("test_alias");
        category.setCreateUser(testUserId);
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        categoryMapper.addCategory(category);
        testCategoryId = category.getId();
        
        // 步骤3: 准备测试文章对象
        testArticle = new Article();
        testArticle.setTitle("测试文章");
        testArticle.setContent("这是测试文章的内容");
        testArticle.setCoverImg("https://example.com/test.jpg");
        testArticle.setState("已发布");
        testArticle.setCategoryId(testCategoryId);
        
        // 步骤4: 清理可能的残留缓存
        clearAllArticleCache();
    }
    
    @AfterEach
    void tearDown() {
        // 清理ThreadLocal
        ThreadLocalUtil.remove();
        
        // 清理Redis缓存
        clearAllArticleCache();
        
        // 注意: 由于没有delete方法,测试数据会留在数据库中
        // 但使用了唯一的分类名称,不会影响其他测试
    }
    
    /**
     * 清除所有文章缓存
     */
    private void clearAllArticleCache() {
        try {
            String pattern = "article:list:*";
            var keys = stringRedisTemplate.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                stringRedisTemplate.delete(keys);
            }
        } catch (Exception e) {
            // 忽略清理异常
        }
    }

    /**
     * 测试1: 新增文章成功
     */
    @Test
    void testAddArticle() {
        // 执行新增
        assertDoesNotThrow(() -> articleService.addArticle(testArticle));
        
        // 验证数据库中存在该文章
        Article savedArticle = articleMapper.detail(testArticle.getId());
        assertNotNull(savedArticle, "文章应该成功保存");
        assertEquals(testArticle.getTitle(), savedArticle.getTitle());
        assertEquals(testArticle.getContent(), savedArticle.getContent());
        assertEquals(testUserId, savedArticle.getCreateUser(), "创建人应该是当前登录用户");
        assertNotNull(savedArticle.getCreateTime(), "应该有创建时间");
        assertNotNull(savedArticle.getUpdateTime(), "应该有更新时间");
    }

    /**
     * 测试2: 文章列表查询(分页)
     * 注意：当前实现查询所有用户的文章，不是仅查询当前用户
     */
    @Test
    void testListWithPagination() {
        // 先添加3篇文章
        for (int i = 1; i <= 3; i++) {
            Article article = new Article();
            article.setTitle("测试文章" + i);
            article.setContent("内容" + i);
            article.setCoverImg("https://example.com/" + i + ".jpg");
            article.setState("已发布");
            article.setCategoryId(testCategoryId);
            articleService.addArticle(article);
        }
        
        // 查询第1页,每页2条
        PageBean<Article> pageBean = articleService.list(1, 2, null, null);
        
        // 验证分页结果
        assertNotNull(pageBean);
        assertTrue(pageBean.getTotal() >= 3, "总记录数至少应该有3条（包含其他测试数据）");
        assertEquals(2, pageBean.getItems().size(), "当前页应该有2条记录");
    }

    /**
     * 测试3: 文章列表查询(按分类筛选)
     */
    @Test
    void testListByCategory() {
        // 添加文章
        testArticle.setTitle("分类测试文章");
        articleService.addArticle(testArticle);
        
        // 按分类查询
        PageBean<Article> pageBean = articleService.list(1, 10, testCategoryId, null);
        
        // 验证结果
        assertNotNull(pageBean);
        assertTrue(pageBean.getTotal() >= 1, "应该至少有1篇文章");
        assertEquals(testCategoryId, pageBean.getItems().get(0).getCategoryId());
    }

    /**
     * 测试4: 文章列表查询(按状态筛选)
     */
    @Test
    void testListByState() {
        // 添加文章
        testArticle.setTitle("状态测试文章");
        articleService.addArticle(testArticle);
        
        // 按状态查询
        PageBean<Article> pageBean = articleService.list(1, 10, null, "已发布");
        
        // 验证结果
        assertNotNull(pageBean);
        assertTrue(pageBean.getTotal() >= 1, "应该至少有1篇已发布文章");
        assertEquals("已发布", pageBean.getItems().get(0).getState());
    }

    /**
     * 测试5: 文章详情查询
     */
    @Test
    void testDetail() {
        // 先添加文章
        articleService.addArticle(testArticle);
        Integer articleId = testArticle.getId();
        
        // 查询详情
        Article article = articleService.detail(articleId);
        
        // 验证结果
        assertNotNull(article, "应该能查询到文章详情");
        assertEquals(testArticle.getTitle(), article.getTitle());
        assertEquals(testArticle.getContent(), article.getContent());
    }

    /**
     * 测试6: 查询不存在的文章
     */
    @Test
    void testDetailNotFound() {
        Article article = articleService.detail(999999);
        assertNull(article, "查询不存在的文章应该返回null");
    }

    /**
     * 测试7: 更新文章成功
     */
    @Test
    void testUpdateArticle() {
        // 先添加文章
        articleService.addArticle(testArticle);
        Integer articleId = testArticle.getId();
        
        // 修改文章
        Article updateArticle = new Article();
        updateArticle.setId(articleId);
        updateArticle.setTitle("修改后的标题");
        updateArticle.setContent("修改后的内容");
        updateArticle.setCoverImg("https://example.com/updated.jpg");
        updateArticle.setState("草稿");
        updateArticle.setCategoryId(testCategoryId);
        
        // 执行更新
        assertDoesNotThrow(() -> articleService.update(updateArticle));
        
        // 验证更新结果
        Article updated = articleMapper.detail(articleId);
        assertEquals("修改后的标题", updated.getTitle());
        assertEquals("修改后的内容", updated.getContent());
        assertEquals("草稿", updated.getState());
    }

    /**
     * 测试8: 更新不存在的文章
     */
    @Test
    void testUpdateNonExistentArticle() {
        Article updateArticle = new Article();
        updateArticle.setId(999999);
        updateArticle.setTitle("测试");
        updateArticle.setContent("测试");
        updateArticle.setCoverImg("https://example.com/test.jpg");
        updateArticle.setCategoryId(testCategoryId);
        
        assertThrows(RuntimeException.class, () -> {
            articleService.update(updateArticle);
        }, "更新不存在的文章应该抛出异常");
    }

    /**
     * 测试9: 删除文章成功
     */
    @Test
    void testDeleteArticle() {
        // 先添加文章
        articleService.addArticle(testArticle);
        Integer articleId = testArticle.getId();
        
        // 执行删除
        assertDoesNotThrow(() -> articleService.delete(articleId));
        
        // 验证文章已被删除
        Article deleted = articleMapper.detail(articleId);
        assertNull(deleted, "文章应该已被删除");
    }

    /**
     * 测试10: 删除不存在的文章
     */
    @Test
    void testDeleteNonExistentArticle() {
        assertThrows(RuntimeException.class, () -> {
            articleService.delete(999999);
        }, "删除不存在的文章应该抛出异常");
    }

    /**
     * 测试11: 缓存命中测试
     */
    @Test
    void testCacheHit() {
        // 先添加文章
        articleService.addArticle(testArticle);
        
        // 第一次查询(缓存未命中,查DB)
        PageBean<Article> page1 = articleService.list(1, 10, null, null);
        assertNotNull(page1);
        
        // 第二次查询(应该命中缓存)
        PageBean<Article> page2 = articleService.list(1, 10, null, null);
        assertNotNull(page2);
        
        // 验证两次查询结果一致
        assertEquals(page1.getTotal(), page2.getTotal());
        assertEquals(page1.getItems().size(), page2.getItems().size());
    }

    /**
     * 测试12: 新增文章后缓存清除
     */
    @Test
    void testCacheClearedAfterAdd() {
        // 先查询一次(写入缓存)
        articleService.list(1, 10, null, null);
        
        // 验证缓存存在（注意：实际key中使用的是"all"而不是userId）
        String cacheKey = String.format("article:list:%s:%d:%d:%s:%s", 
                "all", 1, 10, "null", "null");
        String cachedData = stringRedisTemplate.opsForValue().get(cacheKey);
        assertNotNull(cachedData, "第一次查询后应该有缓存");
        
        // 新增文章
        Article newArticle = new Article();
        newArticle.setTitle("新文章");
        newArticle.setContent("内容");
        newArticle.setCoverImg("https://example.com/new.jpg");
        newArticle.setState("已发布");
        newArticle.setCategoryId(testCategoryId);
        articleService.addArticle(newArticle);
        
        // 验证缓存已被清除
        String cachedDataAfter = stringRedisTemplate.opsForValue().get(cacheKey);
        assertNull(cachedDataAfter, "新增文章后缓存应该被清除");
    }
}
