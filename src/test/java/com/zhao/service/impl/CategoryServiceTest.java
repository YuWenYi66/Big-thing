package com.zhao.service.impl;

import com.zhao.mapper.ArticleMapper;
import com.zhao.mapper.CategoryMapper;
import com.zhao.mapper.UserMapper;
import com.zhao.pojo.Article;
import com.zhao.pojo.Category;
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
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 分类服务单元测试
 * 测试核心业务逻辑: 新增、查询、更新、删除、缓存、关联校验
 */
@SpringBootTest
@Transactional  // 测试结束后自动回滚
class CategoryServiceTest {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private ArticleMapper articleMapper;
    
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private Integer testUserId;
    private String testUsername;
    private Category testCategory;

    @BeforeEach
    void setUp() {
        // 步骤1: 创建测试用户(获取真实ID)
        testUsername = "category_test_" + UUID.randomUUID().toString().substring(0, 6);
        String testPassword = "123456";
        userMapper.addUser(testUsername, Md5Util.getMD5String(testPassword));
        User testUser = userMapper.findUserName(testUsername);
        testUserId = testUser.getId();
        
        // 将用户信息放入ThreadLocal(模拟登录后的状态)
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("id", testUserId);
        userMap.put("username", testUsername);
        ThreadLocalUtil.set(userMap);
        
        // 步骤2: 准备测试分类对象
        testCategory = new Category();
        testCategory.setCategoryName("测试分类");
        testCategory.setCategoryAlias("test_alias");
        
        // 步骤3: 清理可能的残留缓存
        clearCategoryCache();
    }
    
    @AfterEach
    void tearDown() {
        // 清理ThreadLocal
        ThreadLocalUtil.remove();
        
        // 清理Redis缓存
        clearCategoryCache();
    }
    
    /**
     * 清除分类缓存
     */
    private void clearCategoryCache() {
        try {
            String cacheKey = String.format("category:list:%d", testUserId);
            stringRedisTemplate.delete(cacheKey);
        } catch (Exception e) {
            // 忽略清理异常
        }
    }

    /**
     * 测试1: 新增分类成功
     */
    @Test
    void testAddCategory() {
        // 执行新增
        assertDoesNotThrow(() -> categoryService.addCategory(testCategory));
        
        // 验证数据库中存在该分类
        Category savedCategory = categoryMapper.detail(testCategory.getId());
        assertNotNull(savedCategory, "分类应该成功保存");
        assertEquals(testCategory.getCategoryName(), savedCategory.getCategoryName());
        assertEquals(testCategory.getCategoryAlias(), savedCategory.getCategoryAlias());
        assertEquals(testUserId, savedCategory.getCreateUser(), "创建人应该是当前登录用户");
        assertNotNull(savedCategory.getCreateTime(), "应该有创建时间");
        assertNotNull(savedCategory.getUpdateTime(), "应该有更新时间");
    }

    /**
     * 测试2: 分类列表查询
     */
    @Test
    void testList() {
        // 先添加3个分类
        for (int i = 1; i <= 3; i++) {
            Category category = new Category();
            category.setCategoryName("测试分类" + i);
            category.setCategoryAlias("alias" + i);
            categoryService.addCategory(category);
        }
        
        // 查询分类列表
        List<Category> categories = categoryService.list();
        
        // 验证结果
        assertNotNull(categories);
        assertTrue(categories.size() >= 3, "应该至少有3个分类");
        
        // 验证都是当前用户的分类
        categories.forEach(cat -> 
            assertEquals(testUserId, cat.getCreateUser(), "所有分类都应该属于当前用户")
        );
    }

    /**
     * 测试3: 分类详情查询
     */
    @Test
    void testDetail() {
        // 先添加分类
        categoryService.addCategory(testCategory);
        Integer categoryId = testCategory.getId();
        
        // 查询详情
        Category category = categoryService.detail(categoryId);
        
        // 验证结果
        assertNotNull(category, "应该能查询到分类详情");
        assertEquals(testCategory.getCategoryName(), category.getCategoryName());
        assertEquals(testCategory.getCategoryAlias(), category.getCategoryAlias());
    }

    /**
     * 测试4: 查询不存在的分类
     */
    @Test
    void testDetailNotFound() {
        Category category = categoryService.detail(999999);
        assertNull(category, "查询不存在的分类应该返回null");
    }

