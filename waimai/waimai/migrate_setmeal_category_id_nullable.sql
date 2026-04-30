-- =============================================================================
-- 修复：保存套餐时报错 Column 'category_id' cannot be null / constraint [category_id]
-- 原因：历史库 setmeal.category_id 为 NOT NULL，应用已支持「套餐不选分类」需写入 NULL。
-- 在业务库执行本脚本（MySQL 5.7+ / 8.x）。
-- =============================================================================

-- 若下面 MODIFY 报错与外键有关，先查外键名再删除后重试：
-- SELECT CONSTRAINT_NAME
-- FROM information_schema.KEY_COLUMN_USAGE
-- WHERE TABLE_SCHEMA = DATABASE()
--   AND TABLE_NAME = 'setmeal'
--   AND COLUMN_NAME = 'category_id'
--   AND REFERENCED_TABLE_NAME IS NOT NULL;
-- 然后： ALTER TABLE setmeal DROP FOREIGN KEY `上一步查到的名字`;

-- 允许套餐不绑定分类（与 JPA @JoinColumn(nullable = true) 一致）
ALTER TABLE setmeal
    MODIFY COLUMN category_id BIGINT NULL COMMENT '可选，套餐可不绑定分类';

-- 若上一步曾删除外键，请恢复（名称固定便于文档；若已存在同名约束可跳过本句）
-- ALTER TABLE setmeal
--     ADD CONSTRAINT setmeal_category_fk
--     FOREIGN KEY (category_id) REFERENCES category(id) ON DELETE SET NULL;
