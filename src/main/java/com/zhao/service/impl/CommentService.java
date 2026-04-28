package com.zhao.service.impl;

import com.zhao.pojo.Comment;

import java.util.List;

/**
 * 评论服务接口
 * 定义评论相关的业务操作方法
 */
public interface CommentService {
    
    /**
     * 发表评论
     * @param comment 评论对象（包含articleId、content、parentId）
     */
    void addComment(Comment comment);
    
    /**
     * 查询文章的评论列表（树形结构）
     * @param articleId 文章ID
     * @return 顶级评论列表（每条包含子评论）
     */
    List<Comment> listByArticleId(Integer articleId);
    
    /**
     * 点赞/取消点赞
     * @param commentId 评论ID
     * @param userId 用户ID
     */
    void likeComment(Integer commentId, Integer userId);
    
    /**
     * 删除评论
     * @param commentId 评论ID
     * @param userId 当前用户ID（用于权限校验）
     */
    void deleteComment(Integer commentId, Integer userId);
}