    /**
     * 测试5: 更新分类成功
     */
    @Test
    void testUpdateCategory() {
        // 先添加分类
        categoryService.addCategory(testCategory);
        Integer categoryId = testCategory.getId();
        
        // 修改分类
        Category updateCategory = new Category();
        updateCategory.setId(categoryId);
        updateCategory.setCategoryName("修改后的分类名称");
        updateCategory.setCategoryAlias("updated_alias");
        
        // 执行更新
        assertDoesNotThrow(() -> categoryService.update(updateCategory));
        
        // 验证更新结果
        Category updated = categoryMapper.detail(categoryId);
        assertEquals("修改后的分类名称", updated.getCategoryName());
        assertEquals("updated_alias", updated.getCategoryAlias());
        assertNotNull(updated.getUpdateTime(), "更新时间应该被更新");
    }

    /**
     * 测试6: 删除分类成功(无文章引用)
     */
    @Test
    void testDeleteCategoryWithoutArticles() {
        // 先添加分类
        categoryService.addCategory(testCategory);
        Integer categoryId = testCategory.getId();
        
        // 执行删除
        assertDoesNotThrow(() -> categoryService.delete(categoryId));
        
        // 验证分类已被删除
        Category deleted = categoryMapper.detail(categoryId);
        assertNull(deleted, "分类应该已被删除");
    }

    /**
     * 测试7: 删除分类失败(有文章引用)
     */
    @Test
    void testDeleteCategoryWithArticles() {
        // 先添加分类
        categoryService.addCategory(testCategory);
        Integer categoryId = testCategory.getId();
        
        // 在该分类下添加一篇文章
        Article article = new Article();
        article.setTitle("测试文章");
        article.setContent("测试内容");
        article.setCoverImg("https://example.com/test.jpg");
        article.setState("已发布");
        article.setCategoryId(categoryId);
        article.setCreateTime(LocalDateTime.now());
        article.setUpdateTime(LocalDateTime.now());
        article.setCreateUser(testUserId);
        articleMapper.addArticle(article);
        
        // 尝试删除分类,应该抛出异常
        assertThrows(RuntimeException.class, () -> {
            categoryService.delete(categoryId);
        }, "有文章引用的分类不能被删除");
    }

    /**
     * 测试8: 缓存命中测试
     */
    @Test
    void testCacheHit() {
        // 先添加分类
        categoryService.addCategory(testCategory);
        
        // 第一次查询(缓存未命中,查DB)
        List<Category> list1 = categoryService.list();
        assertNotNull(list1);
        
        // 第二次查询(应该命中缓存)
        List<Category> list2 = categoryService.list();
        assertNotNull(list2);
        
        // 验证两次查询结果一致
        assertEquals(list1.size(), list2.size());
    }

    /**
     * 测试9: 新增分类后缓存清除
     */
    @Test
    void testCacheClearedAfterAdd() {
        // 先查询一次(写入缓存)
        categoryService.list();
        
        // 验证缓存存在
        String cacheKey = String.format("category:list:%d", testUserId);
        String cachedData = stringRedisTemplate.opsForValue().get(cacheKey);
        assertNotNull(cachedData, "第一次查询后应该有缓存");
        
        // 新增分类
        Category newCategory = new Category();
        newCategory.setCategoryName("新分类");
        newCategory.setCategoryAlias("new_alias");
        categoryService.addCategory(newCategory);
        
        // 验证缓存已被清除
        String cachedDataAfter = stringRedisTemplate.opsForValue().get(cacheKey);
        assertNull(cachedDataAfter, "新增分类后缓存应该被清除");
    }

    /**
     * 测试10: 更新分类后缓存清除
     */
    @Test
    void testCacheClearedAfterUpdate() {
        // 先添加分类
        categoryService.addCategory(testCategory);
        
        // 查询一次(写入缓存)
        categoryService.list();
        
        // 验证缓存存在
        String cacheKey = String.format("category:list:%d", testUserId);
        String cachedData = stringRedisTemplate.opsForValue().get(cacheKey);
        assertNotNull(cachedData, "查询后应该有缓存");
        
        // 更新分类
        Category updateCategory = new Category();
        updateCategory.setId(testCategory.getId());
        updateCategory.setCategoryName("更新后的名称");
        updateCategory.setCategoryAlias("updated_alias");
        categoryService.update(updateCategory);
        
        // 验证缓存已被清除
        String cachedDataAfter = stringRedisTemplate.opsForValue().get(cacheKey);
        assertNull(cachedDataAfter, "更新分类后缓存应该被清除");
    }
}
