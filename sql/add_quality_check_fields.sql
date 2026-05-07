-- AI内容质量检测字段迁移脚本
-- 为article表添加质量评分、安全性标记、评估原因三个字段

ALTER TABLE article 
ADD COLUMN quality_score INT DEFAULT NULL COMMENT 'AI质量评分(0-100)',
ADD COLUMN is_safe TINYINT(1) DEFAULT NULL COMMENT '是否安全(1=安全,0=不安全)',
ADD COLUMN quality_reason VARCHAR(255) DEFAULT NULL COMMENT 'AI评估原因说明';

-- 为已有数据设置默认值（可选）
UPDATE article SET quality_score = 0, is_safe = 1, quality_reason = '未检测' WHERE quality_score IS NULL;
