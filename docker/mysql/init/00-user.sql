-- 初始化脚本：创建应用专用账号（最小权限，不用 root）
-- 仅本地开发使用；生产环境请用独立的账号与密钥管理。

CREATE USER IF NOT EXISTS 'app'@'%' IDENTIFIED BY 'app123456';
GRANT ALL PRIVILEGES ON first_project.* TO 'app'@'%';
FLUSH PRIVILEGES;
