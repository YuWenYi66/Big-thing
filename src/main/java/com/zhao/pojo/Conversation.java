package com.zhao.pojo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Conversation {
    private Integer id;             // 主键ID
    private Integer articleId;      // 关联的文章ID
    private Integer userId;         // 用户ID
    private String conversationId;  // 对话UUID，用于多轮对话
    private String question;        // 用户问题
    private String answer;          // AI回答
    private String context;         // 上下文信息（文章关键内容）
    private Integer turnCount;      // 对话轮次
    private Integer isActive;       // 是否活跃
    private String lastQuestion;    // 上一轮问题
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
