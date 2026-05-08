-- 检查并修复exam表的start_time和end_time字段，确保允许NULL值
-- 在MySQL中执行

DESCRIBE exam;

-- 如果start_time或end_time字段不允许NULL，执行以下修复：
-- ALTER TABLE exam MODIFY COLUMN start_time DATETIME NULL COMMENT '开始时间';
-- ALTER TABLE exam MODIFY COLUMN end_time DATETIME NULL COMMENT '结束时间';
