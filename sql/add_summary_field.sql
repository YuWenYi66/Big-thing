-- AI智能摘要字段迁移脚本
-- 为article表添加summary字段用于存储AI生成的文章摘要
ALTER TABLE article 
ADD COLUMN summary VARCHAR(500) DEFAULT NULL COMMENT 'AI生成的文章摘要(100字以内)';

-- 说明：
-- 1. 使用VARCHAR(500)是为了留有余量，实际摘要控制在100字以内
-- 2. 默认值为NULL，历史数据不会自动生成摘要
-- 3. 只有新建文章或手动触发时才会生成摘要
