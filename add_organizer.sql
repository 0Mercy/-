-- 更新一个用户为活动组织者（roleId=2）
-- 查看当前角色分布
SELECT role_id, COUNT(*) as count FROM user GROUP BY role_id;

-- 将某个用户设置为活动组织者（例如ID为2的用户）
-- 如果您想指定特定用户，请修改下面的ID
UPDATE user SET role_id = 2 WHERE id = 2;

-- 或者可以批量更新一些用户为活动组织者
-- UPDATE user SET role_id = 2 WHERE id IN (2, 3);

-- 验证更新结果
SELECT id, username, real_name, role_id FROM user ORDER BY role_id;
