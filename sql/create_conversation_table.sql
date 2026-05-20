-- AI对话记录表
USE big_event;

CREATE TABLE conversation (
                              id INT PRIMARY KEY AUTO_INCREMENT COMMENT '对话主键ID',
                              article_id INT UNSIGNED NOT NULL COMMENT '关联的文章ID',
                              user_id INT UNSIGNED NOT NULL COMMENT '用户ID',
                              conversation_id VARCHAR(64) NOT NULL COMMENT '对话UUID',
                              question TEXT COMMENT '用户问题',
                              answer TEXT COMMENT 'AI回答',
                              context TEXT COMMENT '上下文信息',
                              turn_count INT DEFAULT 1 COMMENT '对话轮次',
                              is_active TINYINT(1) DEFAULT 1 COMMENT '是否活跃',
                              last_question TEXT COMMENT '上一轮问题',
                              create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                              update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

                              INDEX idx_article_id (article_id),
                              INDEX idx_user_id (user_id),
                              INDEX idx_conversation_id (conversation_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI对话记录表';
