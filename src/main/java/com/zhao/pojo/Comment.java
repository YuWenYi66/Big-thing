package com.zhao.pojo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论实体类
 * 对应数据库comment表
 */
@Data
public class Comment {
    private Integer id;              // 评论ID
    private Integer articleId;       // 关联文章ID
    private Integer userId;          // 评论用户ID
    private Integer parentId;        // 父评论ID（0表示顶级评论）
    private String content;          // 评论内容
    private Integer likeCount;       // 点赞数
    private LocalDateTime createTime; // 创建时间
    private LocalDateTime updateTime; // 更新时间
    
    // 非数据库字段，用于前端展示
    private String username;         // 评论用户名（关联查询）
    private String userAvatar;       // 用户头像（关联查询）
    private List<Comment> replies;   // 子评论列表（树形结构用）
}
