-- 清理并重新创建测试数据
-- 先删除之前创建的测试数据

USE wanlong_community;

-- 删除测试活动（根据创建者删除）
DELETE FROM activity WHERE creator_id IN (SELECT id FROM user WHERE username LIKE 'testuser%');

-- 删除测试用户
DELETE FROM user WHERE username LIKE 'testuser%';

SELECT '已清理测试数据，请运行 batch_create.js 重新创建测试账号' AS result;
