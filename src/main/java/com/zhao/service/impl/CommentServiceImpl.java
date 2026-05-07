package com.zhao.service.impl;

import com.zhao.mapper.CommentMapper;
import com.zhao.pojo.Comment;
import com.zhao.untils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 评论服务实现类
 * 实现评论的增删改查、点赞等业务逻辑
 */
@Slf4j
@Service
public class CommentServiceImpl implements CommentService {
    
    @Autowired
    private CommentMapper commentMapper;
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    
    /**
     * 发表评论
     * 
     * 业务流程:
     * 1. 从ThreadLocal获取当前登录用户ID
     * 2. 设置评论的userId和默认值
     * 3. 插入数据库
     * 4. 清除文章评论缓存(保证数据一致性)
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addComment(Comment comment) {
        // 步骤1: 从ThreadLocal获取当前登录用户信息
        Map<String, Object> userMap = ThreadLocalUtil.get();
        Integer userId = (Integer) userMap.get("id");
        
        // 步骤2: 设置评论的必要字段
        comment.setUserId(userId);
        if (comment.getParentId() == null) {
            comment.setParentId(0);  // 默认为顶级评论
        }
        if (comment.getLikeCount() == null) {
            comment.setLikeCount(0);  // 初始点赞数为0
        }
        
        // 步骤3: 插入数据库
        commentMapper.addComment(comment);
        log.info("用户{}发表评论成功，评论ID: {}", userId, comment.getId());
        
        // 步骤4: 清除文章评论缓存(因为新增了评论，旧缓存已失效)
        clearArticleCommentCache(comment.getArticleId());
    }
    
    /**
     * 查询文章的评论列表（树形结构）
     * 
     * 实现思路:
     * 1. 先查Redis缓存，命中则直接返回
     * 2. 缓存未命中则查数据库，组装树形结构后写入缓存
     * 3. 设置TTL为10分钟，避免缓存长期不一致
     * 
     * @param articleId 文章ID
     * @return 顶级评论列表（每条包含replies子评论）
     */
    @Override
    public List<Comment> listByArticleId(Integer articleId) {
        // 构建Redis Key: comment:list:{articleId}
        String redisKey = "comment:list:" + articleId;
        
        // 步骤1: 尝试从Redis获取缓存
        String cachedJson = stringRedisTemplate.opsForValue().get(redisKey);
        if (cachedJson != null && !cachedJson.isEmpty()) {
            log.debug("文章{}评论列表命中缓存", articleId);
            // JSON反序列化为List<Comment>，保留泛型信息
            List<Comment> cachedComments = com.alibaba.fastjson2.JSON.parseObject(
                cachedJson, 
                new com.alibaba.fastjson2.TypeReference<List<Comment>>() {}
            );
            return cachedComments;
        }
        
        // 步骤2: 缓存未命中，查询数据库
        List<Comment> allComments = commentMapper.listByArticleId(articleId);
        
        if (allComments == null || allComments.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 步骤3: 分离顶级评论和子评论，组装树形结构
        List<Comment> topLevelComments = allComments.stream()
                .filter(c -> c.getParentId() == 0)
                .collect(Collectors.toList());
        
        Map<Integer, List<Comment>> repliesMap = allComments.stream()
                .filter(c -> c.getParentId() != 0)
                .collect(Collectors.groupingBy(Comment::getParentId));
        
        for (Comment topComment : topLevelComments) {
            List<Comment> replies = repliesMap.getOrDefault(topComment.getId(), new ArrayList<>());
            topComment.setReplies(replies);
        }
        
        for (Comment comment : allComments) {
            if (comment.getReplies() == null) {
                comment.setReplies(new ArrayList<>());
            }
        }
        
        // 步骤4: 将结果写入Redis缓存，TTL=600秒(10分钟)
        try {
            String json = com.alibaba.fastjson2.JSON.toJSONString(topLevelComments);
            log.info("缓存JSON示例: {}", json.substring(0, Math.min(200, json.length())));
            stringRedisTemplate.opsForValue().set(redisKey, json, 600, java.util.concurrent.TimeUnit.SECONDS);
            log.debug("文章{}评论列表已缓存，共{}条顶级评论", articleId, topLevelComments.size());
        } catch (Exception e) {
            log.warn("文章{}评论列表缓存失败: {}", articleId, e.getMessage());
        }
        
        return topLevelComments;
    }
    
    /**
     * 点赞/取消点赞
     * 
     * Redis防重复点赞原理:
     * - 用Set存储已点赞用户ID: comment:likes:{commentId}
     * - Set天然去重，SADD返回1表示新增成功，0表示已存在
     * - 点赞时先操作Redis，异步同步到MySQL
     * 
     * @param commentId 评论ID
     * @param userId 用户ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void likeComment(Integer commentId, Integer userId) {
        // 构建Redis Key: comment:likes:{commentId}
        String redisKey = "comment:likes:" + commentId;
        
        // 步骤1: 检查用户是否已点赞
        Boolean isLiked = stringRedisTemplate.opsForSet().isMember(redisKey, userId.toString());
        
        if (Boolean.TRUE.equals(isLiked)) {
            // 已点赞，执行取消点赞
            stringRedisTemplate.opsForSet().remove(redisKey, userId.toString());
            commentMapper.decrementLikeCount(commentId);
            log.info("用户{}取消点赞评论{}", userId, commentId);
        } else {
            // 未点赞，执行点赞
            stringRedisTemplate.opsForSet().add(redisKey, userId.toString());
            commentMapper.incrementLikeCount(commentId);
            log.info("用户{}点赞评论{}", userId, commentId);
        }
    }
    
    /**
     * 删除评论
     * 
     * 权限校验:
     * - 只能删除自己的评论
     * - 如果是顶级评论，需要级联删除所有子评论
     * 
     * @param commentId 评论ID
     * @param userId 当前用户ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Integer commentId, Integer userId) {
        // 步骤1: 查询评论信息
        Comment comment = commentMapper.findById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        
        // 步骤2: 权限校验 - 只能删除自己的评论
        if (!comment.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除他人的评论");
        }
        
        // 步骤3: 如果是顶级评论，先删除所有子评论
        if (comment.getParentId() == 0) {
            List<Comment> replies = commentMapper.listByParentId(commentId);
            for (Comment reply : replies) {
                commentMapper.deleteComment(reply.getId());
                // 清除子评论的点赞缓存
                stringRedisTemplate.delete("comment:likes:" + reply.getId());
            }
        }
        
        // 步骤4: 删除评论本身
        commentMapper.deleteComment(commentId);
        
        // 步骤5: 清除点赞缓存
        stringRedisTemplate.delete("comment:likes:" + commentId);
        
        // 步骤6: 清除文章评论缓存
        clearArticleCommentCache(comment.getArticleId());
        
        log.info("用户{}删除评论{}成功", userId, commentId);
    }
    
    /**
     * 清除指定文章的评论缓存
     * 
     * 调用时机:
     * - 新增评论时
     * - 删除评论时
     * - 更新评论时（如果有此功能）
     * 
     * @param articleId 文章ID
     */
    private void clearArticleCommentCache(Integer articleId) {
        String redisKey = "comment:list:" + articleId;
        stringRedisTemplate.delete(redisKey);
        log.debug("已清除文章{}的评论缓存", articleId);
    }
}
