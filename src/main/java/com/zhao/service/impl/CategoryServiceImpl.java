package com.zhao.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.zhao.mapper.ArticleMapper;  // 引入 ArticleMapper 用于检查分类关联
import com.zhao.mapper.CategoryMapper;
import com.zhao.pojo.Category;
import com.zhao.untils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class CategoryServiceImpl implements CategoryService {
    @Autowired
    private CategoryMapper categoryMapper;
    
    @Autowired
    private ArticleMapper articleMapper;  // 注入 ArticleMapper，用于检查分类是否被文章引用
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;  // Redis操作模板
    
    // 配置ObjectMapper支持Java 8时间类型
    private static final ObjectMapper objectMapper = createObjectMapper();
    
    /**
     * 创建并配置ObjectMapper实例
     */
    private static ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
    @Override
    @Transactional(rollbackFor = Exception.class)  // 开启事务
    public void addCategory(Category category) {
        //补充数据
        category.setCreateTime(LocalDateTime.now()); // 创建时间
        category.setUpdateTime(LocalDateTime.now()); // 修改时间
        Map<String, Object> map = ThreadLocalUtil.get(); // 获取业务数据
        category.setCreateUser((Integer) map.get("id")); // 创建用户id

        categoryMapper.addCategory(category);
        
        // 清除该用户的分类缓存
        clearUserCategoryCache((Integer) map.get("id"));
    }

    /**
     * 分类列表查询（带Redis缓存优化）
     */
    @Override
    public List<Category> list() {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        
        // 步骤1：构建缓存Key
        String cacheKey = String.format("category:list:%d", userId);
        
        // 步骤2：尝试从Redis获取缓存
        try {
            String cachedData = stringRedisTemplate.opsForValue().get(cacheKey);
            if (cachedData != null) {
                log.info("✅ 分类缓存命中 | Key: {}", cacheKey);
                return objectMapper.readValue(cachedData, List.class);
            }
            log.info("❌ 分类缓存未命中，查询数据库 | Key: {}", cacheKey);
        } catch (JsonProcessingException e) {
            log.warn("分类缓存解析失败，查询数据库 | Key: {}, Error: {}", cacheKey, e.getMessage());
        }
        
        // 步骤3：缓存未命中，查询数据库
        List<Category> cs = categoryMapper.list(userId);
        
        // 步骤4：写入Redis缓存（30分钟过期，分类数据变化频率低）
        try {
            String jsonData = objectMapper.writeValueAsString(cs);
            stringRedisTemplate.opsForValue().set(cacheKey, jsonData, 30, TimeUnit.MINUTES);
            log.info("💾 分类缓存已写入 | Key: {}, 过期时间: 30分钟", cacheKey);
        } catch (JsonProcessingException e) {
            log.warn("分类缓存写入失败 | Key: {}, Error: {}", cacheKey, e.getMessage());
        }
        
        return cs;
    }

    @Override
    public Category detail(Integer id) {
        Category category = categoryMapper.detail(id);
        return  category;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)  // 开启事务
    public void update(Category category) {
        category.setUpdateTime(LocalDateTime.now());
        categoryMapper.update(category);
        
        // 清除该用户的分类缓存
        Map<String, Object> map = ThreadLocalUtil.get();
        clearUserCategoryCache((Integer) map.get("id"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)  // 开启事务，保证数据一致性
    public void delete(Integer id) {
        // 步骤1：检查该分类下是否有文章引用
        Integer articleCount = articleMapper.countByCategoryId(id);  // 查询分类下的文章数量
        if (articleCount != null && articleCount > 0) {
            // 如果有文章使用该分类，禁止删除，避免产生孤儿数据
            throw new RuntimeException("该分类下存在" + articleCount + "篇文章，无法删除");
        }
        
        // 步骤2：执行删除操作
        categoryMapper.delete(id);  // 从数据库删除分类
        
        // 步骤3：清除该用户的分类缓存
        Map<String, Object> map = ThreadLocalUtil.get();
        clearUserCategoryCache((Integer) map.get("id"));
    }
    
    /**
     * 清除指定用户的分类缓存
     */
    private void clearUserCategoryCache(Integer userId) {
        try {
            String cacheKey = String.format("category:list:%d", userId);
            Boolean deleted = stringRedisTemplate.delete(cacheKey);
            if (Boolean.TRUE.equals(deleted)) {
                log.info("🗑️ 分类缓存已清除 | UserId: {}", userId);
            } else {
                log.info("ℹ️ 无分类缓存可清除 | UserId: {}", userId);
            }
        } catch (Exception e) {
            log.warn("分类缓存清除失败 | UserId: {}, Error: {}", userId, e.getMessage());
        }
    }
}
