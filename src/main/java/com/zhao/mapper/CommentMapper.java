package com.zhao.mapper;

import com.zhao.pojo.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评论数据访问层
 * 提供评论的增删改查操作
 */
@Mapper
public interface CommentMapper {
    
    /**
     * 添加评论
     * @param comment 评论对象
     */
    void addComment(Comment comment);
    
    /**
     * 根据文章ID查询评论列表（关联用户信息）
     * @param articleId 文章ID
     * @return 评论列表
     */
    List<Comment> listByArticleId(Integer articleId);
    
    /**
     * 根据父评论ID查询子评论列表
     * @param parentId 父评论ID
     * @return 子评论列表
     */
    List<Comment> listByParentId(Integer parentId);
    
    /**
     * 根据ID查询评论
     * @param id 评论ID
     * @return 评论对象
     */
    Comment findById(Integer id);
    
    /**
     * 更新评论内容
     * @param comment 评论对象
     */
    void updateComment(Comment comment);
    
    /**
     * 删除评论
     * @param id 评论ID
     */
    void deleteComment(Integer id);
    
    /**
     * 增加点赞数
     * @param id 评论ID
     */
    void incrementLikeCount(Integer id);
    
    /**
     * 减少点赞数
     * @param id 评论ID
     */
    void decrementLikeCount(Integer id);
    
    /**
     * 同步点赞数到数据库
     * @param id 评论ID
     * @param likeCount 最新点赞数
     */
    void syncLikeCount(@Param("id") Integer id, @Param("likeCount") Integer likeCount);
}
