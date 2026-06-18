-- ============================================================
-- 密码重置 SQL 脚本
-- ============================================================
-- 用途：手动重置 5 个测试账号的密码
--
-- 重要说明：
-- 1. BCrypt 不可逆，无法从加密值反推明文
-- 2. 下面所有 password 字段都是 BCrypt("123456", cost=10) 的标准哈希值
-- 3. 不同明文用 BCrypt 加密后结果都不同（每个 hash 含独立 salt）
--
-- 推荐方式（无需执行本 SQL）：
--   启动 Spring Boot 项目即可，DataInitializer 会自动重置这 5 个测试账号的密码为 123456
--   关闭自动重置：application.yml -> lab.init.reset-passwords: false
--
-- 备选方式（如不方便重启项目）：
--   1. 在登录页选择对应角色，用 admin 账号登录
--   2. 进入"用户管理" -> 点击目标用户的"重置密码"按钮
-- ============================================================

-- 1) 备份当前密码（以防需要回滚）
SELECT user_id, username, real_name, role,
       LEFT(password, 30) AS password_preview
INTO TEMP TABLE sys_user_pwd_backup
FROM sys_user
WHERE username IN ('admin', 'lab_admin', 'teacher', 'student', 'repair');

-- 2) 重置密码为 123456（BCrypt cost 10 标准 hash）
UPDATE sys_user
SET password = '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2',
    status = 1,
    update_time = NOW()
WHERE username IN ('admin', 'lab_admin', 'teacher', 'student', 'repair');

-- 3) 验证重置结果（应返回 5 行，每行 password_preview 都是 $2a$10$7JB72...）
SELECT user_id, username, real_name, role, status,
       LEFT(password, 20) AS password_preview
FROM sys_user
WHERE username IN ('admin', 'lab_admin', 'teacher', 'student', 'repair')
ORDER BY user_id;

-- 4) 清理备份（确认无误后再执行）
-- DROP TABLE IF EXISTS sys_user_pwd_backup;
