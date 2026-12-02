-- 使用 MySQL 管理员账号执行一次。
-- 作用：创建数据库和课程演示专用账号，不要用 root 账号运行应用。
-- 推荐直接运行 scripts/init-mysql.ps1，脚本会安全地替换 __CLUB_DB_PASSWORD__。

CREATE DATABASE IF NOT EXISTS club_approval
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'club_approval_app'@'localhost'
    IDENTIFIED BY '__CLUB_DB_PASSWORD__';

ALTER USER 'club_approval_app'@'localhost'
    IDENTIFIED BY '__CLUB_DB_PASSWORD__';

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, DROP, ALTER, INDEX, REFERENCES
    ON club_approval.*
    TO 'club_approval_app'@'localhost';

FLUSH PRIVILEGES;
