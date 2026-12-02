# MySQL 初始化说明

本项目数据库名为 `club_approval`，应用账号为 `club_approval_app`。推荐直接运行初始化脚本，脚本会提示设置应用账号密码，不会把密码写入仓库：

```powershell
$env:CLUB_DB_PASSWORD = "你的应用数据库密码"
.\scripts\init-mysql.ps1
```

## 手动初始化

1. 将 `db/00_create_database.sql` 中的 `__CLUB_DB_PASSWORD__` 替换为你的应用账号密码，然后使用 MySQL 管理员账号执行：

```powershell
mysql -uroot -p --default-character-set=utf8mb4 -e "source db/00_create_database.sql"
```

2. 建表并导入演示数据（命令会提示输入应用账号密码）：

```powershell
mysql -uclub_approval_app -p --default-character-set=utf8mb4 club_approval -e "source db/01_schema.sql"
mysql -uclub_approval_app -p --default-character-set=utf8mb4 club_approval -e "source db/02_seed.sql"
```

3. 检查结果：

```powershell
mysql -uclub_approval_app -p --default-character-set=utf8mb4 club_approval -e "SHOW TABLES; SELECT COUNT(*) AS users FROM sys_user;"
```

应看到 13 张表，用户数为 8。

## 账号说明

应用连接配置位于 `src/main/resources/db.properties`，仅使用受限的 `club_approval_app` 账号。数据库密码通过 `CLUB_DB_PASSWORD` 环境变量传入，MySQL root 密码不写入项目文件。

如本机账号命名规则不同，只需修改 `00_create_database.sql` 和 `db.properties` 中的账号，并同步修改 `GRANT` 语句。
